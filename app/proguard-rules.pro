# proguard-rules.pro

# Keep classes com anotações Kotlin / Dagger / Hilt
-keepclasseswithmembernames class * {
    @com.google.dagger.* <fields>;
    @com.google.dagger.* <methods>;
}

# Manter classes de modelo (Domain e Data) para evitar erros de serialização
-keep class com.disposal.cartel.domain.model.** { *; }
-keep class com.disposal.cartel.data.model.** { *; }

# Manter enums (essencial para Reflection e status de pesagem)
-keepclassmembers enum * {
    public static **[] values();
    public static ** valueOf(java.lang.String);
}

# Manter Retrofit e atributos de anotação
-keep class retrofit2.** { *; }
-keep interface retrofit2.** { *; }
-keepattributes Signature
-keepattributes *Annotation*

# Manter MQTT (Paho Client)
-keep class org.eclipse.paho.** { *; }

# Manter Room
-keep class androidx.room.** { *; }
-keep @androidx.room.Entity class * { *; }

# Manter Hilt
-keep class dagger.hilt.** { *; }

# Remover logging do Android em produção para maior segurança e performance
-assumenosideeffects class android.util.Log {
    public static *** d(...);
    public static *** v(...);
    public static *** i(...);
}

# Adicional: Manter Timber (se desejar manter logs estruturados com Timber, remova a regra do Log acima ou configure Timber apropriadamente)
-keep class timber.log.** { *; }
