# Keep osmdroid & Firebase model classes intact in release builds
-keep class com.varanasi.traffic.model.** { *; }
-keep class org.osmdroid.** { *; }
-dontwarn org.osmdroid.**
