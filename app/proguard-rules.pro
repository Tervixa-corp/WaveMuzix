# WaveMuzix ProGuard / R8 Full Mode Rules

# Preserve file names and line numbers for readable crash reports in last_crash.txt
-keepattributes SourceFile,LineNumberTable
-keepattributes Signature,InnerClasses,EnclosingMethod,*Annotation*,RuntimeVisibleAnnotations,RuntimeVisibleParameterAnnotations,AnnotationDefault,Exceptions

# Rhino (bundled inside NewPipeExtractor) and other libraries reference
# desktop-only JDK classes that do not exist on Android. R8 must not fail on them.
-dontwarn java.beans.**
-dontwarn java.awt.**
-dontwarn javax.script.**
-dontwarn javax.naming.**
-dontwarn javax.management.**
-dontwarn javax.xml.**
-dontwarn org.w3c.dom.**
-dontwarn org.mozilla.javascript.**
-dontwarn org.mozilla.javascript.engine.**
-dontwarn com.sun.mail.**
-dontwarn javax.mail.**
-dontwarn javax.activation.**
-dontwarn org.jsoup.**
-dontwarn com.grack.nanojson.**

# NewPipeExtractor + Rhino JS de-obfuscation engine
-keep class org.mozilla.javascript.** { *; }
-keep class org.mozilla.classfile.** { *; }
-keep class org.schabi.newpipe.** { *; }
-keep class com.grack.nanojson.** { *; }

# Google Tink (androidx.security:security-crypto) & Protobuf-JavaLite reflection
-keep class com.google.crypto.tink.** { *; }
-keep class * extends com.google.protobuf.GeneratedMessageLite { *; }
-keep class com.google.protobuf.** { *; }

# Retrofit & OkHttp & Gson (R8 Full Mode safe)
-keep,allowobfuscation,allowshrinking interface retrofit2.Call
-keep,allowobfuscation,allowshrinking class retrofit2.Response
-keep,allowobfuscation,allowshrinking class kotlin.coroutines.Continuation
-keep class com.tervixa.wavemuzix.data.SponsorBlockApiService { *; }
-keep class com.tervixa.wavemuzix.data.SponsorSegment { *; }
-keep class com.tervixa.wavemuzix.data.EmailApiService { *; }
-keep class com.tervixa.wavemuzix.data.SendGridRequest { *; }
-keep class com.tervixa.wavemuzix.data.Personalization { *; }
-keep class com.tervixa.wavemuzix.data.EmailUser { *; }
-keep class com.tervixa.wavemuzix.data.Content { *; }
-keep class com.google.gson.reflect.TypeToken { *; }
-keep class * extends com.google.gson.reflect.TypeToken
-keep class kotlin.Pair { *; }
-keep class kotlin.Triple { *; }

# Keep all WaveMuzix Gson models, Room entities, repository responses, and Firebase DTOs intact
-keep class com.tervixa.wavemuzix.model.** { *; }
-keep class com.tervixa.wavemuzix.data.model.** { *; }
-keep class com.tervixa.wavemuzix.data.database.** { *; }
-keep class com.tervixa.wavemuzix.data.FirebaseSyncManager$** { *; }
-keep class com.tervixa.wavemuzix.data.RemoteControlRepository$** { *; }
-keep class com.tervixa.wavemuzix.data.UpdateManager$** { *; }
-keep class com.tervixa.wavemuzix.repository.HomeResponse { *; }
-keep class com.tervixa.wavemuzix.repository.HomeShelf { *; }
-keep class com.tervixa.wavemuzix.repository.SearchSuggestionsResponse { *; }
-keep class com.tervixa.wavemuzix.repository.ArtistDetail { *; }
-keep class com.tervixa.wavemuzix.repository.PlaylistDetail { *; }
-keep class com.tervixa.wavemuzix.repository.VideoDetails { *; }

# Compose alpha blur / backdrop libraries & Media3
-keep class dev.chrisbanes.haze.** { *; }
-keep class com.kashif_e.backdrop.** { *; }
-keep class androidx.media3.** { *; }

# --- 1.4.1 release-crash fix, proven by CI run 48717703855 ---
# R8 full mode failed with "Missing class" for classes that Tink's
# KeysDownloader references but that are not on Android. They are
# desktop/server-only parts of Tink; the app never calls them.
# -dontwarn tells the shrinker to leave those references alone.
-dontwarn com.google.api.client.http.**
-dontwarn com.google.api.client.http.javanet.**
-dontwarn org.joda.time.**
# Keep every class the app reaches by name or by reflection at run time.
-keep class com.tervixa.wavemuzix.WaveMuzixApp { *; }
-keep class com.tervixa.wavemuzix.MainActivity { *; }
-keep class com.tervixa.wavemuzix.MainActivityLight { *; }
-keep class com.tervixa.wavemuzix.MainActivityDark { *; }
-keep class com.tervixa.wavemuzix.MainActivityLiquidGlass { *; }
-keep class com.tervixa.wavemuzix.MainActivityMinimalLight { *; }
-keep class com.tervixa.wavemuzix.MainActivityMinimalDark { *; }
# Scoped keeps above retain DTOs, Room entities, and entry-points while keeping R8 shrinking active
-keep class androidx.security.crypto.** { *; }
-keep class com.google.crypto.tink.** { *; }
-keep class com.google.protobuf.** { *; }
-keep class * extends com.google.protobuf.GeneratedMessageLite { *; }
-keep class retrofit2.** { *; }
-keep class okhttp3.** { *; }
-keep class okio.** { *; }
-keep class com.google.gson.** { *; }
-keep class **.model.** { *; }
-keep class com.tervixa.wavemuzix.data.database.** { *; }
-keep class androidx.room.** { *; }
-keep class androidx.work.** { *; }
-keep class androidx.media3.** { *; }
-keep class org.schabi.newpipe.** { *; }
-keep class org.mozilla.javascript.** { *; }
-keep class com.grack.nanojson.** { *; }
-keep class dev.chrisbanes.haze.** { *; }
-keep class com.kashif_e.backdrop.** { *; }
# --- WaveMuzix v2.2.0 R8 Full Mode Hardening ---
-keep class * implements androidx.glance.appwidget.action.ActionCallback {
    public <init>();
}
-keep class * extends androidx.glance.appwidget.GlanceAppWidgetReceiver {
    public <init>();
}
-keep class io.ktor.client.engine.** implements io.ktor.client.HttpClientEngineFactory {
    public <init>();
}
-keep class kotlinx.coroutines.internal.MainDispatcherFactory { *; }
-keep class * extends androidx.core.content.FileProvider {
    public <init>();
}
-keepclassmembers class * extends androidx.media3.exoplayer.source.MediaSource$Factory {
    public <init>(...);
}
-dontwarn io.ktor.util.**
-dontwarn org.slf4j.**
