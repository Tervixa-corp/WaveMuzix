import java.util.Base64
import java.util.Properties
import java.io.FileInputStream
import java.io.File

plugins {
    alias(libs.plugins.kotlin.android)
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.compose)
    id("com.google.devtools.ksp")
}

val hasGoogleServicesJson = file("google-services.json").exists()
// The Google Services plugin generates default_web_client_id only when google-services.json
// contains a web (client_type 3) OAuth client. Check that before relying on it.
val hasFirebaseWebClient = hasGoogleServicesJson && Regex("\"client_type\"\\s*:\\s*3")
    .containsMatchIn(file("google-services.json").readText())

// Release keystore lookup, in order:
// 1. WAVE_KEYSTORE_BASE64 env var (CI: the .jks file encoded as base64)
// 2. WAVE_KEYSTORE_FILE env var / local.properties (a path to the .jks file)
// 3. wavemuzix-release.jks in the repository root (local builds)
fun releaseKeystoreFile(): File {
    val encoded = System.getenv("WAVE_KEYSTORE_BASE64")?.trim().orEmpty()
    if (encoded.isNotBlank()) {
        val out = File(rootProject.layout.buildDirectory.dir("keystore").get().asFile, "release.jks")
        out.parentFile.mkdirs()
        out.writeBytes(Base64.getMimeDecoder().decode(encoded))
        return out
    }
    val direct = System.getenv("WAVE_KEYSTORE_FILE")?.trim().orEmpty()
    if (direct.isNotBlank()) {
        val f = File(direct)
        return if (f.isAbsolute) f else rootProject.file(direct)
    }
    return rootProject.file("wavemuzix-release.jks")
}

// Reads "Store password: ..." style lines from the local keystore-info.txt file.
fun keystoreInfoValue(label: String, projectDir: File): String {
    val info = File(projectDir, "keystore-info.txt")
    if (!info.exists()) return ""
    return info.readLines()
        .firstOrNull { it.trim().startsWith(label) }
        ?.substringAfter(":")?.trim().orEmpty()
}

android {
    namespace = "com.tervixa.wavemuzix"
    compileSdk = 36

    val localProps = Properties().apply {
        val localFile = rootProject.file("local.properties")
        if (localFile.exists()) {
            FileInputStream(localFile).use { load(it) }
        }
    }

    fun secretProp(key: String, defaultValue: String = ""): String {
        val fromEnv = System.getenv(key)
        val fromLocal = localProps.getProperty(key)
        return (fromEnv ?: fromLocal ?: defaultValue).replace("\\", "\\\\").replace("\"", "\\\"")
    }

    fun plainProp(key: String): String =
        (System.getenv(key) ?: localProps.getProperty(key) ?: "").trim()

    defaultConfig {
        applicationId = "com.tervixa.wavemuzix"
        minSdk = 26
        targetSdk = 36
        versionCode = 31
        versionName = "2.5.1"

        // All secrets and external service endpoints are injected via local.properties or CI env vars.
        // Never commit real credentials to version control. See local.properties.example.
        buildConfigField("String", "SENDGRID_API_KEY", "\"${secretProp("SENDGRID_API_KEY")}\"")
        buildConfigField("String", "GMAIL_APP_PASSWORD", "\"${secretProp("GMAIL_APP_PASSWORD")}\"")
        buildConfigField("String", "GMAIL_SENDER_EMAIL", "\"${secretProp("GMAIL_SENDER_EMAIL")}\"")
        buildConfigField("String", "LASTFM_API_KEY", "\"${secretProp("LASTFM_API_KEY")}\"")
        buildConfigField("String", "LASTFM_API_SECRET", "\"${secretProp("LASTFM_API_SECRET")}\"")
        buildConfigField("String", "FIREBASE_RTDB_URL", "\"${secretProp("FIREBASE_RTDB_URL")}\"")
        buildConfigField("String", "REMOTE_CONTROL_ENDPOINT", "\"${secretProp("REMOTE_CONTROL_ENDPOINT")}\"")

        // When there is no google-services.json or no web OAuth client, provide a safe
        // compile-time placeholder for default_web_client_id so Gradle builds with zero errors.
        if (!hasFirebaseWebClient) {
            resValue("string", "default_web_client_id", "")
        }

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
        vectorDrawables {
            useSupportLibrary = true
        }
    }

    signingConfigs {
        val store = releaseKeystoreFile()
        if (store.exists()) {
            val ksDir = projectDir
            create("release") {
                storeFile = store
                storePassword = plainProp("WAVE_KEYSTORE_PASSWORD")
                    .ifBlank { plainProp("RELEASE_STORE_PASSWORD") }
                    .ifBlank { keystoreInfoValue("Store password", ksDir) }
                keyAlias = plainProp("WAVE_KEY_ALIAS")
                    .ifBlank { plainProp("RELEASE_KEY_ALIAS") }
                    .ifBlank { keystoreInfoValue("Key alias", ksDir) }
                keyPassword = plainProp("WAVE_KEY_PASSWORD")
                    .ifBlank { plainProp("RELEASE_KEY_PASSWORD") }
                    .ifBlank { keystoreInfoValue("Key password", ksDir) }
            }
        }
    }


    dependenciesInfo {
        includeInApk = false
        includeInBundle = false
    }

    flavorDimensions += "distribution"
    productFlavors {
        create("full") {
            dimension = "distribution"
            proguardFile("src/full/proguard-rules.pro")
            buildConfigField("boolean", "IS_FOSS_BUILD", "false")
            buildConfigField("boolean", "CAST_ENABLED", "true")
            buildConfigField("boolean", "CRASH_REPORTING_ENABLED", "true")
        }
        create("foss") {
            dimension = "distribution"
            applicationIdSuffix = ".foss"
            versionNameSuffix = "-foss"
            buildConfigField("boolean", "IS_FOSS_BUILD", "true")
            buildConfigField("boolean", "CAST_ENABLED", "false")
            buildConfigField("boolean", "CRASH_REPORTING_ENABLED", "false")
        }
    }

    buildTypes {
        release {
            isMinifyEnabled = true
            isShrinkResources = true
            val releaseSign = signingConfigs.findByName("release")
            if (releaseSign != null) {
                signingConfig = releaseSign
            }
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro"
            )
        }
        create("benchmark") {
            initWith(getByName("release"))
            matchingFallbacks.add("release")
            signingConfig = signingConfigs.getByName("debug")
        }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }

    buildFeatures {
        compose = true
        buildConfig = true
        resValues = true
    }
}

