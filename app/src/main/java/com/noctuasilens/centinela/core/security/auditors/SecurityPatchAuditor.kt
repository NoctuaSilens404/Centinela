package com.noctuasilens.centinela.core.security.auditors

import android.content.Context
import android.os.Build
import android.provider.Settings
import com.noctuasilens.centinela.core.security.SecurityAuditor
import com.noctuasilens.centinela.domain.model.CheckCategory
import com.noctuasilens.centinela.domain.model.CheckEducation
import com.noctuasilens.centinela.domain.model.CheckStatus
import com.noctuasilens.centinela.domain.model.RemedyAction
import com.noctuasilens.centinela.domain.model.SecurityCheck
import com.noctuasilens.centinela.domain.model.UserRank
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.time.temporal.ChronoUnit

/**
 * Diagnóstico: Parches de Seguridad
 * Componente SDK: Build.VERSION.SECURITY_PATCH
 * Criterio: Comprueba que la fecha del parche no supere los 90 días de antigüedad.
 */
class SecurityPatchAuditor : SecurityAuditor {
    override val checkId: String = "security_patch"

    private val education = CheckEducation(
        whyItMatters = "Cada mes se corrigen vulnerabilidades críticas en Android (Bluetooth, Wi-Fi, procesador multimedia y kernel). Mantener el parche reciente reduce drásticamente el riesgo de ataques remotos.",
        whatWeCheck = "Centinela compara Build.VERSION.SECURITY_PATCH contra la fecha actual del sistema usando un umbral máximo recomendado de 90 días.",
        stepByStepFix = listOf(
            "Abre Ajustes del dispositivo y ve a Actualización de software / Sistema.",
            "Pulsa en Buscar actualizaciones e instala las pendientes.",
            "Revisa también Actualización del sistema de Google Play dentro de Seguridad y privacidad.",
            "Si tu fabricante dejó de dar soporte al modelo, extrema la higiene en permisos y origen de apps."
        )
    )

    override suspend fun audit(context: Context): SecurityCheck {
        val patchString = Build.VERSION.SECURITY_PATCH

        if (patchString.isNullOrBlank()) {
            return SecurityCheck(
                id = checkId,
                title = "Parches de Seguridad",
                shortDescription = "No se pudo leer la fecha del parche.",
                status = CheckStatus.UNKNOWN,
                technicalDetails = "El fabricante del dispositivo no reportó una fecha de parche estándar en Build.VERSION.SECURITY_PATCH.",
                category = CheckCategory.SYSTEM_INTEGRITY,
                rank = UserRank.POLLUELO,
                pointsWeight = 6,
                remedyAction = RemedyAction.OpenSettings(
                    intentAction = Settings.ACTION_DEVICE_INFO_SETTINGS,
                    label = "Ajustes del Dispositivo"
                ),
                education = education
            )
        }

        return try {
            val patchDate = LocalDate.parse(patchString, DateTimeFormatter.ISO_LOCAL_DATE)
            val today = LocalDate.now()
            val daysDiff = ChronoUnit.DAYS.between(patchDate, today)

            when {
                daysDiff < 0 -> SecurityCheck(
                    id = checkId,
                    title = "Parches de Seguridad",
                    shortDescription = "Parche reportado: $patchString (revisa la fecha del sistema).",
                    status = CheckStatus.WARNING,
                    technicalDetails = "La fecha actual del reloj del dispositivo es anterior al parche ($patchString), lo que puede afectar certificados y verificaciones.",
                    category = CheckCategory.SYSTEM_INTEGRITY,
                    rank = UserRank.POLLUELO,
                pointsWeight = 6,
                    remedyAction = RemedyAction.OpenSettings(
                        intentAction = Settings.ACTION_DATE_SETTINGS,
                        label = "Revisar Fecha y Hora"
                    ),
                    education = education
                )

                daysDiff <= 90 -> SecurityCheck(
                    id = checkId,
                    title = "Parches de Seguridad",
                    shortDescription = "Nivel de parche reciente ($patchString).",
                    status = CheckStatus.SECURE,
                    technicalDetails = "Tu dispositivo cuenta con actualizaciones de seguridad recientes (hace $daysDiff días), protegiéndote contra vulnerabilidades CVE conocidas.",
                    category = CheckCategory.SYSTEM_INTEGRITY,
                    rank = UserRank.POLLUELO,
                pointsWeight = 6,
                    remedyAction = RemedyAction.None,
                    education = education
                )

                else -> SecurityCheck(
                    id = checkId,
                    title = "Parches de Seguridad",
                    shortDescription = "Parche desactualizado ($daysDiff días de antigüedad).",
                    status = CheckStatus.WARNING,
                    technicalDetails = "La última actualización de seguridad data del $patchString. Dispositivos sin parches recientes pueden ser vulnerables a exploits documentados.",
                    category = CheckCategory.SYSTEM_INTEGRITY,
                    rank = UserRank.POLLUELO,
                pointsWeight = 6,
                    remedyAction = RemedyAction.OpenSettings(
                        intentAction = Settings.ACTION_DEVICE_INFO_SETTINGS,
                        label = "Buscar Actualizaciones"
                    ),
                    education = education
                )
            }
        } catch (_: Exception) {
            SecurityCheck(
                id = checkId,
                title = "Parches de Seguridad",
                shortDescription = "Parche reportado: $patchString",
                status = CheckStatus.UNKNOWN,
                technicalDetails = "Formato de fecha no reconocido para el parche de seguridad.",
                category = CheckCategory.SYSTEM_INTEGRITY,
                rank = UserRank.POLLUELO,
                pointsWeight = 6,
                remedyAction = RemedyAction.None,
                education = education
            )
        }
    }
}
