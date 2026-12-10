package com.noctuasilens.centinela.core.security.auditors

import android.app.KeyguardManager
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
 * Diagnóstico: Bloqueo de Pantalla
 * Componente SDK: KeyguardManager.isDeviceSecure
 * Criterio: Verifica presencia de PIN, patrón, contraseña o biometría activa.
 */
class ScreenLockAuditor : SecurityAuditor {
    override val checkId: String = "screen_lock"

    private val education = CheckEducation(
        whyItMatters = "Es la primera línea de defensa si pierdes o te roban el teléfono. Sin un bloqueo robusto, cualquiera con acceso físico puede entrar a tus cuentas bancarias, correos, fotos y códigos de verificación.",
        whatWeCheck = "Centinela consulta directamente KeyguardManager.isDeviceSecure para confirmar que existe un método de bloqueo respaldado por credencial criptográfica.",
        stepByStepFix = listOf(
            "Abre Ajustes de Seguridad en tu dispositivo.",
            "Entra en Bloqueo de pantalla.",
            "Elige Contraseña e introduce una clave alfanumérica de más de 8 caracteres (mayúsculas, minúsculas, números y símbolos).",
            "Si activas biometría por comodidad, recuerda que en situaciones de riesgo puedes bloquearla temporalmente con el modo Bloqueo (Lockdown) desde el menú de apagado."
        ),
        securityScale = listOf(
            "Patrón (Menor seguridad)" to "El trazo puede deducirse con facilidad por el rastro o marcas de grasa que dejan los dedos sobre la pantalla, además de ser fácil de memorizar al observarlo.",
            "PIN numérico (Seguridad básica)" to "Al estar limitado únicamente a números (habitualmente de 4 o 6 dígitos), ofrece un margen de combinaciones reducido. Además, usar dígitos repetidos (0000, 1111), secuencias (1234) o fechas de cumpleaños —fáciles de obtener mediante ingeniería social— vuelve el PIN tan predecible que equivale prácticamente a no tener bloqueo.",
            "Biometría: huella o rostro (Conveniente, menor privacidad física)" to "Resulta muy práctica en el uso diario, pero los rasgos biométricos no son información privada: ante un escenario de coacción física o requerimiento externo, tu dedo o tu rostro pueden usarse para desbloquear el equipo sin tu consentimiento activo.",
            "Contraseña alfanumérica larga (Máxima seguridad y privacidad)" to "Es la opción más sólida: más de 8 caracteres combinando mayúsculas, minúsculas, números y signos. Además, al ser un dato que solo reside en tu memoria, forma parte de tu privacidad y cuenta con mayor resguardo frente a requerimientos para revelar información personal."
        )
    )

    override suspend fun audit(context: Context): SecurityCheck {
        val keyguardManager = context.getSystemService(Context.KEYGUARD_SERVICE) as? KeyguardManager
        val isSecure = keyguardManager?.isDeviceSecure == true

        return if (isSecure) {
            SecurityCheck(
                id = checkId,
                title = "Bloqueo de Pantalla",
                shortDescription = "Protección física con PIN, patrón, clave o biometría.",
                status = CheckStatus.SECURE,
                technicalDetails = "El dispositivo cuenta con un mecanismo de bloqueo criptográfico y autenticación activa.",
                category = CheckCategory.PHYSICAL_DEVICE,
                rank = UserRank.POLLUELO,
                pointsWeight = 12,
                remedyAction = RemedyAction.None,
                education = education
            )
        } else {
            SecurityCheck(
                id = checkId,
                title = "Bloqueo de Pantalla",
                shortDescription = "Sin bloqueo seguro activo.",
                status = CheckStatus.DANGER,
                technicalDetails = "Cualquier persona con acceso físico al dispositivo puede acceder a tus fotos, chats y aplicaciones.",
                category = CheckCategory.PHYSICAL_DEVICE,
                rank = UserRank.POLLUELO,
                pointsWeight = 12,
                remedyAction = RemedyAction.OpenSettings(
                    intentAction = Settings.ACTION_SECURITY_SETTINGS,
                    label = "Configurar Bloqueo"
                ),
                education = education
            )
        }
    }
}
