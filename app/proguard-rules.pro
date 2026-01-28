# Add project specific ProGuard rules here.
# You can control the set of applied configuration files using the
# proguardFiles setting in build.gradle.

# Keep data classes used with Kotlinx Serialization
-keepattributes *Annotation*, InnerClasses
-dontnote kotlinx.serialization.AnnotationsKt

-keepclassmembers class kotlinx.serialization.json.** {
    *** Companion;
}
-keepclasseswithmembers class kotlinx.serialization.json.** {
    kotlinx.serialization.KSerializer serializer(...);
}

# Keep Kotlin Metadata
-keep class kotlin.Metadata { *; }

# Keep data classes
-keep class com.bonial.brochureviewer.data.remote.dto.** { *; }
-keep class com.bonial.brochureviewer.domain.model.** { *; }

# Ktor
-keep class io.ktor.** { *; }
-keep class kotlinx.coroutines.** { *; }

# Coil
-dontwarn coil.**
-keep class coil.** { *; }

# Google Play Services Location
-keep class com.google.android.gms.location.** { *; }
