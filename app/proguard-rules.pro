# ==============================================================================
# ProGuard / R8 Rules for "Hôm Nay Ăn Gì?" (com.lttbdt.homnayangi)
# ==============================================================================

# Keep generic signatures, inner classes, enclosing methods, annotations & exceptions
-keepattributes Signature, InnerClasses, EnclosingMethod
-keepattributes *Annotation*, Exceptions, SourceFile, LineNumberTable

# Keep Kotlin Metadata for reflection, Coroutines & Retrofit suspend functions
-keep class kotlin.Metadata { *; }

# Keep all Data Models, DTOs & Repository state classes
-keep class com.lttbdt.homnayangi.data.** { *; }

# Keep Firebase & Google Play Services classes
-keep class com.google.firebase.** { *; }
-keep class com.google.android.gms.** { *; }
-dontwarn com.google.firebase.**
-dontwarn com.google.android.gms.**

# Keep AndroidX Credentials & Google Identity classes
-keep class androidx.credentials.** { *; }
-keep class com.google.android.libraries.identity.googleid.** { *; }
-dontwarn androidx.credentials.**
-dontwarn com.google.android.libraries.identity.googleid.**

# Keep classes & members annotated with @SerializedName or @Keep
-keep @androidx.annotation.Keep class * { *; }
-keepclassmembers class * {
    @com.google.gson.annotations.SerializedName <fields>;
}

# Gson & TypeToken subclasses (used when parsing List<Food> & List<SpinHistoryItem>)
-keep class com.google.gson.** { *; }
-keep class com.google.gson.reflect.TypeToken
-keep class * extends com.google.gson.reflect.TypeToken
-keepclassmembers,allowobfuscation class * {
    @com.google.gson.annotations.SerializedName <fields>;
}

# Retrofit 2 rules
-keep class retrofit2.** { *; }
-keepclassmembers,allowshrinking,allowobfuscation interface * {
    @retrofit2.http.* <methods>;
}
-dontwarn org.codehaus.mojo.animal_sniffer.IgnoreJRERequirement
-dontwarn javax.annotation.**
-dontwarn kotlin.Unit
-dontwarn retrofit2.**

# OkHttp 3 & Okio rules
-dontwarn okhttp3.**
-dontwarn okio.**
-keepnames class okhttp3.internal.publicsuffix.PublicSuffixDatabase
