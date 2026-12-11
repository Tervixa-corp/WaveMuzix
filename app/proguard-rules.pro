# Add project specific ProGuard rules here.
# You can control the set of applied configuration files using the
# proguardFiles setting in build.gradle.
#
# For more details, see
#   http://developer.android.com/guide/developing/tools/proguard.html

# If your project uses WebView with JS, uncomment the following
# and specify the fully qualified class name to the JavaScript interface
# class:
#-keepclassmembers class fqcn.of.javascript.interface.for.webview {
#   public *;
#}

# Uncomment this to preserve the line number information for
# debugging stack traces.
#-keepattributes SourceFile,LineNumberTable

# If you keep the line number information, uncomment this to
# hide the original source file name.
#-renamesourcefileattribute SourceFile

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

# Keep the Rhino runtime that NewPipeExtractor uses for signature de-obfuscation.
-keep class org.mozilla.javascript.** { *; }
-keep class org.mozilla.classfile.** { *; }

# Keep generic signatures, annotations, and inner classes required by Gson TypeToken & Retrofit
-keepattributes Signature,InnerClasses,EnclosingMethod,*Annotation*

# Keep all Gson models, Room entities, repository responses, and Firebase DTOs intact
-keep class com.tervixa.wavemuzix.model.** { *; }
-keep class com.tervixa.wavemuzix.data.database.** { *; }
-keep class com.tervixa.wavemuzix.data.FirebaseSyncManager$** { *; }
-keep class com.tervixa.wavemuzix.data.RemoteControlRepository$** { *; }
-keep class com.tervixa.wavemuzix.data.UpdateManager$** { *; }
-keep class com.tervixa.wavemuzix.repository.HomeResponse { *; }
-keep class com.tervixa.wavemuzix.repository.HomeShelf { *; }
-keep class com.tervixa.wavemuzix.repository.SearchSuggestionsResponse { *; }
-keep class com.tervixa.wavemuzix.repository.ArtistDetail { *; }
-keep class com.tervixa.wavemuzix.repository.PlaylistDetail { *; }
-keep class com.google.gson.reflect.TypeToken { *; }
-keep class * extends com.google.gson.reflect.TypeToken
