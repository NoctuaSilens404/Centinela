package com.noctuasilens.centinela.core.security.auditors

import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import com.noctuasilens.centinela.domain.model.RecommendedAppOption

/**
 * Utilidad compartida para verificar de forma local qué aplicaciones recomendadas
 * están instaladas en el dispositivo y evaluar sus puntos correspondientes.
 */
object InstalledAppScanner {

    fun isPackageInstalled(context: Context, packageName: String): Boolean {
        val pm = context.packageManager
        return try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                pm.getPackageInfo(packageName, PackageManager.PackageInfoFlags.of(0))
            } else {
                @Suppress("DEPRECATION")
                pm.getPackageInfo(packageName, 0)
            }
            true
        } catch (_: Exception) {
            false
        }
    }

    fun evaluateOptions(
        context: Context,
        options: List<RecommendedAppOption>
    ): List<RecommendedAppOption> = options.map { option ->
        option.copy(
            isInstalled = option.packageNames.any { pkg -> isPackageInstalled(context, pkg) }
        )
    }
}
