package com.jgeek00.crowdsecmonitor.ui.screens.dashboard.components

import com.jgeek00.crowdsecmonitor.data.models.ActivityHistory
import org.junit.Assert.assertEquals
import org.junit.Test

class DashboardBarChartSegmentsTest {

    private fun entry(
        total: Int,
        appsec: Int? = null,
        logs: Int? = null
    ): ActivityHistory = ActivityHistory(
        date = "2026-02-10",
        amountAlerts = total,
        amountDecisions = 4,
        amountAlertsAppsec = appsec,
        amountAlertsLogs = logs
    )

    @Test
    fun alertBarSegmentsSplitsLogsAndWaf() {
        val segments = alertBarSegments(entry(total = 10, appsec = 3))
        assertEquals(AlertBarSegments(logs = 7, waf = 3), segments)
        assertEquals(10, segments.logs + segments.waf)

        // Explicit AppSec count takes precedence over explicit log count.
        val both = alertBarSegments(entry(total = 10, appsec = 3, logs = 9))
        assertEquals(AlertBarSegments(logs = 7, waf = 3), both)
    }

    @Test
    fun alertBarSegmentsFallbackAllLogs() {
        val segments = alertBarSegments(entry(total = 10))
        assertEquals(AlertBarSegments(logs = 10, waf = 0), segments)
        assertEquals(10, segments.logs + segments.waf)
    }

    @Test
    fun alertBarSegmentsClampsWafToTotal() {
        val segments = alertBarSegments(entry(total = 5, appsec = 99))
        assertEquals(AlertBarSegments(logs = 0, waf = 5), segments)

        val negative = alertBarSegments(entry(total = 5, appsec = -3))
        assertEquals(AlertBarSegments(logs = 5, waf = 0), negative)
    }

    @Test
    fun alertBarSegmentsUsesExplicitLogsCount() {
        val segments = alertBarSegments(entry(total = 10, logs = 4))
        assertEquals(AlertBarSegments(logs = 4, waf = 6), segments)
        assertEquals(10, segments.logs + segments.waf)

        val clamped = alertBarSegments(entry(total = 10, logs = 99))
        assertEquals(AlertBarSegments(logs = 10, waf = 0), clamped)
    }

    @Test
    fun alertBarSegmentsZeroDay() {
        assertEquals(
            AlertBarSegments(logs = 0, waf = 0),
            alertBarSegments(entry(total = 0, appsec = 0))
        )
        assertEquals(
            AlertBarSegments(logs = 0, waf = 0),
            alertBarSegments(entry(total = 0))
        )
    }
}
