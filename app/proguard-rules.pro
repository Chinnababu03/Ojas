# Ojas Production R8 / ProGuard Rules

-keepattributes *Annotation*, Signature, InnerClasses, EnclosingMethod

# Keep Kotlinx Serialization generated serializers & DTOs intact
-keep,includedescriptorclasses class app.ojas.planner.data.remote.** { *; }
-keep,includedescriptorclasses class app.ojas.planner.domain.model.** { *; }
-keepclassmembers class kotlinx.serialization.json.** {
    *** Companion;
}
-keepclasseswithmembers class * {
    public static kotlinx.serialization.KSerializer serializer(...);
}
-dontwarn kotlinx.serialization.**

# Keep WorkManager Workers instantiated by reflection
-keep class app.ojas.planner.notifications.OjasDigestWorker { *; }
-keep class * extends androidx.work.CoroutineWorker {
    public <init>(android.content.Context, androidx.work.WorkerParameters);
}

# Keep Room Database generated implementation
-keep class * extends androidx.room.RoomDatabase
-keep @androidx.room.Entity class *
-dontwarn androidx.room.paging.**

# Compile-only ErrorProne annotations referenced by Tink inside security-crypto
-dontwarn com.google.errorprone.annotations.**

# Strip verbose/debug logging in production release builds
-assumenosideeffects class android.util.Log {
    public static int v(...);
    public static int d(...);
}
