package com.jgeek00.crowdsecmonitor.ui.screens.alerts.components.event

import com.jgeek00.crowdsecmonitor.data.models.AlertDetailsEventMeta
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class AppSecEventFieldsTest {

    private fun meta(key: String, vararg values: String): AlertDetailsEventMeta =
        AlertDetailsEventMeta(key = key, value = values.toList())

    @Test
    fun appSecEventFieldsPreferMetaValues() {
        val fields = appSecEventFields(
            meta = listOf(
                meta("target_fqdn", "", "example.com"),
                meta("uri", "/preferred"),
                meta("target_uri", "/fallback-uri"),
                meta("method", "POST"),
                meta("rule_name", "rule-101"),
                meta("matched_zones", "ARGS"),
                meta("message", "Blocked by WAF"),
                meta("msg", "fallback message")
            ),
            fallbackMethod = "PUT",
            fallbackHost = "fallback.example.com"
        )

        assertEquals("example.com", fields.host)
        assertEquals("/preferred", fields.uri)
        assertEquals("POST", fields.method)
        assertEquals("rule-101", fields.ruleName)
        assertEquals("ARGS", fields.matchedZones)
        assertEquals("Blocked by WAF", fields.message)
    }

    @Test
    fun appSecEventFieldsUseUriAndMsgFallbackKeys() {
        val fields = appSecEventFields(
            meta = listOf(
                meta("target_uri", "/only-target-uri"),
                meta("rule_name", "rule-202"),
                meta("msg", "only msg")
            ),
            fallbackMethod = "PUT",
            fallbackHost = "fallback.example.com"
        )

        assertEquals("fallback.example.com", fields.host)
        assertEquals("/only-target-uri", fields.uri)
        assertEquals("PUT", fields.method)
        assertEquals("rule-202", fields.ruleName)
        assertNull(fields.matchedZones)
        assertEquals("only msg", fields.message)
    }

    @Test
    fun appSecEventFieldsEmptyMetaAllNull() {
        val fields = appSecEventFields(
            meta = emptyList(),
            fallbackMethod = null,
            fallbackHost = null
        )

        assertNull(fields.host)
        assertNull(fields.uri)
        assertNull(fields.method)
        assertNull(fields.ruleName)
        assertNull(fields.matchedZones)
        assertNull(fields.message)

        val emptyValues = appSecEventFields(
            meta = listOf(
                meta("target_fqdn", ""),
                meta("uri", ""),
                meta("method", "")
            ),
            fallbackMethod = null,
            fallbackHost = null
        )

        assertNull(emptyValues.host)
        assertNull(emptyValues.uri)
        assertNull(emptyValues.method)
        assertNull(emptyValues.ruleName)
        assertNull(emptyValues.matchedZones)
        assertNull(emptyValues.message)
    }
}
