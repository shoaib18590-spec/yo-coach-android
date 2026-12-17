# Keep runtime-visible annotations and generic signatures used by Room and Kotlin.
-keepattributes RuntimeVisibleAnnotations,RuntimeVisibleParameterAnnotations,AnnotationDefault,Signature,InnerClasses,EnclosingMethod

# Room-generated implementations and schema metadata are referenced by generated code.
-keep class * extends androidx.room.RoomDatabase { *; }
-keep @androidx.room.Entity class * { *; }
-keep class androidx.room.** { *; }

# Preserve native TensorFlow Lite entry points and JNI-linked members.
-keep class org.tensorflow.lite.** { *; }
-keepclasseswithmembers class * {
    native <methods>;
}

# Firebase Auth and Google identity SDK use reflection and service-loaded components.
-keep class com.google.firebase.auth.** { *; }
-keep class com.google.android.libraries.identity.googleid.** { *; }
-keep class androidx.credentials.** { *; }
