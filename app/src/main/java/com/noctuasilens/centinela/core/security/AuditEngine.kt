package com.noctuasilens.centinela.core.security

import android.content.Context
import com.noctuasilens.centinela.core.security.auditors.AdbAuditor
import com.noctuasilens.centinela.core.security.auditors.AuthenticatorAppAuditor
import com.noctuasilens.centinela.core.security.auditors.LockscreenPrivacyAuditor
import com.noctuasilens.centinela.core.security.auditors.PasswordManagerAuditor
import com.noctuasilens.centinela.core.security.auditors.PrivateDnsAuditor
import com.noctuasilens.centinela.core.security.auditors.ScreenLockAuditor
import com.noctuasilens.centinela.core.security.auditors.SecurityPatchAuditor
import com.noctuasilens.centinela.core.security.auditors.SensitivePermissionsAuditor
import com.noctuasilens.centinela.core.security.auditors.StorageEncryptionAuditor
import com.noctuasilens.centinela.core.security.auditors.SystemIntegrityAuditor
import com.noctuasilens.centinela.core.security.auditors.UnknownSourcesAuditor
import com.noctuasilens.centinela.core.security.auditors.VpnTunnelAuditor
import com.noctuasilens.centinela.core.security.auditors.WirelessSurfaceAuditor
import com.noctuasilens.centinela.domain.model.AuditReport
import com.noctuasilens.centinela.domain.model.CheckStatus
import com.noctuasilens.centinela.domain.model.SecurityCheck
import com.noctuasilens.centinela.domain.model.UserRank
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.withContext

/**
 * Motor central de auditoría on-device.
 * Orquesta la ejecución concurrente de los chequeos definidos para los niveles activos.
 */
class AuditEngine(
    private val auditors: List<SecurityAuditor> = listOf(
        // Nivel 1: Polluelo
        ScreenLockAuditor(),
        StorageEncryptionAuditor(),
        AdbAuditor(),
        SecurityPatchAuditor(),
        // Nivel 2: Aprendiz
        PrivateDnsAuditor(),
        SensitivePermissionsAuditor(),
        PasswordManagerAuditor(),
        // Nivel 3: Vigilante
        VpnTunnelAuditor(),
        AuthenticatorAppAuditor(),
        UnknownSourcesAuditor(),
        // Nivel 4: Centinela
        SystemIntegrityAuditor(),
        LockscreenPrivacyAuditor(),
        WirelessSurfaceAuditor()
    )
) {
    /**
     * Ejecuta la auditoría completa de forma asíncrona en Dispatchers.IO y calcula el rango actual.
     */
    suspend fun audit(context: Context): AuditReport =
        withContext(Dispatchers.IO) {
            val checks = auditors
                .map { auditor -> async { auditor.audit(context) } }
                .awaitAll()

            val currentRank = resolveRank(checks)

            AuditReport(
                rank = currentRank,
                checks = checks
            )
        }

    companion object {
        /**
         * Determina el rango alcanzado según los niveles superados al 100%.
         */
        fun resolveRank(checks: List<SecurityCheck>): UserRank {
            val pollueloChecks = checks.filter { it.rank == UserRank.POLLUELO }
            val aprendizChecks = checks.filter { it.rank == UserRank.APRENDIZ }
            val vigilanteChecks = checks.filter { it.rank == UserRank.VIGILANTE }

            val pollueloCompleted = pollueloChecks.isNotEmpty() &&
                pollueloChecks.all { it.status == CheckStatus.SECURE }
            val aprendizCompleted = aprendizChecks.isNotEmpty() &&
                aprendizChecks.all { it.status == CheckStatus.SECURE }
            val vigilanteCompleted = vigilanteChecks.isNotEmpty() &&
                vigilanteChecks.all { it.status == CheckStatus.SECURE }

            return when {
                pollueloCompleted && aprendizCompleted && vigilanteCompleted -> UserRank.CENTINELA
                pollueloCompleted && aprendizCompleted -> UserRank.VIGILANTE
                pollueloCompleted -> UserRank.APRENDIZ
                else -> UserRank.POLLUELO
            }
        }
    }
}
