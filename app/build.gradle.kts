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
    compileSdk = 37

    val localProps = Properties().apply {
        val localFile = rootProject.file("local.properties")
        if (localFile.exists()) {
            FileInputStream(localFile).use { load(it) }
        }
    }

    fun secretProp(key: String, defaultValue: String = ""): String {
        val fromEnv = System.getenv(key)
        val fromLocal = localProps.getProperty(key)
        return (fromEnv ?: fromLocal ?: defaultValue).replace("\"", "\\\"")
    }

    fun plainProp(key: String): String =
        (System.getenv(key) ?: localProps.getProperty(key) ?: "").trim()

    defaultConfig {
        applicationId = "com.tervixa.wavemuzix"
        minSdk = 26
        targetSdk = 37
        versionCode = 17
        versionName = "1.4.2"

        // All secrets and external service endpoints are injected via local.properties or CI env vars.
        // Never commit real credentials to version control. See local.properties.example.
        buildConfigField("String", "SENDGRID_API_KEY", "\"${secretProp("SENDGRID_API_KEY")}\"")
        buildConfigField("String", "GMAIL_APP_PASSWORD", "\"${secretProp("GMAIL_APP_PASSWORD")}\"")
        buildConfigField("String", "GMAIL_SENDER_EMAIL", "\"${secretProp("GMAIL_SENDER_EMAIL")}\"")
        buildConfigField("String", "LASTFM_API_KEY", "\"${secretProp("LASTFM_API_KEY")}\"")
        buildConfigField("String", "LASTFM_API_SECRET", "\"${secretProp("LASTFM_API_SECRET")}\"")
        buildConfigField("String", "FIREBASE_RTDB_URL", "\"${secretProp("FIREBASE_RTDB_URL")}\"")
        buildConfigField("String", "REMOTE_CONTROL_ENDPOINT", "\"${secretProp("REMOTE_CONTROL_ENDPOINT")}\"")

        // When open-source contributors build without app/google-services.json, provide a safe
        // compile-time placeholder for default_web_client_id so Gradle builds with zero errors.
        if (!hasGoogleServicesJson) {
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

    buildTypes {
        release {
            isMinifyEnabled = true
            isShrinkResources = true
            val releaseSign = signingConfigs.findByName("release")
            if (releaseSign != null) {
                signingConfig = releaseSign
            }
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize