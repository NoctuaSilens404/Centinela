package com.noctuasilens.centinela.core.security.auditors

import android.content.ComponentName
import android.content.Context
import android.provider.Settings
import android.view.autofill.AutofillManager
import com.noctuasilens.centinela.core.security.SecurityAuditor
import com.noctuasilens.centinela.domain.model.CheckCategory
import com.noctuasilens.centinela.domain.model.CheckEducation
import com.noctuasilens.centinela.domain.model.CheckStatus
import com.noctuasilens.centinela.domain.model.RecommendedAppOption
import com.noctuasilens.centinela.domain.model.RemedyAction
import com.noctuasilens.centinela.domain.model.SecurityCheck
import com.noctuasilens.centinela.domain.model.UserRank

/**
 * Diagnóstico (Nivel Aprendiz): Gestor y Generador de Contraseñas / Autocompletado
 * Componente SDK: AutofillManager + Settings.Secure ("autofill_service") + PackageManager
 */
class PasswordManagerAuditor : SecurityAuditor {
    override val checkId: String = "password_manager"

    private val baseOptions = listOf(
        RecommendedAppOption(
            name = "KeePassDX (Bóveda Local)",
            packageNames = listOf(
                "com.kunzisoft.keepass.free",
                "com.kunzisoft.keepass.libre",
                "com.kunzisoft.keepass.pro"
            ),
            points = 9,
            tierLabel = "Recomendada Noctua · +9 pts",
            reason = "Bóveda 100% local offline sin servidores externos: código abierto, formato .kdbx auditado y generador criptográfico integrado.",
            storeUrl = "https://f-droid.org/packages/com.kunzisoft.keepass.free/",
            storeLabel = "F-Droid"
        ),
        RecommendedAppOption(
            name = "Bitwarden",
            packageNames = listOf("com.x8bit.bitwarden"),
            points = 8,
            tierLabel = "Muy recomendada · +8 pts",
            reason = "Gestor de código abierto auditado con cifrado Zero-Knowledge, generador de contraseñas y sincronización cifrada.",
            storeUrl = "https://play.google.com/store/apps/details?id=com.x8bit.bitwarden",
            storeLabel = "Play Store"
        ),
        RecommendedAppOption(
            name = "Proton Pass",
            packageNames = listOf("proton.android.pass"),
            points = 7,
            tierLabel = "Buena opción · +7 pts",
            reason = "Bóveda cifrada de extremo a extremo de código abierto, con generador de claves y alias de correo para ocultar tu email real.",
            storeUrl = "https://play.google.com/store/apps/details?id=proton.android.pass",
            storeLabel = "Play Store"
        )
    )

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
        val evaluated = InstalledAppScanner.evaluateOptions(context, baseOptions)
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

        val configuredPackage = configuredComponentRaw?.let {
            ComponentName.unflattenFromString(it)?.packageName
        }
        val activeRecommended = evaluated.firstOrNull { opt ->
            configuredPackage != null && opt.packageNames.contains(configuredPackage)
        }
        val bestInstalled = evaluated.filter { it.isInstalled }.maxByOrNull { it.points }
        val hasConfiguredService = hasEnabledViaApi || !configuredComponentRaw.isNullOrBlank()
        val maxPts = 9

        if (autofillManager == null && !hasConfiguredService && bestInstalled == null) {
            return SecurityCheck(
                id = checkId,
                title = "Gestor de Contraseñas",
                shortDescription = "El servicio de autocompletado del sistema no está disponible.",
                status = CheckStatus.UNKNOWN,
                technicalDetails = "El dispositivo no reportó soporte para la API nativa de AutofillManager.",
                category = CheckCategory.IDENTITY_CREDENTIALS,
                rank = UserRank.APRENDIZ,
                pointsWeight = maxPts,
                earnedPoints = 0,
                remedyAction = RemedyAction.None,
                education = education,
                recommendedApps = evaluated
            )
        }

