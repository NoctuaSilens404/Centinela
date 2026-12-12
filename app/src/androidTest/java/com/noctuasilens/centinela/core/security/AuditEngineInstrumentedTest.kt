package com.noctuasilens.centinela.core.security

import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.noctuasilens.centinela.data.preferences.AppPreferences
import com.noctuasilens.centinela.data.preferences.ThemeMode
import com.noctuasilens.centinela.domain.model.UserRank
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class AuditEngineInstrumentedTest {

    @Test
    fun auditEngineRunsAllNineteenChecksOnRealDeviceWithoutErrors() = runBlocking {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        val engine = AuditEngine()

        val report = engine.audit(context)

        assertEquals(19, report.totalChecks)
        assertEquals(5, report.checks.count { it.rank == UserRank.POLLUELO })
        assertEquals(5, report.checks.count { it.rank == UserRank.APRENDIZ })
        assertEquals(4, report.checks.count { it.rank == UserRank.VIGILANTE })
        assertEquals(3, report.checks.count { it.rank == UserRank.CENTINELA })
        assertEquals(2, report.checks.count { it.rank == UserRank.GRAN_BUHO })
        assertEquals(6, report.checks.count { it.recommendedApps.size >= 3 })
        assertTrue(report.securityScore in 0..100)

        val uniqueIds = report.checks.map { it.id }.toSet()
        assertEquals(19, uniqueIds.size)

        report.checks.forEach { check ->
            assertTrue("Title must not be blank for ${check.id}", check.title.isNotBlank())
            assertTrue("Details must not be blank for ${check.id}", check.technicalDetails.isNotBlank())
            assertNotNull("Education sheet must exist for ${check.id}", check.education)
        }
    }

    @Test
    fun appPreferencesPersistsThemeAndProgressLocally() {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        val prefs = AppPreferences(context)
        val originalTheme = prefs.settings.value.themeMode

        try {
            prefs.setThemeMode(ThemeMode.AMOLED)
            assertEquals(ThemeMode.AMOLED, AppPreferences(context).settings.value.themeMode)

            prefs.recordAuditResult(completedRankLevel = 2, securityScore = 70, timestamp = 123456789L)
            val reloaded = AppPreferences(context).progress.value
            assertTrue(reloaded.highestCompletedRankLevel >= 2)
            assertTrue(reloaded.bestSecurityScore >= 70)
        } finally {
            prefs.setThemeMode(originalTheme)
        }
    }
}
