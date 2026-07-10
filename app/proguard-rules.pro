# ProGuard rules for RideCalc
-keep class com.ridecalc.app.** { *; }
-keepclassmembers class com.ridecalc.app.** { *; }
-dontwarn com.ridecalc.app.**

# Keep DataStore
-keep class androidx.datastore.** { *; }

# Keep Material3
-keep class com.google.android.material.** { *; }

# Keep ConstraintLayout
-keep class androidx.constraintlayout.** { *; }