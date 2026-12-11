package com.noctuasilens.centinela.core.security.auditors

import android.content.ComponentName
import android.content.Context
import android.provider.Settings
import com.noctuasilens.centinela.core.security.SecurityAuditor
import com.noctuasilens.centinela.domain.model.CheckCategory
import com.noctuasilens.centinela.domain.model.CheckEducation
import com.noctuasilens.centinela.domain.model.CheckStatus
import com.noctuasilens.centinela.domain.model.RecommendedAppOption
import com.noctuasilens.centinela.domain.model.RemedyAction
import com.noctuasilens.centinela.domain.model.SecurityCheck
import com.noctuasilens.centinela.domain.model.UserRank

/**
 * Diagnóstico: Teclado Privado sin Telemetría en la Nube
 * Evalúa si el método de entrada activo o instalado es un teclado offline auditado (HeliBoard, FUTO, AnySoftKeyboard).
 */
class PrivateKeyboardAuditor : SecurityAuditor {
    override val checkId: String = "private_keyboard"

    private val baseOptions = listOf(
        RecommendedAppOption(
            name = "HeliBoard",
            packageNames = listOf("org.dslul.openboard.inputmethod.latin", "helium314.keyboard"),
            points = 5,
            tierLabel = "Recomendada Noctua · +5 pts",
            reason = "Código abierto sin permiso de Internet: es técnicamente imposible que envíe lo que tecleas fuera del teléfono.",
            storeUrl = "https://f-droid.org/packages/helium314.keyboard/",
            storeLabel = "F-Droid"
        ),
        RecommendedAppOption(
            name = "FUTO Keyboard",
            packageNames = listOf("org.futo.inputmethod.latin.playstore", "org.futo.inputmethod.latin"),
            points = 5,
            tierLabel = "Recomendada Noctua · +5 pts",
            reason = "Teclado moderno con dictado por voz 100% offline, autocorrección local y cero conexión a servidores externos.",
            storeUrl = "https://play.google.com/store/apps/details?id=org.futo.inputmethod.latin.playstore",
            storeLabel = "Play Store"
        ),
        RecommendedAppOption(
            name = "AnySoftKeyboard",
            packageNames = listOf("com.menny.android.anysoftkeyboard"),
            points = 3,
            tierLabel = "Buena opción · +3 pts",
            reason = "Teclado veterano de código abierto con funcionamiento local y modo incógnito automático en campos sensibles.",
            storeUrl = "https://f-droid.org/packages/com.menny.android.anysoftkeyboard/",
            storeLabel = "F-Droid"
        )
    )

    private val education = CheckEducation(
        whyItMatters = "Todo lo que escribes —contraseñas, mensajes privados, búsquedas y datos bancarios— pasa primero por tu teclado. Los teclados comerciales conectados a la nube suelen recopilar telemetría y patrones de escritura.",
        whatWeCheck = "Centinela consulta el teclado activo del sistema (DEFAULT_INPUT_METHOD) y verifica localmente si utilizas un teclado offline auditado.",
        stepByStepFix = listOf(
            "Instala un teclado offline sin telemetría como HeliBoard (+5 pts), FUTO Keyboard (+5 pts) o AnySoftKeyboard (+3 pts).",
            "Pulsa 'Configurar teclado' para habilitarlo en Idioma y entrada de texto.",
            "Selecciónalo como teclado predeterminado del sistema."
        ),
        securityScale = listOf(
            "Teclado en la nube con telemetría (0 pts)" to "Gboard, SwiftKey o teclados OEM envían estadísticas de uso o predicciones a servidores externos.",
            "Teclado abierto offline básico: AnySoftKeyboard (+3 pts)" to "Código abierto y funcionamiento local sin aprendizaje en la nube.",
            "Teclado sin permiso de Internet: HeliBoard o FUTO (+5 pts)" to "Aislamiento total de red; nada de lo que escribes puede salir de tu dispositivo."
        )
    )

    override suspend fun audit(context: Context): SecurityCheck {
        val evaluated = InstalledAppScanner.evaluateOptions(context, baseOptions)
        val activeImeRaw = try {
            Settings.Secure.getString(context.contentResolver, Settings.Secure.DEFAULT_INPUT_METHOD)
        } catch (_: Exception) {
            null
        }
        val activePackage = activeImeRaw?.let { ComponentName.unflattenFromString(it)?.packageName }

        val activeOption = evaluated.firstOrNull { opt ->
            activePackage != null && opt.packageNames.contains(activePackage)
        }
        val bestInstalled = evaluated.filter { it.isInstalled }.maxByOrNull { it.points }

        val maxPts = 5
        val earned = when {
            activeOption != null -> activeOption.points
            bestInstalled != null -> (bestInstalled.points - 1).coerceAtLeast(1)
            else -> 0
        }

        val status = if (activeOption != null) CheckStatus.SECURE else CheckStatus.WARNING

        val shortDesc = when {
            activeOption != null -> "Teclado privado activo: ${activeOption.name} (+$earned pts)."
            bestInstalled != null -> "${bestInstalled.name} instalado, pero no está activo ($earned/$maxPts pts)."
            else -> "Teclado conectado a la nube o estándar activo (0/$maxPts pts)."
        }

        val techDetails = when {
            activeOption != null ->
                "Estás escribiendo con ${activeOption.name} (+$earned/$maxPts pts), un teclado enfocado en privacidad sin envío de escritura a la nube."
            bestInstalled != null ->
                "Tienes instalado ${bestInstalled.name}, pero el teclado activo actual es '$activePackage'. Actívalo en Ajustes de teclado para obtener los +${bestInstalled.points} pts completos."
            else ->
                "Tu teclado activo (${activePackage ?: "predeterminado"}) no garantiza operación offline sin telemetría. Instala HeliBoard (+5 pts), FUTO Keyboard (+5 pts) o AnySoftKeyboard (+3 pts)."
        }

        val remedy = if (activeOption == null) {
            RemedyAction.OpenSettings(
                intentAction = Settings.ACTION_INPUT_METHOD_SETTINGS,
                label = "Configurar teclado",
                fallbackActions = listOf(Settings.ACTION_SETTINGS)
            )
        } else {
            RemedyAction.None
        }

        return SecurityCheck(
            id = checkId,
            title = "Teclado Privado Offline",
            shortDescription = shortDesc,
            status = status,
            technicalDetails = techDetails,
            category = CheckCategory.PRIVATE_KEYBOARD,
            rank = UserRank.APRENDIZ,
            pointsWeight = maxPts,
            earnedPoints = earned,
            remedyAction = remedy,
            education = education,
            recommendedApps = evaluated
        )
    }
}
