package com.jgeek00.crowdsecmonitor.data.api

import com.jgeek00.crowdsecmonitor.MainDispatcherRule
import com.jgeek00.crowdsecmonitor.data.models.*
import com.jgeek00.crowdsecmonitor.fixtures.TestFixtures
import kotlinx.coroutines.test.runTest
import okhttp3.mockwebserver.MockResponse
import okhttp3.mockwebserver.MockWebServer
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Assert.fail
import org.junit.Before
import org.junit.Rule
import org.junit.Test
class AlertsApiClientIntegrationTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private lateinit var mockWebServer: MockWebServer
    private lateinit var apiClient: CrowdSecApiClient

    @Before
    fun setUp() {
        mockWebServer = MockWebServer()
        mockWebServer.start()
        val server = TestFixtures.csserverModel(
            http = "http",
            domain = mockWebServer.hostName,
            port = mockWebServer.port,
            path = "",
            authMethod = "none"
        )
        apiClient = CrowdSecApiClient(server)
    }

    @After
    fun tearDown() {
        mockWebServer.shutdown()
    }

    @Test
    fun `fetchAlerts with filters returns alerts`() = runTest {
        mockWebServer.enqueue(MockResponse().setResponseCode(200).setBody(TestFixtures.alertsListJson))
        val result = apiClient.alerts.fetchAlerts(
            AlertsRequest(
                filters = AlertsRequestFilters(
                    countries = listOf("US"),
                    scenarios = listOf("crowdsec/ssh-bf"),
                    ipOwners = emptyList(),
                    targets = emptyList()
                ),
                pagination = AlertsRequestPagination(offset = 0, limit = 50)
            )
        )
        assertTrue(result.successful)
        assertEquals(1, result.body.items.size)
    }

    @Test
    fun `fetchAlerts with empty filters`() = runTest {
        mockWebServer.enqueue(MockResponse().setResponseCode(200).setBody(TestFixtures.alertsListJson))
        val result = apiClient.alerts.fetchAlerts(
            AlertsRequest(
                filters = AlertsRequestFilters(
                    countries = emptyList(),
                    scenarios = emptyList(),
                    ipOwners = emptyList(),
                    targets = emptyList()
                ),
                pagination = AlertsRequestPagination(offset = 0, limit = 50)
            )
        )
        assertTrue(result.successful)
    }

    @Test
    fun `fetchAlerts throws on 500`() = runTest {
        mockWebServer.enqueue(MockResponse().setResponseCode(500))
        try {
            apiClient.alerts.fetchAlerts(
                AlertsRequest(
                    filters = AlertsRequestFilters(emptyList(), emptyList(), emptyList(), emptyList()),
                    pagination = AlertsRequestPagination(offset = 0, limit = 50)
                )
            )
            fail("Expected exception")
        } catch (_: HttpClientException) {
        }
    }

    @Test
    fun `fetchAlertDetails returns alert`() = runTest {
        mockWebServer.enqueue(MockResponse().setResponseCode(200).setBody(TestFixtures.alertDetailsJson))
        val result = apiClient.alerts.fetchAlertDetails(1)
        assertTrue(result.successful)
        assertEquals(1, result.body.id)
    }

    @Test
    fun `fetchAlertDetails throws on 500`() = runTest {
        mockWebServer.enqueue(MockResponse().setResponseCode(500))
        try {
            apiClient.alerts.fetchAlertDetails(1)
            fail("Expected exception")
        } catch (_: HttpClientException) {
        }
    }

    @Test
    fun `deleteAlert returns success`() = runTest {
        mockWebServer.enqueue(MockResponse().setResponseCode(200).setBody(TestFixtures.emptyResponseJson))
        val result = apiClient.alerts.deleteAlert(1)
        assertTrue(result.successful)
    }

    @Test
    fun `deleteAlert throws on 500`() = runTest {
        mockWebServer.enqueue(MockResponse().setResponseCode(500))
        try {
            apiClient.alerts.deleteAlert(1)
            fail("Expected exception")
        } catch (_: HttpClientException) {
        }
    }

    // ── AppSec / WAF (android-appsec-waf-port, S1/S2) ─────────────

    private fun appSecAlertsListJson(): String = """{
        "filtering": { "countries": [], "scenarios": [], "ipOwners": [], "targets": [] },
        "items": [
            {
                "id": 1, "uuid": "uuid-0001",
                "scenario": "crowdsecurity/appsec-generic",
                "scenario_version": "1.0",
                "scenario_hash": "abc123",
                "message": "blocked",
                "capacity": 10, "leakspeed": "1s",
                "simulated": false, "remediation": true,
                "events_count": 5,
                "machine_id": "machine-001",
                "source": {
                    "scope": "ip", "value": "1.2.3.4"
                },
                "meta": [], "events": [],
                "crowdsec_created_at": "2026-07-24T10:00:00Z",
                "start_at": "2026-07-24T09:00:00Z",
                "stop_at": "2026-07-24T10:00:00Z",
                "is_appsec": true,
                "kind": "waf",
                "appsec_rule": "rule-101",
                "appsec_uri": "/login",
                "appsec_host": "example.com",
                "appsec_method": "POST"
            }
        ],
        "pagination": { "page": 1, "amount": 1, "total": 30 }
    }"""

    private fun appSecAlertDetailsJson(): String = """{
        "id": 7, "uuid": "uuid-0007",
        "scenario": "crowdsecurity/appsec-generic",
        "scenario_version": "1.0",
        "scenario_hash": "abc123",
        "message": "blocked",
        "capacity": 10, "leakspeed": "1s",
        "simulated": false, "remediation": true,
        "events_count": 5,
        "machine_id": "machine-001",
        "source": {
            "scope": "ip", "value": "1.2.3.4"
        },
        "meta": [], "events": [],
        "crowdsec_created_at": "2026-07-24T10:00:00Z",
        "start_at": "2026-07-24T09:00:00Z",
        "stop_at": "2026-07-24T10:00:00Z",
        "decisions": [],
        "is_appsec": false,
        "kind": "bot-detection",
        "appsec_rule": "rule-202",
        "appsec_uri": "/api/data",
        "appsec_host": "api.example.com",
        "appsec_method": "GET"
    }"""

    private fun defaultRequest(filters: AlertsRequestFilters): AlertsRequest =
        AlertsRequest(filters = filters, pagination = AlertsRequestPagination(offset = 0, limit = 50))

    private fun emptyFilters(): AlertsRequestFilters = AlertsRequestFilters(
        countries = emptyList(),
        scenarios = emptyList(),
        ipOwners = emptyList(),
        targets = emptyList()
    )

    @Test
    fun fetchAlertsDecodesAppSecFields() = runTest {
        mockWebServer.enqueue(MockResponse().setResponseCode(200).setBody(appSecAlertsListJson()))
        val result = apiClient.alerts.fetchAlerts(defaultRequest(emptyFilters()))
        assertTrue(result.successful)
        val alert = result.body.items.single()
        assertEquals(true, alert.isAppsec)
        assertEquals("waf", alert.kind)
        assertEquals("rule-101", alert.appsecRule)
        assertEquals("/login", alert.appsecUri)
        assertEquals("example.com", alert.appsecHost)
        assertEquals("POST", alert.appsecMethod)

        mockWebServer.enqueue(MockResponse().setResponseCode(200).setBody(appSecAlertDetailsJson()))
        val details = apiClient.alerts.fetchAlertDetails(7)
        assertTrue(details.successful)
        assertEquals(false, details.body.isAppsec)
        assertEquals("bot-detection", details.body.kind)
        assertEquals("rule-202", details.body.appsecRule)
        assertEquals("/api/data", details.body.appsecUri)
        assertEquals("api.example.com", details.body.appsecHost)
        assertEquals("GET", details.body.appsecMethod)

        mockWebServer.enqueue(
            MockResponse().setResponseCode(200).setBody(
                """{
                "alertsLast24Hours": 10,
                "activeDecisions": 4,
                "activityHistory": [
                    { "date": "2026-02-10", "amountAlerts": 10, "amountDecisions": 4, "amountAlertsAppsec": 3, "amountAlertsLogs": 7 }
                ],
                "topCountries": [], "topScenarios": [], "topIpOwners": [], "topTargets": []
            }"""
            )
        )
        val statistics = apiClient.statistics.fetchStatistics()
        assertTrue(statistics.successful)
        val history = statistics.body.activityHistory.single()
        assertEquals(10, history.amountAlerts)
        assertEquals(3, history.amountAlertsAppsec)
        assertEquals(7, history.amountAlertsLogs)
    }

    @Test
    fun fetchAlertsDecodesWithoutAppSecFields() = runTest {
        mockWebServer.enqueue(MockResponse().setResponseCode(200).setBody(TestFixtures.alertsListJson))
        val result = apiClient.alerts.fetchAlerts(defaultRequest(emptyFilters()))
        assertTrue(result.successful)
        val alert = result.body.items.single()
        assertEquals(1, alert.id)
        assertEquals("crowdsec/ssh-bf", alert.scenario)
        assertNull(alert.isAppsec)
        assertNull(alert.kind)
        assertNull(alert.appsecRule)
        assertNull(alert.appsecUri)
        assertNull(alert.appsecHost)
        assertNull(alert.appsecMethod)

        mockWebServer.enqueue(MockResponse().setResponseCode(200).setBody(TestFixtures.alertDetailsJson))
        val details = apiClient.alerts.fetchAlertDetails(1)
        assertTrue(details.successful)
        assertNull(details.body.isAppsec)
        assertNull(details.body.kind)
        assertNull(details.body.appsecRule)
        assertNull(details.body.appsecUri)
        assertNull(details.body.appsecHost)
        assertNull(details.body.appsecMethod)
    }

    @Test
    fun fetchAlertsPrefersAlertTypeOverIsAppsec() = runTest {
        mockWebServer.enqueue(MockResponse().setResponseCode(200).setBody(TestFixtures.alertsListJson))
        val result = apiClient.alerts.fetchAlerts(
            defaultRequest(emptyFilters().copy(alertType = AlertTypeFilter.APPSEC, isAppsec = false))
        )
        assertTrue(result.successful)

        val url = mockWebServer.takeRequest().requestUrl!!
        assertEquals("appsec", url.queryParameter("alert_type"))
        assertNull(url.queryParameter("is_appsec"))
    }

    @Test
    fun fetchAlertsSendsIsAppsecWhenAlertTypeMissing() = runTest {
        mockWebServer.enqueue(MockResponse().setResponseCode(200).setBody(TestFixtures.alertsListJson))
        val trueResult = apiClient.alerts.fetchAlerts(
            defaultRequest(emptyFilters().copy(isAppsec = true))
        )
        assertTrue(trueResult.successful)
        val trueUrl = mockWebServer.takeRequest().requestUrl!!
        assertEquals("true", trueUrl.queryParameter("is_appsec"))
        assertNull(trueUrl.queryParameter("alert_type"))

        mockWebServer.enqueue(MockResponse().setResponseCode(200).setBody(TestFixtures.alertsListJson))
        val falseResult = apiClient.alerts.fetchAlerts(
            defaultRequest(emptyFilters().copy(isAppsec = false))
        )
        assertTrue(falseResult.successful)
        val falseUrl = mockWebServer.takeRequest().requestUrl!!
        assertEquals("false", falseUrl.queryParameter("is_appsec"))
        assertNull(falseUrl.queryParameter("alert_type"))
    }

    @Test
    fun fetchAlertsOmitsEmptyAppSecParams() = runTest {
        mockWebServer.enqueue(MockResponse().setResponseCode(200).setBody(TestFixtures.alertsListJson))
        val result = apiClient.alerts.fetchAlerts(
            defaultRequest(emptyFilters().copy(appsecRule = "", appsecHost = ""))
        )
        assertTrue(result.successful)
        val url = mockWebServer.takeRequest().requestUrl!!
        assertNull(url.queryParameter("appsec_rule"))
        assertNull(url.queryParameter("appsec_host"))
        assertNull(url.queryParameter("alert_type"))
        assertNull(url.queryParameter("is_appsec"))

        mockWebServer.enqueue(MockResponse().setResponseCode(200).setBody(TestFixtures.alertsListJson))
        val populated = apiClient.alerts.fetchAlerts(
            defaultRequest(emptyFilters().copy(appsecRule = "rule-101", appsecHost = "example.com"))
        )
        assertTrue(populated.successful)
        val populatedUrl = mockWebServer.takeRequest().requestUrl!!
        assertEquals("rule-101", populatedUrl.queryParameter("appsec_rule"))
        assertEquals("example.com", populatedUrl.queryParameter("appsec_host"))
    }

    @Test
    fun fetchAlertsSendsIpOwnerSnakeCaseParam() = runTest {
        mockWebServer.enqueue(MockResponse().setResponseCode(200).setBody(TestFixtures.alertsListJson))
        val result = apiClient.alerts.fetchAlerts(
            defaultRequest(emptyFilters().copy(ipOwners = listOf("AS12345")))
        )
        assertTrue(result.successful)

        val url = mockWebServer.takeRequest().requestUrl!!
        assertEquals("AS12345", url.queryParameter("ip_owner"))
        assertNull(url.queryParameter("ipOwner"))
        assertFalse(url.queryParameterNames.contains("ipOwner"))
    }
}
