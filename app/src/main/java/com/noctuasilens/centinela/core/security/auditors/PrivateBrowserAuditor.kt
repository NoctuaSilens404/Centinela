package com.noctuasilens.centinela.core.security.auditors

import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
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
 * Diagnóstico: Navegador Web Privado y Predeterminado
 * Evalúa si el usuario utiliza un navegador con bloqueo de rastreadores o motor independiente
 * de Chromium, asignando puntuación escalonada (hasta 5 pts).
 */
class PrivateBrowserAuditor : SecurityAuditor {
    override val checkId: String = "private_browser"

    private val baseOptions = listOf(
        RecommendedAppOption(
            name = "Firefox / Mull (Gecko)",
            packageNames = listOf(
                "org.mozilla.firefox",
                "org.mozilla.fenix",
                "us.spotco.fennec_dos",
                "org.mozilla.klar",
                "org.mozilla.focus"
            ),
            points = 5,
            tierLabel = "Recomendada Noctua · +5 pts",
            reason = "Motor Gecko independiente de Chromium/Google, soporte real de extensiones como uBlock Origin y modo Solo-HTTPS.",
            storeUrl = "https://play.google.com/store/apps/details?id=org.mozilla.firefox",
            storeLabel = "Play Store"
        ),
        RecommendedAppOption(
            name = "Brave Browser",
            packageNames = listOf("com.brave.browser", "com.brave.browser_beta"),
            points = 3,
            tierLabel = "Buena opción · +3 pts",
            reason = "Bloqueo nativo de rastreadores, publicidad y huella digital (fingerprinting) sin configurar extensiones, aunque basado en Chromium.",
            storeUrl = "https://play.google.com/store/apps/details?id=com.brave.browser",
            storeLabel = "Play Store"
        ),
        RecommendedAppOption(
            name = "DuckDuckGo Browser",
            packageNames = listOf("com.duckduckgo.mobile.android"),
            points = 3,
            tierLabel = "Buena opción · +3 pts",
            reason = "Limpieza instantánea de pestañas y cookies, bloqueo de rastreadores y buscador privado por defecto.",
            storeUrl = "https://play.google.com/store/apps/details?id=com.duckduckgo.mobile.android",
            storeLabel = "Play Store"
        )
    )

    private val education = CheckEducation(
        whyItMatters = "El navegador es la puerta principal de tu vida digital: si usas un navegador comercial con telemetría o sin bloqueo de rastreadores, decenas de empresas perfilan todo lo que buscas, lees y compras.",
        whatWeCheck = "Centinela detecta tu navegador predeterminado y comprueba qué navegadores enfocados en privacidad tienes instalados para otorgar puntos según su arquitectura y protección.",
        stepByStepFix = listOf(
            "Instala una de las opciones recomendadas abajo (Firefox con uBlock Origin para máxima independencia +5 pts, o Brave / DuckDuckGo +3 pts).",
            "Pulsa 'Elegir navegador predeterminado' para asignarlo como navegador principal del sistema.",
            "En Firefox, abre Complementos → instala uBlock Origin y activa 'Modo Solo HTTPS' en Ajustes."
        ),
        securityScale = listOf(
            "Navegador comercial con telemetría (0 pts)" to "Chrome, Samsung Internet o navegadores OEM envían métricas de uso y carecen de bloqueo estricto de rastreadores.",
            "Chromium endurecido: Brave o DuckDuckGo (+3 pts)" to "Excelente bloqueo de rastreadores de fábrica, aunque sigue dependiendo del motor Chromium.",
            "Motor independiente bien configurado: Firefox / Mull + uBlock (+5 pts)" to "Rompe el monopolio de Chromium, evita telemetría publicitaria y permite filtrado avanzado con uBlock Origin."
        )
    )

