package com.noctuasilens.centinela.core.security.auditors

import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import com.noctuasilens.centinela.core.security.SecurityAuditor
import com.noctuasilens.centinela.domain.model.CheckCategory
import com.noctuasilens.centinela.domain.model.CheckEducation
import com.noctuasilens.centinela.domain.model.CheckStatus
import com.noctuasilens.centinela.domain.model.RemedyAction
import com.noctuasilens.centinela.domain.model.SecurityCheck
import com.noctuasilens.centinela.domain.model.UserRank

/**
 * Diagnóstico (Nivel Vigilante): Autenticación en Dos Pasos sin SMS (App TOTP / 2FA)
 * Componente SDK: PackageManager
 * Criterio: Verifica presencia de un autenticador dedicado (Aegis, Ente Auth, 2FAS, Bitwarden, etc.).
 */
class AuthenticatorAppAuditor : SecurityAuditor {
    override val checkId: String = "authenticator_2fa"

    private val knownAuthenticators = mapOf(
        "com.beemdevelopment.aegis" to "Aegis Authenticator",
        "io.ente.auth" to "Ente Auth",
        "com.twofasapp" to "2FAS Auth",
        "com.bitwarden.authenticator" to "Bitwarden Authenticator",
        "com.x8bit.bitwarden" to "Bitwarden",
        "proton.android.authenticator" to "Proton Authenticator",
        "proton.android.pass" to "Proton Pass",
        "com.google.android.apps.authenticator2" to "Google Authenticator",
        "com.azure.authenticator" to "Microsoft Authenticator",
        "com.authy.authy" to "Authy",
        "org.fedorahosted.freeotp" to "FreeOTP",
        "org.liberty.android.freeotpplus" to "FreeOTP+",
        "com.kunzisoft.keepass.free" to "KeePassDX",
        "com.kunzisoft.keepass.libre" to "KeePassDX",
        "com.yubico.yubioath" to "Yubico Authenticator"
    )

    private val education = CheckEducation(
        whyItMatters = "Los códigos de verificación enviados por SMS pueden ser interceptados mediante robo de línea (SIM Swapping), ingeniería social a tu operadora o malware con permiso de lectura de SMS. Usar una app autenticadora TOTP protege tus cuentas incluso si roban tu contraseña.",
        whatWeCheck = "Centinela verifica localmente mediante PackageManager si tienes instalada una aplicación autenticadora 2FA dedicada para reemplazar los códigos por SMS.",
        stepByStepFix = listOf(
            "Instala una app autenticadora 2FA de código abierto y confiable (recomendadas: Aegis Authenticator, Ente Auth o 2FAS Auth).",
            "Entra a la configuración de seguridad de tus cuentas críticas (correo principal, bancos, redes sociales, GitHub).",
            "Cambia la verificación en dos pasos de 'SMS' a 'Aplicación de autenticación (TOTP)'.",
            "Guarda tus códigos de recuperación y un respaldo cifrado de tu bóveda 2FA fuera del teléfono (regla 3-2-1)."
        ),
        securityScale = listOf(
            "Sin segundo factor (Alto riesgo)" to "Si tu contraseña se filtra o es adivinada, el atacante entra directamente a tu cuenta.",
            "2FA por SMS (Riesgo moderado)" to "Mejor que nada, pero vulnerable a SIM Swapping, clonación de línea y lectura de mensajes en pantalla bloqueada.",
            "App autenticadora TOTP (Alta seguridad)" to "Genera códigos temporales sin depender de tu operadora telefónica ni de la red SMS.",
            "Llave de seguridad física FIDO2 / Passkey (Máxima seguridad)" to "Protege incluso contra sitios de phishing avanzados, ya que valida criptográficamente el dominio real."
        )
    )

    override suspend fun audit(context: Context): SecurityCheck {
        val pm = context.packageManager
        val installedAuthenticators = mutableListOf<String>()

        for ((pkg, displayName) in knownAuthenticators) {
            val exists = try {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                    pm.getPackageInfo(pkg, PackageManager.PackageInfoFlags.of(0))
                } else {
                    @Suppress("DEPRECATION")
                    pm.getPackageInfo(pkg, 0)
                }
                true
            } catch (_: Exception) {
                false
            }
            if (exists) {
                installedAuthenticators.add(displayName)
            }
        }

        val uniqueFound = installedAuthenticators.distinct()

        return if (uniqueFound.isNotEmpty()) {
            SecurityCheck(
                id = checkId,
                title = "Autenticación 2FA sin SMS",
                shortDescription = "Autenticador detectado (${uniqueFound.first()}).",
                status = CheckStatus.SECURE,
                technicalDetails = "Se detectó herramienta compatible con códigos TOTP: ${uniqueFound.joinToString(", ")}. Recuerda respaldar tu bóveda 2FA de forma cifrada.",
                category = CheckCategory.TWO_FACTOR_AUTH,
                rank = UserRank.VIGILANTE,
                pointsWeight = 9,
                remedyAction = RemedyAction.None,
                education = education
            )
        } else {
            SecurityCheck(
                id = checkId,
                title = "Autenticación 2FA sin SMS",
                shortDescription = "No se detectó app autenticadora 2FA instalada.",
                status = CheckStatus.WARNING,
                technicalDetails = "No se encontró ninguna app autenticadora TOTP reconocida en el dispositivo. Depender solo de códigos por SMS te expone a ataques de SIM Swapping.",
                category = CheckCategory.TWO_FACTOR_AUTH,
                rank = UserRank.VIGILANTE,
                pointsWeight = 9,
                remedyAction = RemedyAction.None,
                education = education
            )
        }
    }
}
