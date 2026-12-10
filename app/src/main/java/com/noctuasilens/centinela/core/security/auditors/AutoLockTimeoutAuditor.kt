package com.noctuasilens.centinela.core.security.auditors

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
 * Diagnóstico (Nivel Polluelo): Tiempo de Bloqueo Automático de Pantalla
 * Componente SDK: Settings.System.SCREEN_OFF_TIMEOUT
 * Criterio: Higiene física básica — tiempo de espera <= 60 segundos para evitar sesiones abiertas por descuido.
 */
class AutoLockTimeoutAuditor : SecurityAuditor {
    override val checkId: String = "auto_lock_timeout"

    private val education = CheckEducation(
        whyItMatters = "Si dejas tu teléfono sobre una mesa con un tiempo de apagado de 5 o 10 minutos, cualquiera puede tomarlo desbloqueado y acceder a tus apps sin necesidad de conocer tu contraseña.",
        whatWeCheck = "Centinela consulta Settings.System.SCREEN_OFF_TIMEOUT para verificar que la pantalla se apague automáticamente en 60 segundos o menos.",
        stepByStepFix = listOf(
            "Pulsa 'Ajustes de Pantalla'.",
            "Entra en 'Tiempo de espera de la pantalla' (o Suspender).",
            "Selecciona 30 segundos o 1 minuto como máximo."
        )
    )

    override suspend fun audit(context: Context): SecurityCheck {
        val timeoutMs = try {
            Settings.System.getInt(
                context.contentResolver,
                Settings.System.SCREEN_OFF_TIMEOUT,
                60_000
            )
        } catch (_: Exception) {
            60_000
        }

        val seconds = (timeoutMs / 1000).coerceAtLeast(1)

        return if (timeoutMs in 1..60_000) {
            SecurityCheck(
                id = checkId,
                title = "Bloqueo Automático",
                shortDescription = "Tiempo de espera óptimo (${seconds}s).",
                status = CheckStatus.SECURE,
                technicalDetails = "Tu pantalla se apaga automáticamente tras $seconds segundos de inactividad, reduciendo la ventana de exposición física.",
                category = CheckCategory.SESSION_TIMEOUT,
                rank = UserRank.POLLUELO,
                pointsWeight = 4,
                remedyAction = RemedyAction.None,
                education = education
            )
        } else {
            val minutes = seconds / 60
            val readable = if (minutes >= 1) "$minutes min" else "${seconds}s"
            SecurityCheck(
                id = checkId,
                title = "Bloqueo Automático",
                shortDescription = "Tiempo de espera prolongado ($readable).",
                status = CheckStatus.WARNING,
                technicalDetails = "Tu pantalla permanece encendida $readable tras dejar de usarla. Se recomienda configurarla en 30 o 60 segundos.",
                category = CheckCategory.SESSION_TIMEOUT,
                rank = UserRank.POLLUELO,
                pointsWeight = 4,
                remedyAction = RemedyAction.OpenSettings(
                    intentAction = Settings.ACTION_DISPLAY_SETTINGS,
                    label = "Ajustes de Pantalla"
                ),
                education = education
            )
        }
    }
}
