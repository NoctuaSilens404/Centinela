package com.noctuasilens.centinela.ui.guide

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ThreatGuideCatalogTest {

    @Test
    fun `catalog contains all 13 required threats with complete offline content`() {
        val threats = ThreatGuideCatalog.threats
        assertEquals(13, threats.size)

        val expectedIds = setOf(
            "phishing",
            "sim_swapping",
            "malware",
            "ransomware",
            "apnd",
            "adware",
            "monitorizacion",
            "ofuscacion",
            "fraude_bancario",
            "mineria",
            "apps_ocultas",
            "apps_inseguras",
            "copias_no_oficiales"
        )
        assertEquals(expectedIds, threats.map { it.id }.toSet())

        threats.forEach { threat ->
            assertTrue("Missing whatIs for ${threat.id}", threat.whatIs.isNotBlank())
            assertTrue("Missing simpleExample for ${threat.id}", threat.simpleExample.isNotBlank())
            assertTrue("Missing whyItMatters for ${threat.id}", threat.whyItMatters.isNotBlank())
            assertEquals("Expected 3 risks for ${threat.id}", 3, threat.risks.size)
            assertEquals("Expected 3 protection steps for ${threat.id}", 3, threat.howToProtect.size)
            assertTrue("Missing narrationScript for ${threat.id}", threat.narrationScript.isNotBlank())
        }
    }
}
