# Keep Kotlinx Serialization models & Retrofit interfaces
-keepattributes *Annotation*, InnerClasses
-dontnote kotlinx.serialization.AnnotationsKt
-keepclassmembers class kotlinx.serialization.json.** {
    *** Companion;
}
-keepclasseswithmembers class kotlinx.serialization.json.** {
    kotlinx.serialization.KSerializer serializer(...);
}
-keep,includedescriptorclasses class com.nutrilearn.app.**$$serializer { *; }
-keepclassmembers class com.nutrilearn.app.** {
    *** Companion;
}
-keepclasseswithmembers class com.nutrilearn.app.** {
    kotlinx.serialization.KSerializer serializer(...);
}