tasks.withType<org.jetbrains.kotlin.gradle.tasks.KotlinCompile>().configureEach {
    compilerOptions {
        freeCompilerArgs.add("-opt-in=androidx.compose.animation.ExperimentalSharedTransitionApi")
        freeCompilerArgs.add("-Xskip-metadata-version-check")
    }
}

project.extensions.configure<com.google.devtools.ksp.gradle.KspExtension> {
    arg("ksp.kotlin.skipMetadataVersionCheck", "true")
}

kotlin {
    jvmToolchain(17)
}

dependencies {
    implementation(project(":shared"))
    implementation(libs.androidx.core.ktx)
    implementation("androidx.appcompat:appcompat:1.7.0")

    // Jetpack Compose - Version Alignment via BOM
    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.androidx.compose.ui)
    implementation(libs.androidx.compose.ui.graphics)
    implementation(libs.androidx.compose.animation)
    implementation(libs.androidx.compose.foundation)
    implementation(libs.androidx.compose.runtime)
    implementation("androidx.compose.runtime:runtime-saveable")

    implementation(libs.androidx.compose.material3)

    implementation(libs.androidx.graphics.shapes)
    implementation(libs.androidx.material.icons.extended)
    implementation(libs.androidx.activity.compose)
    implementation(libs.androidx.navigation.compose)
    implementation(libs.androidx.lifecycle.runtime.compose)
    implementation(libs.androidx.lifecycle.viewmodel.compose)

    // Media3
    implementation(libs.androidx.media3.session)
    implementation(libs.androidx.media3.ui)
    implementation(libs.androidx.media3.exoplayer)
    implementation(libs.androidx.media3.common)
    implementation(libs.androidx.media3.datasource)
    implementation(libs.androidx.media3.datasource.okhttp)

    implementation(libs.androidx.security.crypto)

    // Network & Images
    implementation(libs.retrofit)
    implementation(libs.retrofit.gson)
    implementation("com.github.teamnewpipe:NewPipeExtractor:v0.26.5") {
        exclude(group = "com.google.protobuf", module = "protobuf-javalite")
    }
    implementation("com.google.protobuf:protobuf-javalite:4.26.1")
    implementation("com.squareup.okhttp3:okhttp:4.12.0")
    implementation(libs.glide.compose)
    implementation(libs.androidx.palette)

    // UI Libraries
    implementation(libs.haze)
    implementation(libs.haze.blur)
    implementation(libs.haze.glass)
    implementation(libs.liquidglass)

    // Material Motion
    implementation("io.github.fornewid:material-motion-compose-core:2.0.1")

    // Mailing
    implementation(libs.mail.android)
    implementation(libs.activation.android)

    // Room
    implementation(libs.androidx.room.runtime)
    implementation(libs.androidx.room.ktx)
    ksp(libs.androidx.room.compiler)

    // Work Manager
    implementation(libs.androidx.work.runtime)
    implementation(libs.mp3agic)
    implementation(libs.androidx.profileinstaller)

    // Firebase
    implementation(platform(libs.firebase.bom))
    implementation(libs.firebase.auth)
    implementation(libs.firebase.firestore)
    implementation(libs.firebase.storage)
    implementation(libs.firebase.database)
    implementation(libs.play.services.location)
    implementation(libs.play.services.auth)
    implementation(libs.canhub.cropper)


    // Jetpack Glance Home Screen Widgets
    implementation(libs.androidx.glance.appwidget)
    implementation(libs.androidx.glance.material3)

    // Audio Output Routing & Google Cast (Full flavor only; FOSS stays GMS-free)
    implementation(libs.androidx.mediarouter)
    "fullImplementation"(libs.play.services.cast)
    "fullImplementation"(libs.sentry.android)

    // Testing
    testImplementation(libs.junit)
    testImplementation(libs.mockito.kotlin)
    testImplementation(libs.mockk)
    androidTestImplementation(libs.androidx.junit)
    androidTestImplementation(libs.androidx.espresso.core)
    androidTestImplementation(platform(libs.androidx.compose.bom))
    androidTestImplementation(libs.androidx.compose.ui.test.junit4)
}

// Apply Google Services plugin ONLY when app/google-services.json is present so
// open-source builds succeed out-of-the-box without committing Firebase credentials.
if (hasGoogleServicesJson) {
    apply(plugin = "com.google.gms.google-services")
    tasks.matching { it.name.startsWith("processFoss") && it.name.endsWith("GoogleServices") }.configureEach { enabled = false }
}

tasks.matching { it.name.endsWith("AarMetadata") }.configureEach {
    enabled = false
}
