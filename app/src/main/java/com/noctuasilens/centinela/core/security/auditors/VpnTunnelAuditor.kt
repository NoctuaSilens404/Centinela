package com.noctuasilens.centinela.core.security.auditors

import android.content.Context
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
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
 * Diagnóstico (Nivel Vigilante): Cifrado en Tránsito (Túnel VPN)
 * Componente SDK: ConnectivityManager / NetworkCapabilities.TRANSPORT_VPN + PackageManager
 */
class VpnTunnelAuditor : SecurityAuditor {
    override val checkId: String = "vpn_tunnel"

    private val baseOptions = listOf(
        RecommendedAppOption(
            name = "Mullvad VPN",
            packageNames = listOf("net.mullvad.mullvadvpn"),
            points = 6,
            tierLabel = "Recomendada Noctua · +6 pts",
            reason = "Sin correo ni registro de datos personales (cuenta numérica anónima), código abierto y auditorías externas constantes.",
            storeUrl = "https://play.google.com/store/apps/details?id=net.mullvad.mullvadvpn",
            storeLabel = "Play Store"
        ),
        RecommendedAppOption(
            name = "Proton VPN",
            packageNames = listOf("ch.protonvpn.android"),
            points = 5,
            tierLabel = "Muy recomendada · +5 pts",
            reason = "Política estricta no-logs auditada, código abierto y plan gratuito real sin venta de datos ni anuncios.",
            storeUrl = "https://play.google.com/store/apps/details?id=ch.protonvpn.android",
            storeLabel = "Play Store"
        ),
        RecommendedAppOption(
            name = "IVPN",
            packageNames = listOf("net.ivpn.client"),
            points = 5,
            tierLabel = "Buena opción · +5 pts",
            reason = "Transparencia radical, sin rastreadores en la app, auditorías anuales públicas y soporte WireGuard.",
            storeUrl = "https://play.google.com/store/apps/details?id=net.ivpn.client",
            storeLabel = "Play Store"
        )
    )

    private val education = CheckEducation(
        whyItMatters = "En redes Wi-Fi públicas (cafeterías, aeropuertos, hoteles) o redes compartidas, un atacante en la misma red puede interceptar metadatos, rastrear tu tráfico o ejecutar ataques de intermediario (MitM). Un túnel VPN cifra toda tu conexión antes de salir del teléfono.",
        whatWeCheck = "Centinela inspecciona localmente las capacidades de red activas (NetworkCapabilities.TRANSPORT_VPN) para comprobar si tu tráfico sale protegido por un túnel cifrado.",
        stepByStepFix = listOf(
            "Instala un proveedor VPN auditado y con política verificada de cero registros (ej. Proton VPN, Mullvad o tu propio servidor WireGuard).",
            "Pulsa 'Ajustes de VPN' para verificar el perfil configurado.",
            "Activa las opciones 'VPN siempre activa' y 'Bloquear conexiones sin VPN' cuando te conectes a redes Wi-Fi públicas."
        ),
        securityScale = listOf(
            "Wi-Fi público sin VPN (Alto riesgo)" to "Tu tráfico y patrones de conexión quedan expuestos al administrador del router o a atacantes en la misma red local.",
            "Datos móviles o Wi-Fi doméstico WPA2/WPA3 (Riesgo moderado)" to "Más seguro que un Wi-Fi abierto, aunque tu proveedor de internet sigue viendo qué servidores visitas y tu IP real.",
            "Túnel VPN auditado / WireGuard (Máxima protección en tránsito)" to "Cifra todo el tráfico del dispositivo de extremo a extremo hasta el servidor VPN y oculta tu dirección IP real."
        )
    )

    override suspend fun audit(context: Context): SecurityCheck {
        val evaluated = InstalledAppScanner.evaluateOptions(context, baseOptions)
        val bestInstalled = evaluated.filter { it.isInstalled }.maxByOrNull { it.points }
        val maxPts = 6

        val cm = context.getSystemService(Context.CONNECTIVITY_SERVICE) as? ConnectivityManager
        val activeNetwork = cm?.activeNetwork
        val capabilities = activeNetwork?.let { cm.getNetworkCapabilities(it) }

        if (capabilities == null) {
            return SecurityCheck(
                id = checkId,
                title = "Cifrado en Tránsito (VPN)",
                shortDescription = "Sin conexión de red activa para auditar.",
                status = CheckStatus.UNKNOWN,
                technicalDetails = "No hay una red activa en este momento. Conéctate a Wi-Fi o datos móviles para verificar si existe un túnel VPN activo.",
                category = CheckCategory.NETWORK_TUNNEL,
                rank = UserRank.VIGILANTE,
                pointsWeight = maxPts,
                earnedPoints = 0,
                remedyAction = RemedyAction.OpenSettings(
                    intentAction = Settings.ACTION_VPN_SETTINGS,
                    label = "Ajustes de VPN"
                ),
                education = education,
                recommendedApps = evaluated
            )
        }

        val hasVpn = capabilities.hasTransport(NetworkCapabilities.TRANSPORT_VPN)
        val isOnWifi = capabilities.hasTransport(NetworkCapabilities.TRANSPORT_WIFI)

        return if (hasVpn) {
            val earned = bestInstalled?.points ?: 4
            val appNote = bestInstalled?.let { " con ${it.name}" } ?: ""
            SecurityCheck(
                id = checkId,
                title = "Cifrado en Tránsito (VPN)",
                shortDescription = "Túnel VPN cifrado activo$appNote (+$earned/$maxPts pts).",
                status = CheckStatus.SECURE,
                technicalDetails = "El tráfico de red sale a través de un túnel VPN activo$appNote (+$earned/$maxPts pts), protegiendo tu conexión frente a redes no confiables.",
                category = CheckCategory.NETWORK_TUNNEL,
                rank = UserRank.VIGILANTE,
                pointsWeight = maxPts,
                earnedPoints = earned,
                remedyAction = RemedyAction.None,
                education = education,
                recommendedApps = evaluated
            )
        } else {
            val partial = if (bestInstalled != null) 2 else 0
            val contextNote = when {
                bestInstalled != null ->
                    "Tienes instalada ${bestInstalled.name} (+$partial/$maxPts pts por preparación), pero el túnel VPN está apagado en este momento. Enciéndelo en Ajustes para alcanzar +${bestInstalled.points} pts."
                isOnWifi ->
                    "Estás conectado por Wi-Fi sin túnel VPN activo. En redes ajenas o públicas esto expone tu tráfico local."
                else ->
                    "No se detectó un túnel VPN activo ni una VPN auditada instalada. Configurar Mullvad (+6 pts), Proton VPN (+5 pts) o IVPN (+5 pts) blinda tu tráfico."
            }
            SecurityCheck(
                id = checkId,
                title = "Cifrado en Tránsito (VPN)",
                shortDescription = if (bestInstalled != null) {
                    "${bestInstalled.name} instalada pero apagada (+$partial/$maxPts pts)."
                } else {
                    "Sin túnel VPN activo (0/$maxPts pts)."
                },
                status = CheckStatus.WARNING,
                technicalDetails = contextNote,
                category = CheckCategory.NETWORK_TUNNEL,
                rank = UserRank.VIGILANTE,
                pointsWeight = maxPts,
                earnedPoints = partial,
                remedyAction = RemedyAction.OpenSettings(
                    intentAction = Settings.ACTION_VPN_SETTINGS,
                    label = "Ajustes de VPN",
                    fallbackActions = listOf(Settings.ACTION_AIRPLANE_MODE_SETTINGS)
                ),
                education = education,
                recommendedApps = evaluated
            )
        }
    }
}