    override suspend fun audit(context: Context): SecurityCheck {
        val evaluated = InstalledAppScanner.evaluateOptions(context, baseOptions)
        val defaultBrowserPkg = resolveDefaultBrowserPackage(context)
        val bestInstalled = evaluated.filter { it.isInstalled }.maxByOrNull { it.points }
        val defaultMatchesOption = evaluated.firstOrNull { opt ->
            defaultBrowserPkg != null && opt.packageNames.contains(defaultBrowserPkg)
        }

        val maxPts = 5
        val earned = when {
            defaultMatchesOption != null -> defaultMatchesOption.points
            bestInstalled != null -> bestInstalled.points
            else -> 0
        }

        val status = when {
            earned >= maxPts -> CheckStatus.SECURE
            earned > 0 -> CheckStatus.SECURE
            else -> CheckStatus.WARNING
        }

        val activeName = defaultMatchesOption?.name ?: bestInstalled?.name
        val shortDesc = when {
            defaultMatchesOption != null ->
                "Navegador principal: ${defaultMatchesOption.name} (+${defaultMatchesOption.points} pts)."
            bestInstalled != null ->
                "${bestInstalled.name} instalado (+${bestInstalled.points} pts)."
            else ->
                "Sin navegador privado detectado (0/$maxPts pts)."
        }

        val techDetails = when {
            defaultMatchesOption != null && defaultMatchesOption.points == maxPts ->
                "Usas ${defaultMatchesOption.name} como navegador predeterminado (+${defaultMatchesOption.points}/$maxPts pts). Recuerda complementar Firefox con uBlock Origin para máxima defensa."
            defaultMatchesOption != null ->
                "Usas ${defaultMatchesOption.name} (+${defaultMatchesOption.points}/$maxPts pts). Si buscas evitar el motor Chromium y alcanzar +$maxPts pts, considera Firefox + uBlock Origin."
            bestInstalled != null ->
                "Se detectó ${bestInstalled.name} instalado (+${bestInstalled.points}/$maxPts pts), pero tu navegador predeterminado sigue siendo otro (${defaultBrowserPkg ?: "sistema"}). Cámbialo en Ajustes para proteger cada enlace que abras."
            else ->
                "Tu navegador actual (${defaultBrowserPkg ?: "estándar"}) no ofrece aislamiento avanzado ni bloqueo estricto de rastreadores. Instala Firefox (+5 pts), Brave (+3 pts) o DuckDuckGo (+3 pts)."
        }

        val remedy = if (defaultMatchesOption == null) {
            RemedyAction.OpenSettings(
                intentAction = Settings.ACTION_MANAGE_DEFAULT_APPS_SETTINGS,
                label = "Elegir navegador predeterminado",
                fallbackActions = listOf(Settings.ACTION_APPLICATION_SETTINGS)
            )
        } else {
            RemedyAction.None
        }

        return SecurityCheck(
            id = checkId,
            title = "Navegador Web Privado",
            shortDescription = shortDesc,
            status = status,
            technicalDetails = techDetails,
            category = CheckCategory.PRIVATE_BROWSER,
            rank = UserRank.APRENDIZ,
            pointsWeight = maxPts,
            earnedPoints = earned,
            remedyAction = remedy,
            education = education,
            recommendedApps = evaluated
        )
    }

    private fun resolveDefaultBrowserPackage(context: Context): String? {
        val intent = Intent(Intent.ACTION_VIEW, Uri.parse("https://example.com"))
        val pm = context.packageManager
        val resolveInfo = try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                pm.resolveActivity(intent, PackageManager.ResolveInfoFlags.of(PackageManager.MATCH_DEFAULT_ONLY.toLong()))
            } else {
                @Suppress("DEPRECATION")
                pm.resolveActivity(intent, PackageManager.MATCH_DEFAULT_ONLY)
            }
        } catch (_: Exception) {
            null
        }
        val pkg = resolveInfo?.activityInfo?.packageName
        return if (pkg == null || pkg == "android") null else pkg
    }
}
