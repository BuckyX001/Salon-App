# Add project specific ProGuard rules here.
# By default, the flags in this file are appended to the flags specified in
# the SDK's proguard-android-optimize.txt file.

# Room
-keep class * extends androidx.room.RoomDatabase
-keep @androidx.room.Entity class *
-dontwarn androidx.room.paging.**

# Hilt
-keepclassmembers class * {
    @dagger.hilt.android.HiltAndroidApp *;
}

# Firebase
-keep class com.google.firebase.** { *; }
-keep class com.google.android.gms.** { *; }

# MPAndroidChart
-keep class com.github.mikephil.charting.** { *; }

# DataStore
-keepclassmembers class * extends com.google.protobuf.GeneratedMessageLite* {
   <fields>;
}
