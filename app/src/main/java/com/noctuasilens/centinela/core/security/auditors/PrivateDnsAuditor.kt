package com.noctuasilens.centinela.core.security.auditors

import android.content.Context
import android.net.ConnectivityManager
import android.os.Build
import android.provider.Settings
import com.noctuasilens.centinela.core.security.SecurityAuditor
import com.noctuasilens.centinela.domain.model.CheckCategory
import com.noctuasilens.centinela.domain.model.CheckEducation
import com.noctuasilens.centinela.domain.model.CheckStatus
import com.noctuasilens.centinela.domain.model.RemedyAction
import com.noctuasilens.centinela.domain.model.SecurityCheck
import com.noctuasilens.centinela.domain.model.UserRank

/**
 * Diagnóstico (Nivel Aprendiz): DNS Privado (DNS-over-TLS)
 * Componente SDK: ConnectivityManager / LinkProperties.isPrivateDnsActive
 */
class PrivateDnsAuditor : SecurityAuditor {
    override val checkId: String = "private_dns"

    // ACTION_AIRPLANE_MODE_SETTINGS abre directamente "Conexiones / Más conexiones" en la mayoría de fabricantes
    private val dnsSettingsFallbacks = listOf(
        Settings.ACTION_WIRELESS_SETTINGS,
        Settings.ACTION_WIFI_SETTINGS
    )

    private val education = CheckEducation(
        whyItMatters = "Sin DNS cifrado, tu proveedor de internet o cualquier red Wi-Fi pública puede ver qué dominios visitas y manipular respuestas. Un DNS privado con filtrado bloquea rastreadores y sitios maliciosos antes de que carguen.",
        whatWeCheck = "Centinela inspecciona LinkProperties en la red activa para comprobar si DNS-over-TLS (DoT) está activo y si apunta a un servidor personalizado.",
        stepByStepFix = listOf(
            "Pulsa el botón para abrir 'Más conexiones' (o entra en Ajustes → Red e Internet / Conexiones).",
            "Toca en 'DNS privado' (donde aparecen Desactivado, Automático y Nombre de host del proveedor).",
            "Selecciona 'Nombre de host del proveedor de DNS privado'.",
            "Escribe un proveedor confiable con filtrado, por ejemplo: dns.quad9.net (seguridad), dns.adguard-dns.com (rastreadores) o security.cloudflare-dns.com.",
            "Pulsa Guardar."
        ),
        securityScale = listOf(
            "DNS del ISP o red Wi-Fi (Sin cifrar)" to "Las consultas viajan en texto plano y quedan expuestas a monitoreo o bloqueo en redes públicas.",
            "DNS Privado en modo Automático (Cifrado básico)" to "Cifra la consulta si el servidor lo soporta, pero no garantiza filtrado contra rastreadores ni malware.",
            "DNS Privado personalizado con filtrado (Recomendado)" to "Fuerza cifrado DNS-over-TLS constante y bloquea dominios de rastreo, phishing y malware a nivel de sistema."
        )
    )

    override suspend fun audit(context: Context): SecurityCheck {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.P) {
            return SecurityCheck(
                id = checkId,
                title = "DNS Privado",
                shortDescription = "No disponible nativamente en Android 8.",
                status = CheckStatus.UNKNOWN,
                technicalDetails = "El soporte nativo de DNS Privado (DoT) se introdujo en Android 9 (API 28). En esta versión se recomienda usar una app VPN/DNS confiable.",
                category = CheckCategory.NETWORK_PRIVACY,
                rank = UserRank.APRENDIZ,
                pointsWeight = 7,
                remedyAction = RemedyAction.None,
                education = education
            )
        }

        val cm = context.getSystemService(Context.CONNECTIVITY_SERVICE) as? ConnectivityManager
        val activeNetwork = cm?.activeNetwork
        val linkProperties = activeNetwork?.let { cm.getLinkProperties(it) }

        if (linkProperties == null) {
            return SecurityCheck(
                id = checkId,
                title = "DNS Privado",
                shortDescription = "Sin conexión de red activa para verificar.",
                status = CheckStatus.UNKNOWN,
                technicalDetails = "Conéctate a Wi-Fi o datos móviles y vuelve a auditar para inspeccionar el estado del DNS Privado.",
                category = CheckCategory.NETWORK_PRIVACY,
                rank = UserRank.APRENDIZ,
                pointsWeight = 7,
                remedyAction = RemedyAction.OpenSettings(
                    intentAction = Settings.ACTION_AIRPLANE_MODE_SETTINGS,
                    label = "Abrir Conexiones",
                    fallbackActions = dnsSettingsFallbacks
                ),
                education = education
            )
        }

        val isActive = linkProperties.isPrivateDnsActive
        val serverName = linkProperties.privateDnsServerName

        return when {
            isActive && !serverName.isNullOrBlank() -> SecurityCheck(
                id = checkId,
                title = "DNS Privado",
                shortDescription = "Cifrado activo ($serverName).",
                status = CheckStatus.SECURE,
                technicalDetails = "Las consultas DNS del dispositivo se cifran mediante DNS-over-TLS usando el proveedor configurado: $serverName.",
                category = CheckCategory.NETWORK_PRIVACY,
                rank = UserRank.APRENDIZ,
                pointsWeight = 7,
                remedyAction = RemedyAction.None,
                education = education
            )

            isActive -> SecurityCheck(
                id = checkId,
                title = "DNS Privado",
                shortDescription = "Modo automático activo (sin servidor de filtrado).",
                status = CheckStatus.WARNING,
                technicalDetails = "El DNS Privado está en modo Automático. Configurar manualmente un proveedor con filtrado mejora la protección contra rastreadores y phishing.",
                category = CheckCategory.NETWORK_PRIVACY,
                rank = UserRank.APRENDIZ,
                pointsWeight = 7,
                remedyAction = RemedyAction.OpenSettings(
                    intentAction = Settings.ACTION_AIRPLANE_MODE_SETTINGS,
                    label = "Configurar DNS Privado",
                    fallbackActions = dnsSettingsFallbacks
                ),
                education = education
            )

            else -> SecurityCheck(
                id = checkId,
                title = "DNS Privado",
                shortDescription = "DNS Privado desactivado.",
                status = CheckStatus.WARNING,
                technicalDetails = "Las resoluciones de nombres de dominio no están protegidas por DNS-over-TLS a nivel de sistema. Entra en Más conexiones → DNS privado para configurarlo.",
                category = CheckCategory.NETWORK_PRIVACY,
                rank = UserRank.APRENDIZ,
                pointsWeight = 7,
                remedyAction = RemedyAction.OpenSettings(
                    intentAction = Settings.ACTION_AIRPLANE_MODE_SETTINGS,
                    label = "Activar DNS Privado",
                    fallbackActions = dnsSettingsFallbacks
                ),
                education = education
            )
        }
    }
}
