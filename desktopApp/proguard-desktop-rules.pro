# ProGuard rules for WaveMuzix Compose Desktop Release (macOS / Windows / Linux)
-dontobfuscate
-keepattributes Signature,InnerClasses,EnclosingMethod,RuntimeVisibleAnnotations,*Annotation*

# Kotlinx Serialization
-keepattributes *Annotation*, InnerClasses
-dontnote kotlinx.serialization.AnnotationsKt
-keepclassmembers class kotlinx.serialization.json.** {
    *** Companion;
}
-keepclasseswithmembers class kotlinx.serialization.json.** {
    kotlinx.serialization.KSerializer serializer(...);
}
-keep,includedescriptorclasses class com.tervixa.wavemuzix.shared.model.**$$serializer { *; }
-keepclassmembers class com.tervixa.wavemuzix.shared.model.** {
    *** Companion;
}
-keepclasseswithmembers class com.tervixa.wavemuzix.shared.model.** {
    kotlinx.serialization.KSerializer serializer(...);
}

# Ktor & Coroutines
-keep class io.ktor.** { *; }
-dontwarn io.ktor.**
-keepnames class kotlinx.coroutines.internal.MainDispatcherFactory {}
-keepnames class kotlinx.coroutines.CoroutineExceptionHandler {}

# Skiko & Compose Desktop
-keep class org.jetbrains.skia.** { *; }
-keep class org.jetbrains.skiko.** { *; }
-dontwarn org.jetbrains.skiko.**
