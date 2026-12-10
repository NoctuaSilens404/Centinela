# Reglas de R8 / ProGuard para Centinela (Noctua Security)

# Mantener nombres exactos de enums persistidos en SharedPreferences o usados por nombre
-keepclassmembers enum com.noctuasilens.centinela.data.preferences.ThemeMode { *; }
-keepclassmembers enum com.noctuasilens.centinela.domain.model.UserRank { *; }
-keepclassmembers enum com.noctuasilens.centinela.core.rewards.AppIconOption { *; }

# Mantener puntos de entrada de Android y ViewModel
-keep public class com.noctuasilens.centinela.CentinelaApp
-keep public class com.noctuasilens.centinela.MainActivity
-keep class * extends androidx.lifecycle.ViewModel {
    <init>(...);
}
-keep class * extends androidx.lifecycle.AndroidViewModel {
    <init>(...);
}

# Mantener trazas legibles en caso de reportes de fallos
-keepattributes SourceFile,LineNumberTable
-renamesourcefileattribute SourceFile
