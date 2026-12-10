package com.noctuasilens.centinela.core.security.auditors

import android.content.ComponentName
import android.content.Context
import android.provider.Settings
import android.view.autofill.AutofillManager
import com.noctuasilens.centinela.core.security.SecurityAuditor
import com.noctuasilens.centinela.domain.model.CheckCategory
import com.noctuasilens.centinela.domain.model.CheckEducation
import com.noctuasilens.centinela.domain.model.CheckStatus
import com.noctuasilens.centinela.domain.model.RemedyAction
import com.noctuasilens.centinela.domain.model.SecurityCheck
import com.noctuasilens.centinela.domain.model.UserRank

/**
 * Diagnóstico (Nivel Aprendiz): Gestor de Contraseñas / Autocompletado
 * Componente SDK: AutofillManager + Settings.Secure ("autofill_service")
 */
class PasswordManagerAuditor : SecurityAuditor {
    override val checkId: String = "password_manager"

    private val education = CheckEducation(
        whyItMatters = "Reutilizar la misma contraseña en distintos servicios es la causa principal de robo de cuentas cuando ocurre una filtración de datos. Un gestor te permite usar claves únicas y largas en cada sitio sin tener que memorizarlas.",
        whatWeCheck = "Centinela consulta AutofillManager y la configuración segura del sistema para confirmar si tienes un servicio de autocompletado de credenciales activo (como Bitwarden, Proton Pass o KeePassDX).",
        stepByStepFix = listOf(
            "Instala un gestor de contraseñas auditado y confiable (por ejemplo Bitwarden, Proton Pass o KeePassDX para bóveda 100% local).",
            "Abre Ajustes → Contraseñas y cuentas (o Sistema → Servicio de autocompletado).",
            "Selecciona tu gestor de contraseñas como servicio predeterminado.",
            "Protege tu bóveda con una contraseña maestra larga y única."
        ),
        securityScale = listOf(
            "Memorizar o repetir contraseñas (Alto riesgo)" to "Lleva a usar claves cortas o repetidas; si se filtra un servicio, quedan expuestos todos los demás.",
            "Autocompletado básico del navegador (Riesgo moderado)" to "Cómodo, pero suele carecer de aislamiento y, al no estar respaldado por una contraseña maestra independiente, las claves almacenadas pueden ser extraídas con facilidad por malware o con acceso a la sesión.",
            "Gestor dedicado o bóveda cifrada local (Recomendado)" to "Genera claves aleatorias únicas para cada cuenta, cifra la base de datos con una contraseña maestra y reduce errores de phishing al autocompletar solo en dominios legítimos."
        )
    )

    override suspend fun audit(context: Context): SecurityCheck {
        val autofillManager = context.getSystemService(AutofillManager::class.java)
        val configuredComponentRaw = try {
            Settings.Secure.getString(context.contentResolver, "autofill_service")
        } catch (_: Exception) {
            null
        }

        val hasEnabledViaApi = try {
            autofillManager?.hasEnabledAutofillServices() == true
        } catch (_: Exception) {
            false
        }

        val hasConfiguredService = hasEnabledViaApi || !configuredComponentRaw.isNullOrBlank()

        if (autofillManager == null && !hasConfiguredService) {
            return SecurityCheck(
                id = checkId,
                title = "Gestor de Contraseñas",
                shortDescription = "El servicio de autocompletado del sistema no está disponible.",
                status = CheckStatus.UNKNOWN,
                technicalDetails = "El dispositivo no reportó soporte para la API nativa de AutofillManager.",
                category = CheckCategory.IDENTITY_CREDENTIALS,
                rank = UserRank.APRENDIZ,
                pointsWeight = 9,
                remedyAction = RemedyAction.None,
                education = education
            )
        }

        return if (hasConfiguredService) {
            val serviceLabel = resolveAutofillAppName(context, configuredComponentRaw)
            val description = if (serviceLabel != null) {
                "Autocompletado activo ($serviceLabel)."
            } else {
                "Servicio de autocompletado de credenciales activo."
            }
            val details = if (serviceLabel != null) {
                "El sistema tiene configurado '$serviceLabel' como servicio de autocompletado para gestionar credenciales de forma segura."
            } else {
                "El sistema cuenta con un servicio de autocompletado configurado para gestionar contraseñas de forma segura."
            }

            SecurityCheck(
                id = checkId,
                title = "Gestor de Contraseñas",
                shortDescription = description,
                status = CheckStatus.SECURE,
                technicalDetails = details,
                category = CheckCategory.IDENTITY_CREDENTIALS,
                rank = UserRank.APRENDIZ,
                pointsWeight = 9,
                remedyAction = RemedyAction.None,
                education = education
            )
        } else {
            SecurityCheck(
                id = checkId,
                title = "Gestor de Contraseñas",
                shortDescription = "Sin gestor de contraseñas configurado en Autocompletado.",
                status = CheckStatus.WARNING,
                technicalDetails = "No hay un servicio de autocompletado activo en Android. Configurar una bóveda cifrada evita la reutilización de claves.",
                category = CheckCategory.IDENTITY_CREDENTIALS,
                rank = UserRank.APRENDIZ,
                pointsWeight = 9,
                remedyAction = RemedyAction.OpenSettings(
                    intentAction = Settings.ACTION_REQUEST_SET_AUTOFILL_SERVICE,
                    label = "Configurar Autocompletado",
                    fallbackActions = listOf(
                        Settings.ACTION_PRIVACY_SETTINGS,
                        Settings.ACTION_INPUT_METHOD_SETTINGS
                    ),
                    dataUri = "package:${context.packageName}"
                ),
                education = education
            )
        }
    }

    private fun resolveAutofillAppName(context: Context, componentRaw: String?): String? {
        if (componentRaw.isNullOrBlank()) return null
        val component = ComponentName.unflattenFromString(componentRaw) ?: return null
        return try {
            val pm = context.packageManager
            val appInfo = pm.getApplicationInfo(component.packageName, 0)
            pm.getApplicationLabel(appInfo).toString()
        } catch (_: Exception) {
            component.packageName
        }
    }
}
