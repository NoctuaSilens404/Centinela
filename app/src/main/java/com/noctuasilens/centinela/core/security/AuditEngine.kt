package com.noctuasilens.centinela.core.security

import android.content.Context
import com.noctuasilens.centinela.core.security.auditors.AccessibilityGuardAuditor
import com.noctuasilens.centinela.core.security.auditors.AdbAuditor
import com.noctuasilens.centinela.core.security.auditors.AuditStreakAuditor
import com.noctuasilens.centinela.core.security.auditors.AuthenticatorAppAuditor
import com.noctuasilens.centinela.core.security.auditors.AutoLockTimeoutAuditor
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
 * Orquesta la ejecución concurrente de los 16 chequeos nativos a través de los 5 niveles.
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
        WirelessSurfaceAuditor(),
        // Nivel 5: Gran Búho
        AccessibilityGuardAuditor(),
        AutoLockTimeoutAuditor(),
        AuditStreakAuditor()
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
            fun isRankCleared(rank: UserRank): Boolean {
                val subset = checks.filter { it.rank == rank }
                return subset.isNotEmpty() && subset.all { it.status == CheckStatus.SECURE }
            }

            val pollueloCleared = isRankCleared(UserRank.POLLUELO)
            val aprendizCleared = isRankCleared(UserRank.APRENDIZ)
            val vigilanteCleared = isRankCleared(UserRank.VIGILANTE)
            val centinelaCleared = isRankCleared(UserRank.CENTINELA)

            return when {
                pollueloCleared && aprendizCleared && vigilanteCleared && centinelaCleared -> UserRank.GRAN_BUHO
                pollueloCleared && aprendizCleared && vigilanteCleared -> UserRank.CENTINELA
                pollueloCleared && aprendizCleared -> UserRank.VIGILANTE
                pollueloCleared -> UserRank.APRENDIZ
                else -> UserRank.POLLUELO
            }
        }

        /**
         * Devuelve el nivel más alto (0 a 5) completado estrictamente al 100% de forma consecutiva.
         * Las recompensas de un rango solo se desbloquean cuando ese rango está completado al 100%.
         */
        fun resolveCompletedRankLevel(checks: List<SecurityCheck>): Int {
            var completed = 0
            for (rank in UserRank.entries) {
                val subset = checks.filter { it.rank == rank }
                if (subset.isNotEmpty() && subset.all { it.status == CheckStatus.SECURE }) {
                    completed = rank.levelNumber
                } else {
                    break
                }
            }
            return completed
        }
    }
}
