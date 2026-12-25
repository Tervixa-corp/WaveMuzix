import org.jetbrains.compose.desktop.application.dsl.TargetFormat
import org.jetbrains.kotlin.gradle.dsl.JvmTarget

plugins {
    alias(libs.plugins.kotlin.multiplatform)
    alias(libs.plugins.compose.multiplatform)
    alias(libs.plugins.kotlin.compose)
}

kotlin {
    jvm("desktop") {
        compilerOptions {
            jvmTarget.set(JvmTarget.JVM_17)
        }
    }

    sourceSets {
        val desktopMain by getting {
            dependencies {
                implementation(project(":shared"))
                implementation(compose.desktop.currentOs)
                implementation(libs.kotlinx.coroutines.swing)
            }
        }
    }
}

compose.desktop {
    application {
        mainClass = "com.tervixa.wavemuzix.MainKt"

        jvmArgs(
            "-Dapple.awt.application.appearance=system",
            "-Dapple.awt.application.name=WaveMuzix",
            "-Dfile.encoding=UTF-8"
        )

        nativeDistributions {
            targetFormats(
                TargetFormat.Dmg,
                TargetFormat.Msi,
                TargetFormat.Exe,
                TargetFormat.Deb,
                *if (System.getProperty("os.name").contains("Linux", ignoreCase = true)) arrayOf(TargetFormat.AppImage) else emptyArray()
            )

            packageName = "WaveMuzix"
            packageVersion = "2.4.0"
            description = "WaveMuzix — Native Compose Multiplatform Music Player"
            copyright = "© 2026 Tervixa. All rights reserved."
            vendor = "Tervixa"

            modules(
                "java.sql",
                "java.desktop",
                "java.management",
                "java.net.http",
                "jdk.crypto.ec",
                "jdk.unsupported"
            )

            macOS {
                bundleID = "com.tervixa.wavemuzix"
                appCategory = "public.app-category.music"
                entitlementsFile.set(project.file("macos/entitlements.plist"))
                runtimeEntitlementsFile.set(project.file("macos/runtime-entitlements.plist"))
            }

            windows {
                menuGroup = "WaveMuzix"
                perUserInstall = true
                shortcut = true
                upgradeUuid = "9e7f4a21-6c8b-4d52-a130-7b1f0c48e290"
            }

            linux {
                packageName = "wavemuzix"
                debMaintainer = "WaveMuzix Team <support@wavemuzix.example>"
                menuGroup = "AudioVideo;Audio;Player;"
                appCategory = "AudioVideo"
            }
        }

        buildTypes.release.proguard {
            configurationFiles.from(project.file("proguard-desktop-rules.pro"))
        }
    }
}
