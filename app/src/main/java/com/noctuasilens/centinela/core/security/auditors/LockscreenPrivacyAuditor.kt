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
 * Diagnóstico (Nivel Centinela): Privacidad de Notificaciones en Pantalla Bloqueada
 * Componente SDK: Settings.Secure ("lock_screen_allow_private_notifications" / "lock_screen_show_notifications")
 */
class LockscreenPrivacyAuditor : SecurityAuditor {
    override val checkId: String = "lockscreen_privacy"

    private val education = CheckEducation(
        whyItMatters = "Incluso con una contraseña alfanumérica larga, si las notificaciones muestran su contenido completo en la pantalla bloqueada, cualquiera que tome tu teléfono unos segundos puede leer códigos de verificación, mensajes bancarios o enlaces de recuperación sin desbloquearlo.",
        whatWeCheck = "Centinela consulta Settings.Secure para confirmar si Android oculta el contenido sensible de las notificaciones cuando el dispositivo está bloqueado.",
        stepByStepFix = listOf(
            "Pulsa el botón para abrir 'Notificaciones y barra de estado' (o entra desde Configuración → Notificaciones).",
            "Toca en 'Pantalla de bloqueo' → 'Mostrar notificaciones en la pantalla de bloqueo'.",
            "Selecciona 'Ocultar contenido sensible' o 'No mostrar notificaciones'.",
            "Regresa a Centinela para confirmar que la protección quedó activa."
        ),
        securityScale = listOf(
            "Mostrar todo el contenido bloqueado (Riesgo alto)" to "Expone códigos 2FA, chats privados y alertas bancarias a cualquiera que mire la pantalla.",
            "Ocultar contenido sensible (Recomendado)" to "Muestra que llegó una notificación pero exige desbloquear el equipo para leer el mensaje.",
            "No mostrar notificaciones en bloqueo (Máxima privacidad)" to "Oculta incluso qué aplicaciones te envían avisos mientras el teléfono está bloqueado."
        )
    )

    override suspend fun audit(context: Context): SecurityCheck {
        val showNotifications = try {
            Settings.Secure.getInt(context.contentResolver, "lock_screen_show_notifications", 1) == 1
        } catch (_: Exception) {
            true
        }

        val allowPrivate = try {
            Settings.Secure.getInt(context.contentResolver, "lock_screen_allow_private_notifications", 1) == 1
        } catch (_: Exception) {
            true
        }

        return if (!showNotifications || !allowPrivate) {
            val detail = if (!showNotifications) {
                "Las notificaciones están ocultas por completo en la pantalla de bloqueo."
            } else {
                "El contenido sensible de tus notificaciones permanece oculto hasta que desbloqueas el dispositivo."
            }
            SecurityCheck(
                id = checkId,
                title = "Privacidad en Pantalla Bloqueada",
                shortDescription = "Contenido sensible protegido en bloqueo.",
                status = CheckStatus.SECURE,
                technicalDetails = detail,
                category = CheckCategory.LOCKSCREEN_PRIVACY,
                rank = UserRank.CENTINELA,
                pointsWeight = 6,
                remedyAction = RemedyAction.None,
                education = education
            )
        } else {
            SecurityCheck(
                id = checkId,
                title = "Privacidad en Pantalla Bloqueada",
                shortDescription = "Notificaciones visibles sin desbloquear el equipo.",
                status = CheckStatus.WARNING,
                technicalDetails = "Tus notificaciones muestran contenido privado en la pantalla bloqueada. Ruta habitual: Configuración → Notificaciones y barra de estado → Pantalla de bloqueo.",
                category = CheckCategory.LOCKSCREEN_PRIVACY,
                rank = UserRank.CENTINELA,
                pointsWeight = 6,
                remedyAction = RemedyAction.OpenSettings(
                    intentAction = "android.settings.NOTIFICATION_SETTINGS",
                    label = "Abrir Notificaciones",
                    fallbackActions = listOf(
                        "android.settings.ALL_APPS_NOTIFICATION_SETTINGS",
                        Settings.ACTION_SOUND_SETTINGS
                    )
                ),
                education = education
            )
        }
    }
}
