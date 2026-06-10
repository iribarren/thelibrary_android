# Keep kotlinx.serialization generated serializers.
-keepattributes *Annotation*, InnerClasses
-dontnote kotlinx.serialization.**
-keepclassmembers class **$$serializer { *; }
-keepclasseswithmembers class com.biblioteca.android.data.api.dto.** {
    *** Companion;
}
-keepclasseswithmembers class com.biblioteca.android.data.api.dto.** {
    kotlinx.serialization.KSerializer serializer(...);
}
