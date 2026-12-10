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
 * Diagnóstico (Nivel Aprendiz): Auditoría Inteligente de Permisos Anómalos
 * Componente SDK: PackageManager.getInstalledPackages + ApplicationInfo.category
 * Criterio: En lugar de alertar por apps donde el permiso es esperado (ej. cámara en redes sociales),
 * detecta permisos de alto riesgo o inusuales según la categoría y propósito de cada app.
 */
class SensitivePermissionsAuditor : SecurityAuditor {
    override val checkId: String = "sensitive_permissions"

    private val simpleUtilityKeywords = listOf(
        "flashlight", "linterna", "torch",
        "calculator", "calculadora",
        "wallpaper", "fondo",
        "clock", "reloj", "alarm", "alarma",
        "compass", "brujula", "brújula",
        "cleaner", "limpiador", "booster",
        "notes", "notas", "notepad"
    )

    private val education = CheckEducation(
        whyItMatters = "El mayor riesgo no es que una app de videollamadas use la cámara, sino que una utilidad simple (como una linterna, calculadora o juego) tenga acceso a tu micrófono, ubicación, contactos o SMS sin necesitarlo.",
        whatWeCheck = "Centinela analiza localmente las apps instaladas por el usuario y cruza sus permisos concedidos con su categoría para detectar únicamente permisos inusuales o de alto riesgo (como SMS, registro de llamadas o ubicación continua en apps que no lo justifican).",
        stepByStepFix = listOf(
            "Pulsa 'Revisar permisos' para abrir Seguridad y privacidad y entra en 'Administrador de permisos'.",
            "Revisa las categorías críticas: SMS, Registro de llamadas, Ubicación, Micrófono y Cámara.",
            "Revoca cualquier permiso concedido a apps que no necesiten ese acceso para su función principal.",
            "Activa 'Pausar actividad de la app si no se usa' para que Android revoque permisos automáticamente en apps inactivas."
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

        val anomalousApps = mutableListOf<String>()

        for (pkg in packages) {
            val appInfo = pkg.applicationInfo ?: continue
            val isSystemApp = (appInfo.flags and ApplicationInfo.FLAG_SYSTEM) != 0
            if (isSystemApp || pkg.packageName == context.packageName) continue

            val granted = extractGrantedPermissions(pkg)
            if (granted.isEmpty()) continue

            val appName = appInfo.loadLabel(pm).toString()
            val suspiciousReasons = evaluateAnomalies(
                appName = appName,
                packageName = pkg.packageName,
                category = appInfo.category,
                granted = granted
            )

            if (suspiciousReasons.isNotEmpty()) {
                anomalousApps.add("$appName (${suspiciousReasons.joinToString(", ")})")
            }
        }

        return if (anomalousApps.isEmpty()) {
            SecurityCheck(
                id = checkId,
                title = "Permisos de Aplicaciones",
                shortDescription = "Sin permisos inusuales detectados en tus apps.",
                status = CheckStatus.SECURE,
                technicalDetails = "No se detectaron aplicaciones de terceros con permisos desproporcionados para su categoría (como SMS, llamadas o sensores en utilidades/juegos).",
                category = CheckCategory.APP_PERMISSIONS,
                rank = UserRank.APRENDIZ,
                pointsWeight = 7,
                remedyAction = RemedyAction.None,
                education = education
            )
        } else {
            val preview = anomalousApps.take(5).joinToString("\n• ")
            val extra = if (anomalousApps.size > 5) "\n… y ${anomalousApps.size - 5} más." else ""
            SecurityCheck(
                id = checkId,
                title = "Permisos de Aplicaciones",
                shortDescription = "${anomalousApps.size} apps con permisos inusuales o de alto riesgo.",
                status = CheckStatus.WARNING,
                technicalDetails = "Se detectaron permisos poco habituales para el tipo de aplicación:\n• $preview$extra",
                category = CheckCategory.APP_PERMISSIONS,
                rank = UserRank.APRENDIZ,
                pointsWeight = 7,
                remedyAction = RemedyAction.OpenSettings(
                    intentAction = Settings.ACTION_SECURITY_SETTINGS,
                    label = "Revisar permisos",
                    fallbackActions = listOf(
                        Settings.ACTION_PRIVACY_SETTINGS,
                        Settings.ACTION_APPLICATION_SETTINGS
                    )
                ),
                education = education
            )
        }
    }

    private fun extractGrantedPermissions(pkg: PackageInfo): Set<String> {
        val requested = pkg.requestedPermissions ?: return emptySet()
        val flags = pkg.requestedPermissionsFlags ?: return emptySet()
        val granted = mutableSetOf<String>()
        for (i in requested.indices) {
            val isGranted = (flags.getOrNull(i) ?: 0) and PackageInfo.REQUESTED_PERMISSION_GRANTED != 0
            if (isGranted) granted.add(requested[i])
        }
        return granted
    }

    private fun evaluateAnomalies(
        appName: String,
        packageName: String,
        category: Int,
        granted: Set<String>
    ): List<String> {
        val reasons = mutableListOf<String>()
        val normalized = "${appName.lowercase()} ${packageName.lowercase()}"
        val isSimpleUtility = simpleUtilityKeywords.any { normalized.contains(it) }

        // 1. Permisos críticos casi nunca justificados en apps de terceros
        if (Manifest.permission.READ_SMS in granted || Manifest.permission.RECEIVE_SMS in granted) {
            reasons.add("Lectura de SMS")
        }
        if (Manifest.permission.READ_CALL_LOG in granted) {
            reasons.add("Registro de llamadas")
        }
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q &&
            Manifest.permission.ACCESS_BACKGROUND_LOCATION in granted &&
            category != ApplicationInfo.CATEGORY_MAPS
        ) {
            reasons.add("Ubicación en 2º plano")
        }

        // 2. Permisos inusuales según categoría o utilidad simple
        if (isSimpleUtility) {
            if (Manifest.permission.RECORD_AUDIO in granted) reasons.add("Micrófono en utilidad")
            if (Manifest.permission.ACCESS_FINE_LOCATION in granted) reasons.add("Ubicación en utilidad")
            if (Manifest.permission.READ_CONTACTS in granted) reasons.add("Contactos en utilidad")
            if (Manifest.permission.CAMERA in granted) reasons.add("Cámara en utilidad")
        } else if (category == ApplicationInfo.CATEGORY_GAME) {
            if (Manifest.permission.READ_CONTACTS in granted) reasons.add("Contactos en juego")
            if (Manifest.permission.ACCESS_FINE_LOCATION in granted) reasons.add("Ubicación en juego")
            if (Manifest.permission.CAMERA in granted) reasons.add("Cámara en juego")
        } else if (category == ApplicationInfo.CATEGORY_AUDIO || category == ApplicationInfo.CATEGORY_VIDEO) {
            if (Manifest.permission.READ_CONTACTS in granted) reasons.add("Contactos en app multimedia")
            if (Manifest.permission.ACCESS_FINE_LOCATION in granted) reasons.add("Ubicación en app multimedia")
        }

        return reasons.distinct()
    }
}
