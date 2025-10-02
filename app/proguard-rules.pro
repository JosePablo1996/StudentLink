# Add project specific ProGuard rules here.

# Keep - Basic application structure
-keep public class * extends android.app.Application
-keep public class * extends android.app.Activity
-keep public class * extends android.app.Service

# Keep - Kotlin
-keep class kotlin.** { *; }
-dontwarn kotlin.**

# Keep - Retrofit and networking
-keep class com.squareup.retrofit2.** { *; }
-keep class retrofit2.** { *; }
-keep class okhttp3.** { *; }
-keep class okio.** { *; }

-keepclasseswithmembers class * {
    @retrofit2.http.* <methods>;
}

# Keep - Your app classes
-keep class com.example.studentlink.** { *; }

# Keep - GSON
-keep class com.google.gson.** { *; }

# Basic optimizations
-dontoptimize
-dontpreverify