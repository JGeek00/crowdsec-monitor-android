package com.jgeek00.crowdsecmonitor.utils

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ScenarioParserTest {

    @Test
    fun `parseScenario returns author and name when separator present`() {
        val result = parseScenario("crowdsec/ssh-bf")
        assertEquals("crowdsec", result.author)
        assertEquals("ssh-bf", result.name)
    }

    @Test
    fun `parseScenario returns full string as author when no separator`() {
        val result = parseScenario("no-separator")
        assertEquals("no-separator", result.author)
        assertEquals("", result.name)
    }

    @Test
    fun `parseScenario returns empty strings for empty input`() {
        val result = parseScenario("")
        assertEquals("", result.author)
        assertEquals("", result.name)
    }

    @Test
    fun `parseScenario splits at first separator only with limit 2`() {
        val result = parseScenario("author/name/extra")
        assertEquals("author", result.author)
        assertEquals("name/extra", result.name)
    }

    @Test
    fun `parseScenario handles single character input`() {
        val result = parseScenario("a")
        assertEquals("a", result.author)
        assertEquals("", result.name)
    }

    @Test
    fun `parseScenario handles trailing separator`() {
        val result = parseScenario("author/")
        assertEquals("author", result.author)
        assertEquals("", result.name)
    }

    // ── AppSec / WAF (android-appsec-waf-port, S7) ────────────────

    @Test
    fun isAppSecScenarioDetectsAppsecAndVpatchMarkers() {
        assertTrue(isAppSecScenario("crowdsecurity/appsec-generic"))
        assertTrue(isAppSecScenario("crowdsecurity/vpatch-env-access"))
        assertTrue(isAppSecScenario("crowdsecurity/vpatch-rule"))
        assertTrue(isAppSecScenario("CrowdSecurity/APPSEC-Generic"))
        assertTrue(isAppSecScenario("CrowdSecurity/VPATCH-Env-Access"))
        assertTrue(isAppSecScenario("appsec-foo"))
        assertTrue(isAppSecScenario("vpatch-bar"))
    }

    @Test
    fun isAppSecScenarioRejectsNonAppSecScenarios() {
        assertFalse(isAppSecScenario("crowdsecurity/ssh-bf"))
        assertFalse(isAppSecScenario("crowdsecurity/http-bf"))
        assertFalse(isAppSecScenario("crowdsecurity/bad-user-agent"))
        assertFalse(isAppSecScenario(""))
    }

    @Test
    fun displayAlertKindMapsKnownKinds() {
        assertEquals(AlertKindDisplay.Waf, displayAlertKind("waf"))
        assertEquals(AlertKindDisplay.Waf, displayAlertKind("WAF"))
        assertEquals(AlertKindDisplay.Capi, displayAlertKind("capi"))
        assertEquals(AlertKindDisplay.Capi, displayAlertKind("CAPI"))
        assertEquals(AlertKindDisplay.Papi, displayAlertKind("papi"))
        assertEquals(AlertKindDisplay.Papi, displayAlertKind("PAPI"))
        assertEquals(AlertKindDisplay.CrowdSec, displayAlertKind("crowdsec"))
        assertEquals(AlertKindDisplay.CrowdSec, displayAlertKind("CROWDSEC"))
        assertEquals(AlertKindDisplay.BotDetection, displayAlertKind("bot-detection"))
        assertEquals(AlertKindDisplay.BotDetection, displayAlertKind("BOT-DETECTION"))
    }

    @Test
    fun displayAlertKindUnknownPassthrough() {
        assertEquals(AlertKindDisplay.Raw("unknown-kind"), displayAlertKind("unknown-kind"))
        assertEquals(AlertKindDisplay.Raw("Custom-Kind"), displayAlertKind("Custom-Kind"))
        assertEquals(AlertKindDisplay.Raw(""), displayAlertKind(""))
    }
}
