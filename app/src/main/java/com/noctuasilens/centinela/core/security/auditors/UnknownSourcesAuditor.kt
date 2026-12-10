package com.noctuasilens.centinela.core.security.auditors

import android.Manifest
import android.content.Context
import android.content.pm.ApplicationInfo
import android.content.pm.PackageInfo
import android.content.pm.PackageManager
import android.os.Build
import android.provider.Settings
import com.noctuasilens.centinela.core.security.SecurityAuditor
import com.noctuasilens.centinela.domain.model.CheckCategory
import com.noctuasilens.centinela.domain.model.CheckEducation
import com.noctuasilens.centinela.domain.model.CheckStatus
import com.noctuasilens.centinela.domain.model.RemedyAction
import com.noctuasilens.centinela.domain.model.SecurityCheck
import com.noctuasilens.centinela.domain.model.UserRank

/**
 * Diagnóstico (Nivel Vigilante): Control de Instalación de Apps Desconocidas (Sideloading)
 * Componente SDK: PackageManager (REQUEST_INSTALL_PACKAGES)
 * Criterio: Detecta apps de terceros (navegadores, mensajería, gestores de archivos) con permiso
 * activo para instalar APKs externos.
 */
class UnknownSourcesAuditor : SecurityAuditor {
    override val checkId: String = "unknown_sources"

    private val trustedStorePackages = setOf(
        "com.android.vending",          // Google Play Store
        "org.fdroid.fdroid",            // F-Droid
        "com.aurora.store",             // Aurora Store
        "dev.imranr.obtainium",         // Obtainium
        "com.sec.android.app.samsungapps" // Galaxy Store
    )

    private val education = CheckEducation(
        whyItMatters = "La vía más común de infección por troyanos bancarios y spyware en Android es la instalación de archivos APK descargados desde navegadores o chats (WhatsApp, Telegram). Revocar el permiso 'Instalar apps desconocidas' cierra esa puerta de entrada.",
        whatWeCheck = "Centinela revisa qué aplicaciones de terceros (como navegadores o apps de mensajería) tienen concedido el permiso REQUEST_INSTALL_PACKAGES para instalar otras aplicaciones.",
        stepByStepFix = listOf(
            "Pulsa 'Revisar fuentes' para abrir los ajustes de acceso especial / aplicaciones.",
            "Entra en 'Acceso especial de apps' → 'Instalar apps desconocidas'.",
            "Desactiva el permiso en navegadores (Chrome, Brave, etc.), apps de mensajería (WhatsApp, Telegram) y exploradores de archivos.",
            "Si necesitas instalar un APK verificado puntualmente, activa el permiso solo para ese momento y vuelve a apagarlo al terminar."
        )
    )

    override suspend fun audit(context: Context): SecurityCheck {
        val pm = context.packageManager
        val packages = try {
            @Suppress("DEPRECATION")
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                pm.getInstalledPackages(PackageManager.PackageInfoFlags.of(PackageManager.GET_PERMISSIONS.toLong()))
            } else {
                pm.getInstalledPackages(PackageManager.GET_PERMISSIONS)
            }
        } catch (_: Exception) {
            emptyList()
        }

        val installersEnabled = mutableListOf<String>()

        for (pkg in packages) {
            val appInfo = pkg.applicationInfo ?: continue
            val isSystemApp = (appInfo.flags and ApplicationInfo.FLAG_SYSTEM) != 0
            if (isSystemApp || pkg.packageName in trustedStorePackages) continue

            val requested = pkg.requestedPermissions ?: continue
            val flags = pkg.requestedPermissionsFlags ?: continue

            val index = requested.indexOf(Manifest.permission.REQUEST_INSTALL_PACKAGES)
            if (index >= 0) {
                val isGranted = (flags.getOrNull(index) ?: 0) and PackageInfo.REQUESTED_PERMISSION_GRANTED != 0
                if (isGranted) {
                    installersEnabled.add(appInfo.loadLabel(pm).toString())
                }
            }
        }

        return if (installersEnabled.isEmpty()) {
            SecurityCheck(
                id = checkId,
                title = "Instalación de Apps Desconocidas",
                shortDescription = "Ninguna app de terceros puede instalar APKs.",
                status = CheckStatus.SECURE,
                technicalDetails = "No se detectaron navegadores, chats ni utilidades de terceros con permiso activo para instalar aplicaciones externas.",
                category = CheckCategory.APP_INSTALLATION,
                rank = UserRank.VIGILANTE,
                pointsWeight = 6,
                remedyAction = RemedyAction.None,
                education = education
            )
        } else {
            val preview = installersEnabled.take(5).joinToString("\n• ")
            val extra = if (installersEnabled.size > 5) "\n… y ${installersEnabled.size - 5} más." else ""
            SecurityCheck(
                id = checkId,
                title = "Instalación de Apps Desconocidas",
                shortDescription = "${installersEnabled.size} apps autorizadas para instalar APKs.",
                status = CheckStatus.WARNING,
                technicalDetails = "Estas aplicaciones tienen permiso para instalar otras apps externas:\n• $preview$extra",
                category = CheckCategory.APP_INSTALLATION,
                rank = UserRank.VIGILANTE,
                pointsWeight = 6,
                remedyAction = RemedyAction.OpenSettings(
                    intentAction = Settings.ACTION_MANAGE_UNKNOWN_APP_SOURCES,
                    label = "Revisar fuentes",
                    fallbackActions = listOf(
                        Settings.ACTION_APPLICATION_SETTINGS,
                        Settings.ACTION_SECURITY_SETTINGS
                    )
                ),
                education = education
            )
        }
    }
}
