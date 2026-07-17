# Retrofit, OkHttp, Hilt, and Room ship their own consumer rules.
# The rules below keep kotlinx.serialization models/serializers for the R8 release build.

-keepattributes RuntimeVisibleAnnotations,AnnotationDefault

# Keep the generated serializer for every @Serializable class.
-keepclasseswithmembers class **$$serializer { *; }

# Keep the Companion that exposes serializer() on @Serializable classes.
-if @kotlinx.serialization.Serializable class **
-keepclassmembers class <1> {
    static <1>$Companion Companion;
}
