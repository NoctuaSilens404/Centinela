package com.noctuasilens.centinela.core.security.auditors

import android.content.Context
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import android.provider.Settings
import com.noctuasilens.centinela.core.security.SecurityAuditor
import com.noctuasilens.centinela.domain.model.CheckCategory
import com.noctuasilens.centinela.domain.model.CheckEducation
import com.noctuasilens.centinela.domain.model.CheckStatus
import com.noctuasilens.centinela.domain.model.RemedyAction
import com.noctuasilens.centinela.domain.model.SecurityCheck
import com.noctuasilens.centinela.domain.model.UserRank

/**
 * Diagnóstico (Nivel Vigilante): Cifrado en Tránsito (Túnel VPN)
 * Componente SDK: ConnectivityManager / NetworkCapabilities.TRANSPORT_VPN
 */
class VpnTunnelAuditor : SecurityAuditor {
    override val checkId: String = "vpn_tunnel"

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
                remedyAction = RemedyAction.OpenSettings(
                    intentAction = Settings.ACTION_VPN_SETTINGS,
                    label = "Ajustes de VPN"
                ),
                education = education
            )
        }

        val hasVpn = capabilities.hasTransport(NetworkCapabilities.TRANSPORT_VPN)
        val isOnWifi = capabilities.hasTransport(NetworkCapabilities.TRANSPORT_WIFI)

        return if (hasVpn) {
            SecurityCheck(
                id = checkId,
                title = "Cifrado en Tránsito (VPN)",
                shortDescription = "Túnel VPN cifrado activo.",
                status = CheckStatus.SECURE,
                technicalDetails = "El tráfico de red del dispositivo está saliendo a través de una interfaz VPN activa, protegiendo tu conexión frente a redes no confiables.",
                category = CheckCategory.NETWORK_TUNNEL,
                rank = UserRank.VIGILANTE,
                remedyAction = RemedyAction.None,
                education = education
            )
        } else {
            val contextNote = if (isOnWifi) {
                "Estás conectado por Wi-Fi sin túnel VPN activo. En redes ajenas o públicas esto expone tu tráfico local."
            } else {
                "No se detectó un túnel VPN activo en tu conexión actual. Configurar una VPN confiable refuerza tu privacidad en tránsito."
            }
            SecurityCheck(
                id = checkId,
                title = "Cifrado en Tránsito (VPN)",
                shortDescription = "Sin túnel VPN activo.",
                status = CheckStatus.WARNING,
                technicalDetails = contextNote,
                category = CheckCategory.NETWORK_TUNNEL,
                rank = UserRank.VIGILANTE,
                remedyAction = RemedyAction.OpenSettings(
                    intentAction = Settings.ACTION_VPN_SETTINGS,
                    label = "Ajustes de VPN",
                    fallbackActions = listOf(Settings.ACTION_AIRPLANE_MODE_SETTINGS)
                ),
                education = education
            )
        }
    }
}
