# Règles R8 de Kalisto.

# --- kotlinx.serialization ---
# La bibliothèque embarque ses propres règles ; on garde en plus les sérialiseurs
# générés pour nos classes @Serializable (routes de navigation, futur format d'échange).
-keepattributes *Annotation*, InnerClasses, Signature, RuntimeVisibleAnnotations
-dontnote kotlinx.serialization.**

-keepclassmembers class kotlinx.serialization.json.** {
    *** Companion;
}
-keepclasseswithmembers class kotlinx.serialization.json.** {
    kotlinx.serialization.KSerializer serializer(...);
}

-keep,includedescriptorclasses class com.karelisio.kalisto.**$$serializer { *; }
-keepclassmembers class com.karelisio.kalisto.** {
    *** Companion;
}
-keepclasseswithmembers class com.karelisio.kalisto.** {
    kotlinx.serialization.KSerializer serializer(...);
}

# Objets @Serializable (ex. routes) : garder l'instance INSTANCE et son sérialiseur.
-if @kotlinx.serialization.Serializable class com.karelisio.kalisto.**
-keepclassmembers class <1> {
    public static <1> INSTANCE;
    kotlinx.serialization.KSerializer serializer(...);
}
