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
        status: CheckStatus
    ) = SecurityCheck(
        id = id,
        title = id,
        shortDescription = id,
        status = status,
        technicalDetails = id,
        category = CheckCategory.SYSTEM_INTEGRITY,
        rank = rank
    )

    @Test
    fun `audit report calculates counts and score accurately`() {
        val checks = listOf(
            fakeCheck("c1", UserRank.POLLUELO, CheckStatus.SECURE),
            fakeCheck("c2", UserRank.POLLUELO, CheckStatus.SECURE),
            fakeCheck("c3", UserRank.POLLUELO, CheckStatus.WARNING),
            fakeCheck("c4", UserRank.POLLUELO, CheckStatus.DANGER)
        )
        val report = AuditReport(rank = UserRank.POLLUELO, checks = checks)

        assertEquals(4, report.totalChecks)
        assertEquals(2, report.passedChecks)
        assertEquals(1, report.warningChecks)
        assertEquals(1, report.dangerChecks)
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
    fun `resolveRank promotes user only when prior levels are completely secure`() {
        val onlyPollueloSecure = listOf(
            fakeCheck("p1", UserRank.POLLUELO, CheckStatus.SECURE),
            fakeCheck("a1", UserRank.APRENDIZ, CheckStatus.WARNING)
        )
        assertEquals(UserRank.APRENDIZ, AuditEngine.resolveRank(onlyPollueloSecure))

        val pollueloIncompleteAprendizSecure = listOf(
            fakeCheck("p1", UserRank.POLLUELO, CheckStatus.DANGER),
            fakeCheck("a1", UserRank.APRENDIZ, CheckStatus.SECURE)
        )
        assertEquals(UserRank.POLLUELO, AuditEngine.resolveRank(pollueloIncompleteAprendizSecure))

        val bothComplete = listOf(
            fakeCheck("p1", UserRank.POLLUELO, CheckStatus.SECURE),
            fakeCheck("a1", UserRank.APRENDIZ, CheckStatus.SECURE),
            fakeCheck("v1", UserRank.VIGILANTE, CheckStatus.WARNING)
        )
        assertEquals(UserRank.VIGILANTE, AuditEngine.resolveRank(bothComplete))

        val threeLevelsComplete = listOf(
            fakeCheck("p1", UserRank.POLLUELO, CheckStatus.SECURE),
            fakeCheck("a1", UserRank.APRENDIZ, CheckStatus.SECURE),
            fakeCheck("v1", UserRank.VIGILANTE, CheckStatus.SECURE),
            fakeCheck("c1", UserRank.CENTINELA, CheckStatus.WARNING)
        )
        assertEquals(UserRank.CENTINELA, AuditEngine.resolveRank(threeLevelsComplete))

        val fourLevelsComplete = listOf(
            fakeCheck("p1", UserRank.POLLUELO, CheckStatus.SECURE),
            fakeCheck("a1", UserRank.APRENDIZ, CheckStatus.SECURE),
            fakeCheck("v1", UserRank.VIGILANTE, CheckStatus.SECURE),
            fakeCheck("c1", UserRank.CENTINELA, CheckStatus.SECURE),
            fakeCheck("g1", UserRank.GRAN_BUHO, CheckStatus.WARNING)
        )
        assertEquals(UserRank.GRAN_BUHO, AuditEngine.resolveRank(fourLevelsComplete))
        // Aunque ya esté cursando Gran Búho (93%), el nivel completado al 100% es 4 (Centinela), no 5
        assertEquals(4, AuditEngine.resolveCompletedRankLevel(fourLevelsComplete))

        val allFiveComplete = listOf(
            fakeCheck("p1", UserRank.POLLUELO, CheckStatus.SECURE),
            fakeCheck("a1", UserRank.APRENDIZ, CheckStatus.SECURE),
            fakeCheck("v1", UserRank.VIGILANTE, CheckStatus.SECURE),
            fakeCheck("c1", UserRank.CENTINELA, CheckStatus.SECURE),
            fakeCheck("g1", UserRank.GRAN_BUHO, CheckStatus.SECURE)
        )
        assertEquals(5, AuditEngine.resolveCompletedRankLevel(allFiveComplete))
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
                rank = UserRank.VIGILANTE,
                checks = listOf(
                    fakeCheck("p1", UserRank.POLLUELO, CheckStatus.SECURE),
                    fakeCheck("a1", UserRank.APRENDIZ, CheckStatus.SECURE),
                    fakeCheck("v1", UserRank.VIGILANTE, CheckStatus.SECURE)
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
    fun `user rank fromLevel falls back to polluelo for unknown levels`() {
        assertEquals(UserRank.POLLUELO, UserRank.fromLevel(1))
        assertEquals(UserRank.GRAN_BUHO, UserRank.fromLevel(5))
        assertEquals(UserRank.POLLUELO, UserRank.fromLevel(99))
    }
}
