# Room
-keep class com.dndaiengine.data.local.entities.** { *; }
-keep class com.dndaiengine.data.local.daos.** { *; }
-keep class androidx.room.** { *; }

# Retrofit / OkHttp
-keep class com.dndaiengine.data.remote.dto.** { *; }
-keepattributes Signature
-keepattributes *Annotation*
-keepattributes Exceptions

# Hilt
-keep class dagger.hilt.** { *; }
-keep class dagger.** { *; }
-keep class javax.inject.** { *; }

# Kotlinx Serialization
-keepattributes *Annotation*, InnerClasses
-dontnote kotlinx.serialization.AnnotationsKt
-keep,includedescriptorclasses class com.dndaiengine.**$$serializer { *; }
-keepclassmembers class com.dndaiengine.** {
    *** Companion;
}
-keepclasseswithmembers class com.dndaiengine.** {
    kotlinx.serialization.KSerializer serializer(...);
}

# Enums
-keepclassmembers enum * {
    public static **[] values();
    public static ** valueOf(java.lang.String);
}

# Compose
-keep class androidx.compose.** { *; }