        return when {
            activeRecommended != null -> {
                SecurityCheck(
                    id = checkId,
                    title = "Gestor de Contraseñas",
                    shortDescription = "Autocompletado activo (${activeRecommended.name} · +${activeRecommended.points} pts).",
                    status = CheckStatus.SECURE,
                    technicalDetails = "El sistema tiene configurado '${activeRecommended.name}' como gestor y generador en Autocompletado (+${activeRecommended.points}/$maxPts pts).",
                    category = CheckCategory.IDENTITY_CREDENTIALS,
                    rank = UserRank.APRENDIZ,
                    pointsWeight = maxPts,
                    earnedPoints = activeRecommended.points,
                    remedyAction = RemedyAction.None,
                    education = education,
                    recommendedApps = evaluated
                )
            }
            hasConfiguredService -> {
                val serviceLabel = resolveAutofillAppName(context, configuredComponentRaw) ?: "Servicio del sistema"
                val earned = if (bestInstalled != null) {
                    (bestInstalled.points - 2).coerceAtLeast(5)
                } else {
                    5
                }
                val description = "Autocompletado activo ($serviceLabel · +$earned pts)."
                val details = if (bestInstalled != null) {
                    "Tienes activo '$serviceLabel' (+$earned/$maxPts pts), aunque ${bestInstalled.name} ya está instalado. Selecciónalo en Autocompletado para alcanzar +${bestInstalled.points} pts."
                } else {
                    "Tienes activo '$serviceLabel' como autocompletado (+$earned/$maxPts pts). Migrar a KeePassDX (+9 pts), Bitwarden (+8 pts) o Proton Pass (+7 pts) te da cifrado Zero-Knowledge auditable."
                }

                SecurityCheck(
                    id = checkId,
                    title = "Gestor de Contraseñas",
                    shortDescription = description,
                    status = CheckStatus.WARNING,
                    technicalDetails = details,
                    category = CheckCategory.IDENTITY_CREDENTIALS,
                    rank = UserRank.APRENDIZ,
                    pointsWeight = maxPts,
                    earnedPoints = earned,
                    remedyAction = RemedyAction.OpenSettings(
                        intentAction = Settings.ACTION_PRIVACY_SETTINGS,
                        label = "Cambiar Autocompletado",
                        fallbackActions = listOf(Settings.ACTION_SETTINGS)
                    ),
                    education = education,
                    recommendedApps = evaluated
                )
            }
            bestInstalled != null -> {
                val partial = (bestInstalled.points - 3).coerceAtLeast(3)
                SecurityCheck(
                    id = checkId,
                    title = "Gestor de Contraseñas",
                    shortDescription = "${bestInstalled.name} instalado, falta activar Autocompletado (+$partial pts).",
                    status = CheckStatus.WARNING,
                    technicalDetails = "Tienes instalado ${bestInstalled.name}, pero no está seleccionado en el Autocompletado del sistema. Actívalo para obtener +${bestInstalled.points}/$maxPts pts.",
                    category = CheckCategory.IDENTITY_CREDENTIALS,
                    rank = UserRank.APRENDIZ,
                    pointsWeight = maxPts,
                    earnedPoints = partial,
                    remedyAction = RemedyAction.OpenSettings(
                        intentAction = Settings.ACTION_PRIVACY_SETTINGS,
                        label = "Activar Autocompletado",
                        fallbackActions = listOf(Settings.ACTION_SETTINGS)
                    ),
                    education = education,
                    recommendedApps = evaluated
                )
            }
            else -> {
                SecurityCheck(
                    id = checkId,
                    title = "Gestor de Contraseñas",
                    shortDescription = "Sin gestor de contraseñas configurado (0/$maxPts pts).",
                    status = CheckStatus.WARNING,
                    technicalDetails = "No hay un servicio de autocompletado activo en Android. Configura KeePassDX (+9 pts), Bitwarden (+8 pts) o Proton Pass (+7 pts).",
                    category = CheckCategory.IDENTITY_CREDENTIALS,
                    rank = UserRank.APRENDIZ,
                    pointsWeight = maxPts,
                    earnedPoints = 0,
                    remedyAction = RemedyAction.OpenSettings(
                        intentAction = Settings.ACTION_PRIVACY_SETTINGS,
                        label = "Configurar Autocompletado",
                        fallbackActions = listOf(
                            Settings.ACTION_INPUT_METHOD_SETTINGS,
                            Settings.ACTION_SETTINGS
                        )
                    ),
                    education = education,
                    recommendedApps = evaluated
                )
            }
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
