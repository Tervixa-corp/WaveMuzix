# WaveMuzix Full Flavor R8 Rules (never merged into FOSS)
-keep class * implements com.google.android.gms.cast.framework.OptionsProvider {
    public <init>();
}
-dontwarn com.google.android.gms.cast.framework.**
