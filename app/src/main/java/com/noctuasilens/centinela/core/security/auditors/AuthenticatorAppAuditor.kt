package com.noctuasilens.centinela.core.security.auditors

import android.content.Context
import com.noctuasilens.centinela.core.security.SecurityAuditor
import com.noctuasilens.centinela.domain.model.CheckCategory
import com.noctuasilens.centinela.domain.model.CheckEducation
import com.noctuasilens.centinela.domain.model.CheckStatus
import com.noctuasilens.centinela.domain.model.RecommendedAppOption
import com.noctuasilens.centinela.domain.model.RemedyAction
import com.noctuasilens.centinela.domain.model.SecurityCheck
import com.noctuasilens.centinela.domain.model.UserRank

/**
 * Diagnóstico (Nivel Vigilante): Autenticación en Dos Pasos sin SMS (App TOTP / 2FA)
 * Evalúa la app 2FA instalada con puntuación escalonada según transparencia y cifrado de bóveda.
 */
class AuthenticatorAppAuditor : SecurityAuditor {
    override val checkId: String = "authenticator_2fa"

    private val baseOptions = listOf(
        RecommendedAppOption(
            name = "Aegis Authenticator",
            packageNames = listOf("com.beemdevelopment.aegis"),
            points = 9,
            tierLabel = "Recomendada Noctua · +9 pts",
            reason = "100% código abierto, bóveda cifrada localmente con contraseña o biometría, respaldos exportables y cero rastreadores.",
            storeUrl = "https://f-droid.org/packages/com.beemdevelopment.aegis/",
            storeLabel = "F-Droid"
        ),
        RecommendedAppOption(
            name = "Ente Auth",
            packageNames = listOf("io.ente.auth"),
            points = 8,
            tierLabel = "Muy recomendada · +8 pts",
            reason = "Código abierto con cifrado de extremo a extremo y sincronización opcional multidispositivo.",
            storeUrl = "https://f-droid.org/packages/io.ente.auth/",
            storeLabel = "F-Droid"
        ),
        RecommendedAppOption(
            name = "2FAS Auth",
            packageNames = listOf("com.twofasapp"),
            points = 7,
            tierLabel = "Buena opción · +7 pts",
            reason = "Código abierto, sin cuentas obligatorias y respaldos cifrados sencillos para principiantes.",
            storeUrl = "https://play.google.com/store/apps/details?id=com.twofasapp",
            storeLabel = "Play Store"
        )
    )

    private val otherAuthenticators = mapOf(
        "com.bitwarden.authenticator" to "Bitwarden Authenticator",
        "com.x8bit.bitwarden" to "Bitwarden",
        "proton.android.authenticator" to "Proton Authenticator",
        "proton.android.pass" to "Proton Pass",
        "com.yubico.yubioath" to "Yubico Authenticator",
        "com.kunzisoft.keepass.free" to "KeePassDX",
        "com.kunzisoft.keepass.libre" to "KeePassDX",
        "com.google.android.apps.authenticator2" to "Google Authenticator",
        "com.azure.authenticator" to "Microsoft Authenticator",
        "com.authy.authy" to "Authy"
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
        val evaluated = InstalledAppScanner.evaluateOptions(context, baseOptions)
        val bestRecommended = evaluated.filter { it.isInstalled }.maxByOrNull { it.points }
        val otherInstalled = otherAuthenticators
            .filterKeys { pkg -> InstalledAppScanner.isPackageInstalled(context, pkg) }
            .values
            .distinct()

        val maxPts = 9

        return when {
            bestRecommended != null -> {
                SecurityCheck(
                    id = checkId,
                    title = "Autenticación 2FA sin SMS",
                    shortDescription = "Autenticador detectado (${bestRecommended.name} · +${bestRecommended.points} pts).",
                    status = CheckStatus.SECURE,
                    technicalDetails = "Se detectó ${bestRecommended.name} (+${bestRecommended.points}/$maxPts pts). Recuerda guardar un respaldo cifrado de tus códigos de recuperación.",
                    category = CheckCategory.TWO_FACTOR_AUTH,
                    rank = UserRank.VIGILANTE,
                    pointsWeight = maxPts,
                    earnedPoints = bestRecommended.points,
                    remedyAction = RemedyAction.None,
                    education = education,
                    recommendedApps = evaluated
                )
            }
            otherInstalled.isNotEmpty() -> {
                val partialPts = 5
                SecurityCheck(
                    id = checkId,
                    title = "Autenticación 2FA sin SMS",
                    shortDescription = "Autenticador detectado (${otherInstalled.first()} · +$partialPts pts).",
                    status = CheckStatus.SECURE,
                    technicalDetails = "Se detectó ${otherInstalled.joinToString(", ")} (+$partialPts/$maxPts pts). Para máxima privacidad, bóveda cifrada local y respaldos exportables, te recomendamos Aegis (+9 pts), Ente Auth (+8 pts) o 2FAS (+7 pts).",
                    category = CheckCategory.TWO_FACTOR_AUTH,
                    rank = UserRank.VIGILANTE,
                    pointsWeight = maxPts,
                    earnedPoints = partialPts,
                    remedyAction = RemedyAction.None,
                    education = education,
                    recommendedApps = evaluated
                )
            }
            else -> {
                SecurityCheck(
                    id = checkId,
                    title = "Autenticación 2FA sin SMS",
                    shortDescription = "No se detectó app autenticadora 2FA (0/$maxPts pts).",
                    status = CheckStatus.WARNING,
                    technicalDetails = "No se encontró ninguna app autenticadora TOTP reconocida. Depender solo de códigos por SMS te expone a ataques de SIM Swapping.",
                    category = CheckCategory.TWO_FACTOR_AUTH,
                    rank = UserRank.VIGILANTE,
                    pointsWeight = maxPts,
                    earnedPoints = 0,
                    remedyAction = RemedyAction.None,
                    education = education,
                    recommendedApps = evaluated
                )
            }
        }
    }
}
