package com.noctuasilens.centinela.core.security.auditors

import android.content.ComponentName
import android.content.Context
import android.provider.Settings
import com.noctuasilens.centinela.core.security.SecurityAuditor
import com.noctuasilens.centinela.domain.model.CheckCategory
import com.noctuasilens.centinela.domain.model.CheckEducation
import com.noctuasilens.centinela.domain.model.CheckStatus
import com.noctuasilens.centinela.domain.model.RemedyAction
import com.noctuasilens.centinela.domain.model.SecurityCheck
import com.noctuasilens.centinela.domain.model.UserRank

/**
 * Diagnóstico (Nivel Gran Búho): Supervisión de Servicios de Accesibilidad (Anti-Spyware)
 * Componente SDK: Settings.Secure.ENABLED_ACCESSIBILITY_SERVICES
 */
class AccessibilityGuardAuditor : SecurityAuditor {
    override val checkId: String = "accessibility_guard"

    private val education = CheckEducation(
        whyItMatters = "Los servicios de accesibilidad pueden leer todo lo que aparece en pantalla (incluidas contraseñas, códigos 2FA y chats cifrados) y simular toques. Los troyanos bancarios y el stalkerware más sofisticados abusan de este permiso.",
        whatWeCheck = "Centinela lee Settings.Secure.ENABLED_ACCESSIBILITY_SERVICES para detectar qué servicios de accesibilidad están activos y ayudarte a confirmar que los reconoces.",
        stepByStepFix = listOf(
            "Pulsa 'Revisar Accesibilidad' para abrir el menú de Accesibilidad de Android.",
            "Entra en 'Apps instaladas' o 'Servicios descargados'.",
            "Desactiva cualquier servicio que no reconozcas o que no sea estrictamente necesario (como gestores de contraseñas o ayudas visuales legítimas)."
        )
    )

    override suspend fun audit(context: Context): SecurityCheck {
        val raw = try {
            Settings.Secure.getString(
                context.contentResolver,
                Settings.Secure.ENABLED_ACCESSIBILITY_SERVICES
            )
        } catch (_: Exception) {
            null
        }

        val services = raw
            ?.split(":")
            ?.map { it.trim() }
            ?.filter { it.isNotBlank() }
            ?: emptyList()

        if (services.isEmpty()) {
            return SecurityCheck(
                id = checkId,
                title = "Servicios de Accesibilidad",
                shortDescription = "Sin servicios de accesibilidad activos.",
                status = CheckStatus.SECURE,
                technicalDetails = "No hay servicios de accesibilidad activos leyendo tu pantalla ni interceptando toques.",
                category = CheckCategory.ACCESSIBILITY_GUARD,
                rank = UserRank.GRAN_BUHO,
                pointsWeight = 8,
                remedyAction = RemedyAction.None,
                education = education
            )
        }

        val pm = context.packageManager
        val labels = services.map { entry ->
            val pkg = ComponentName.unflattenFromString(entry)?.packageName ?: entry
            try {
                val appInfo = pm.getApplicationInfo(pkg, 0)
                pm.getApplicationLabel(appInfo).toString()
            } catch (_: Exception) {
                pkg
            }
        }.distinct()

        return SecurityCheck(
            id = checkId,
            title = "Servicios de Accesibilidad",
            shortDescription = "${labels.size} servicio(s) con lectura de pantalla activo(s).",
            status = CheckStatus.WARNING,
            technicalDetails = "Verifica que reconoces y necesitas cada servicio de accesibilidad activo:\n• ${labels.joinToString("\n• ")}",
            category = CheckCategory.ACCESSIBILITY_GUARD,
            rank = UserRank.GRAN_BUHO,
            pointsWeight = 8,
            remedyAction = RemedyAction.OpenSettings(
                intentAction = Settings.ACTION_ACCESSIBILITY_SETTINGS,
                label = "Revisar Accesibilidad"
            ),
            education = education
        )
    }
}
