package com.noctuasilens.centinela.domain.model

import com.noctuasilens.centinela.core.security.AuditEngine
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class AuditReportAndRankTest {

    private fun fakeCheck(
        id: String,
        rank: UserRank,
        status: CheckStatus,
        weight: Int = 10
    ) = SecurityCheck(
        id = id,
        title = id,
        shortDescription = id,
        status = status,
        technicalDetails = id,
        category = CheckCategory.SYSTEM_INTEGRITY,
        rank = rank,
        pointsWeight = weight
    )

    @Test
    fun `audit report calculates weighted score accurately`() {
        val checks = listOf(
            fakeCheck("c1", UserRank.POLLUELO, CheckStatus.SECURE, weight = 12),
            fakeCheck("c2", UserRank.POLLUELO, CheckStatus.SECURE, weight = 8),
            fakeCheck("c3", UserRank.POLLUELO, CheckStatus.WARNING, weight = 10),
            fakeCheck("c4", UserRank.POLLUELO, CheckStatus.DANGER, weight = 10)
        )
        val report = AuditReport(rank = UserRank.POLLUELO, checks = checks)

        assertEquals(4, report.totalChecks)
        assertEquals(2, report.passedChecks)
        assertEquals(1, report.warningChecks)
        assertEquals(1, report.dangerChecks)
        assertEquals(40, report.maxPoints)
        assertEquals(20, report.earnedPoints)
        assertEquals(50, report.securityScore)
        assertFalse(report.isRankCompleted)
    }

    @Test
    fun `empty audit report returns zero score safely`() {
        val report = AuditReport(rank = UserRank.POLLUELO, checks = emptyList())
        assertEquals(0, report.securityScore)
        assertFalse(report.isRankCompleted)
    }

    @Test
    fun `weighted scoring allows high rank even if one minor polluelo check is missing`() {
        // Falta un ajuste menor de Polluelo (peso 5 de 100 = 95%), pero todo lo crítico está seguro:
        // No se queda bloqueado en Polluelo; conquista Nivel 4 (Centinela) y trabaja hacia Gran Búho.
        val missingMinorPolluelo = listOf(
            fakeCheck("adb", UserRank.POLLUELO, CheckStatus.WARNING, weight = 5),
            fakeCheck("lock", UserRank.POLLUELO, CheckStatus.SECURE, weight = 25),
            fakeCheck("dns", UserRank.APRENDIZ, CheckStatus.SECURE, weight = 25),
            fakeCheck("2fa", UserRank.VIGILANTE, CheckStatus.SECURE, weight = 25),
            fakeCheck("acc", UserRank.GRAN_BUHO, CheckStatus.SECURE, weight = 20)
        )
        assertEquals(95, AuditEngine.calculateWeightedScore(missingMinorPolluelo))
        assertEquals(4, AuditEngine.resolveCompletedRankLevel(missingMinorPolluelo))
        assertEquals(UserRank.GRAN_BUHO, AuditEngine.resolveRank(missingMinorPolluelo))

        // Al llegar al 100%, conquista Nivel 5 (Gran Búho) y desbloquea sus recompensas
        val fullScore = missingMinorPolluelo.map { it.copy(status = CheckStatus.SECURE) }
        assertEquals(5, AuditEngine.resolveCompletedRankLevel(fullScore))
    }

    @Test
    fun `global standing progresses monotonically across levels`() {
        val base = calculateGlobalStanding(null)
        val pollueloDone = calculateGlobalStanding(
            AuditReport(
                rank = UserRank.APRENDIZ,
                checks = listOf(fakeCheck("p1", UserRank.POLLUELO, CheckStatus.SECURE))
            )
        )
        val allDone = calculateGlobalStanding(
            AuditReport(
                rank = UserRank.GRAN_BUHO,
                checks = listOf(
                    fakeCheck("p1", UserRank.POLLUELO, CheckStatus.SECURE),
                    fakeCheck("a1", UserRank.APRENDIZ, CheckStatus.SECURE),
                    fakeCheck("v1", UserRank.VIGILANTE, CheckStatus.SECURE),
                    fakeCheck("c1", UserRank.CENTINELA, CheckStatus.SECURE),
                    fakeCheck("g1", UserRank.GRAN_BUHO, CheckStatus.SECURE)
                )
            )
        )

        assertTrue(pollueloDone.aheadOfPercent > base.aheadOfPercent)
        assertTrue(allDone.aheadOfPercent > pollueloDone.aheadOfPercent)
        assertEquals(100 - allDone.aheadOfPercent, allDone.topPercent)
    }

    @Test
    fun `every rank includes shareable rank card and unique reward ids`() {
        val allIds = mutableSetOf<String>()
        for (rank in UserRank.entries) {
            val rewards = rewardsForRank(rank)
            assertTrue("Rank ${rank.title} should have rewards", rewards.isNotEmpty())
            assertTrue(
                "Rank ${rank.title} should include SHARE_RANK_CARD",
                rewards.any { it.kind == RewardKind.SHARE_RANK_CARD }
            )
            rewards.forEach { reward ->
                assertTrue("Duplicate reward id: ${reward.id}", allIds.add(reward.id))
            }
        }
    }

    @Test
    fun `tiered app scoring uses partial earnedPoints accurately`() {
        val braveCheck = SecurityCheck(
            id = "private_browser",
            title = "Navegador Web Privado",
            shortDescription = "Brave (+3 pts)",
            status = CheckStatus.SECURE,
            technicalDetails = "Brave activo",
            category = CheckCategory.PRIVATE_BROWSER,
            rank = UserRank.APRENDIZ,
            pointsWeight = 5,
            earnedPoints = 3
        )
        val firefoxCheck = braveCheck.copy(earnedPoints = 5)

        assertEquals(3, braveCheck.resolvedEarnedPoints)
        assertEquals(60, AuditEngine.calculateWeightedScore(listOf(braveCheck)))
        assertEquals(100, AuditEngine.calculateWeightedScore(listOf(firefoxCheck)))
    }

    @Test
    fun `user rank fromLevel falls back to polluelo for unknown levels`() {
        assertEquals(UserRank.POLLUELO, UserRank.fromLevel(1))
        assertEquals(UserRank.GRAN_BUHO, UserRank.fromLevel(5))
        assertEquals(UserRank.POLLUELO, UserRank.fromLevel(99))
    }
}
