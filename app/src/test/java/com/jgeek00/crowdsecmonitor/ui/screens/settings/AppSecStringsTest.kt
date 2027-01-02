package com.jgeek00.crowdsecmonitor.ui.screens.settings

import com.jgeek00.crowdsecmonitor.R
import org.junit.Assert.assertEquals
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment

@RunWith(RobolectricTestRunner::class)
class AppSecStringsTest {

    private fun string(resId: Int): String =
        RuntimeEnvironment.getApplication().getString(resId)

    @Test
    fun appSecStringsEnglish() {
        RuntimeEnvironment.setQualifiers("+en")
        assertEquals("Alert type", string(R.string.alert_type))
        assertEquals("All", string(R.string.all))
        assertEquals("WAF only", string(R.string.waf_only))
        assertEquals("Non-WAF", string(R.string.non_waf))
        assertEquals("Log alerts", string(R.string.log_alerts))
        assertEquals("WAF alerts", string(R.string.waf_alerts))
        assertEquals("AppSec", string(R.string.appsec))
        assertEquals("Bot detection", string(R.string.bot_detection))
        assertEquals("Rule", string(R.string.rule))
        assertEquals("URI", string(R.string.uri))
        assertEquals("WAF", string(R.string.waf))
    }

    @Test
    fun appSecStringsSpanish() {
        RuntimeEnvironment.setQualifiers("+es")
        assertEquals("Tipo de alerta", string(R.string.alert_type))
        assertEquals("Todas", string(R.string.all))
        assertEquals("Solo WAF", string(R.string.waf_only))
        assertEquals("No WAF", string(R.string.non_waf))
        assertEquals("Alertas de logs", string(R.string.log_alerts))
        assertEquals("Alertas WAF", string(R.string.waf_alerts))
        assertEquals("AppSec", string(R.string.appsec))
        assertEquals("Detección de bots", string(R.string.bot_detection))
        assertEquals("Regla", string(R.string.rule))
        assertEquals("URI", string(R.string.uri))
        assertEquals("WAF", string(R.string.waf))
    }

    @Test
    fun appSecStringsGerman() {
        RuntimeEnvironment.setQualifiers("+de")
        assertEquals("Alarmtyp", string(R.string.alert_type))
        assertEquals("Alle", string(R.string.all))
        assertEquals("Nur WAF", string(R.string.waf_only))
        assertEquals("Nicht-WAF", string(R.string.non_waf))
        assertEquals("Log-Alarme", string(R.string.log_alerts))
        assertEquals("WAF-Alarme", string(R.string.waf_alerts))
        assertEquals("AppSec", string(R.string.appsec))
        assertEquals("Bot-Erkennung", string(R.string.bot_detection))
        assertEquals("Regel", string(R.string.rule))
        assertEquals("URI", string(R.string.uri))
        assertEquals("WAF", string(R.string.waf))
    }
}
