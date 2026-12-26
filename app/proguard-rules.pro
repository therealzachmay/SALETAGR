# Keep Room and Kotlin Serialization classes if minification is ever enabled
-keepclassmembers class * extends androidx.room.RoomDatabase { <init>(); }
-keep @kotlinx.serialization.Serializable class * { *; }
