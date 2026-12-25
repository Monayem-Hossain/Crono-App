# Keep Room Database Entities and Data Classes
-keep class com.monayem.crono.data.** { *; }
-keepclassmembers class com.monayem.crono.data.** { *; }

# Keep Room generated classes
-keep class * extends androidx.room.RoomDatabase
-dontwarn androidx.room.paging.**
