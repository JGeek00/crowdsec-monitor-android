# Technical specification

## Request

Realiza el port de iOS a Android de los cambios implementados en iOS desde la v1.12.0 (commits ce655bf, 2700b13, 782c500, 93b03be, 10ee983, 4140d4e en crowdsec-monitor-ios; API crowdsec-monitor-api branch feature/appsec-waf-support v1.17.0-beta.3)

Route full. multiple areas, high risk

## Findings

F1 · iOS range v1.12.0..HEAD (4140d4e): 6 commits — ce655bf AppSec alerts support (model fields, AppSec section, AppSecEventItem, WAF chip, ipOwner->ip_owner fix, hide empty leakspeed), 2700b13 displayAlertKind + detail refine, 782c500 alert-type segmented picker, 93b03be WAF badge in top scenarios via isAppSecScenario, 10ee983 dashboard chart log/WAF split with amountAlertsAppsec/Logs, 4140d4e Lists picker spacing (iOS Duo only). 21 files, +744/-55 incl. tests and xcstrings.
F2 · iOS models add nullable is_appsec, kind, appsec_rule, appsec_uri, appsec_host, appsec_method (list+detail) and amountAlertsAppsec/amountAlertsLogs (ActivityHistory). Missing keys decode as nil = old-API compatibility contract.
F3 · iOS AlertsAPIClient: alert_type takes precedence over is_appsec (mutually exclusive in API ListAlertsUseCase, both present = ValidationError); appsec_rule/appsec_host only when non-empty; ipOwner query renamed to ip_owner. appsecRule/appsecHost exist in model+client but no iOS UI sets them.
F4 · API feature/appsec-waf-support v1.17.0-beta.3: alert_type in {all,appsec,logs} (all = no filter), is_appsec bool, appsec_rule/appsec_host partial match, statistics returns amountAlertsAppsec/amountAlertsLogs. Taxonomy APPSEC_SCENARIO_MARKERS=['appsec','vpatch-'] used when kind unknown; APPSEC_KINDS=['waf','bot-detection'].
F5 · Android gaps at master 31d588f: AlertsListResponse.kt and AlertDetailsResponse.kt have no AppSec fields; StatisticsModels.kt ActivityHistory lacks the two counts; AlertsRequest.kt filters lack isAppsec/alertType/appsecRule/appsecHost; AlertsApiClient.kt:98 sends @Query("ipOwner") which the API no longer reads (BUG: IP-owner filter silently ignored). Zero WAF/AppSec anywhere (rg verified).
F6 · Android constraints: existing constructors (ModelMappings.kt:28, TestFixtures, tests) must keep compiling — append new model fields at END with = null defaults. ScenarioParser.kt holds parseScenario; new utils go there per project layout. EventItem.kt parses legacy meta keys and falls back to timestamp for AppSec events. DashboardItem SCENARIO branch is the single composable for phone/tablet/full-list. DashboardBarChart uses compose-charts 0.2.5: grouped bars only (no stacking, verified in library sources), popup shows single segment value. ListsListPane.kt already applies unconditional padding(top=12.dp) so 4140d4e has no Android defect.
F7 · iOS logic to port verbatim: alertBarSegments (appsec present -> waf=clamp(appsec,0,total), logs=total-waf; elif logs present -> logs=clamp, waf=total-logs; else logs=total,waf=0); isAppSecScenario (lowercase contains appsec or vpatch-); displayAlertKind (waf->WAF, capi->CAPI, papi->PAPI, crowdsec->CrowdSec, bot-detection localized, else raw); AppSecEventItem field extraction (target_fqdn??appsecHost, uri??target_uri, method??appsecMethod, rule_name, matched_zones, message??msg, first non-empty per key); AppSec detail section condition (isAppsec==true OR any appsec* non-null; kind alone does not trigger); segmented picker draft semantics (nil displays All, tap sets explicit + clears isAppsec, Apply fetches, Reset clears to nil).

## Acceptance criteria

- **S1** Alerts-list and alert-details JSON with is_appsec/kind/appsec_rule/appsec_uri/appsec_host/appsec_method decodes into isAppsec/kind/appsecRule/appsecUri/appsecHost/appsecMethod with exact values; statistics JSON with amountAlertsAppsec/amountAlertsLogs exposes them on ActivityHistory; same payloads without those keys (old API) decode successfully with all new fields null and pre-existing fields unchanged.

- **S2** fetchAlerts sends alert_type=<all|appsec|logs> and omits is_appsec whenever alertType is set (even if isAppsec also set); sends is_appsec=true/false and omits alert_type when alertType is null; sends neither when both null; sends appsec_rule/appsec_host only for non-null non-empty values; sends ipOwners as ip_owner, never ipOwner. Observed on MockWebServer-recorded request URL.

- **S3** Alerts filters sheet shows segmented All/WAF only/Non-WAF with All selected when filters.alertType is null; tapping any segment (incl. All) sets explicit draft alertType and clears draft isAppsec via updateFilters without changing requestParams or fetching; Apply copies draft to requestParams and fetches; reopening restores applied values; Reset clears alertType/isAppsec to null, fetches without those params, segmented shows All. · UI required

- **S4** Alerts-list item with isAppsec==true shows a WAF chip above the scenario author; isAppsec false/null shows no chip and layout is otherwise unchanged. · UI required

- **S5** Alert details show AppSec section when isAppsec==true or any of appsec_rule/appsec_uri/appsec_host/appsec_method is non-null (kind alone does not show it); Type(via displayAlertKind)/Rule/Method/URI/Host rows appear in that order only for non-empty values; empty leakspeed shows no leakspeed row and Scenario group size/rounding matches rendered rows. · UI required

- **S6** For isAppsec==true alerts each event renders the AppSec card: host=first non-empty target_fqdn ?? alert appsec_host, URI=uri ?? target_uri, uppercase method chip from method ?? alert appsec_method, rule_name with shield, matched_zones, message ?? msg; empty fields omitted; tap opens existing full-details sheet. isAppsec!=true events keep legacy rendering unchanged. · UI required

- **S7** isAppSecScenario true iff label case-insensitively contains appsec or vpatch- (false for empty/other); displayAlertKind maps waf/capi/papi/crowdsec/bot-detection case-insensitively to Waf/Capi/Papi/CrowdSec/BotDetection and Raw(original) otherwise; both pure JVM functions.

- **S8** SCENARIO DashboardItem with AppSec label (appsec-*/vpatch-*) shows WAF pill next to author pill; non-AppSec scenario shows none; same in phone, tablet and full-list layouts (single composable). · UI required

- **S9** alertBarSegments: logs+waf==amountAlerts, neither negative (total>=0). amountAlertsAppsec present -> waf=clamp(appsec,0,total), logs=remainder; only amountAlertsLogs present -> logs=clamp(logs,0,total), waf=remainder; both missing -> logs=total, waf=0.

- **S10** DashboardBarChart renders 3 grouped bars/day: Decisions (existing red), Log (existing orange, S9 logs), WAF (Material primary, S9 waf) with 3-item legend decisions/log_alerts/waf_alerts with matching colors; bar popup shows only tapped segment value (intentional platform difference, compose-charts 0.2.5 limitation); old API (counts null) shows alerts entirely as Log. · UI required

- **S11** values/values-es/values-de define alert_type, all, waf_only, non_waf, log_alerts, waf_alerts, appsec, bot_detection, rule, uri, waf with D10 values, resolvable in en/es/de; existing method/type/field_host reused.

- **S12** Lists keeps unconditional 12.dp top padding in ListsListPane with no code change; compact-layout visual check shows picker/content neither clipped nor overlapped. · UI required

## Design and implementation

D1 · S1/F2,F5 · Append nullable AppSec fields with @SerialName and = null defaults at end of AlertsListResponseAlert, AlertDetailsResponse, ActivityHistory (amountAlertsAppsec/amountAlertsLogs). Legacy JSON without keys decodes to null.
D2 · S2/F3,F5 · AlertsRequestFilters appends isAppsec: Boolean?=null, alertType: AlertTypeFilter?=null, appsecRule/appsecHost: String?=null; enum AlertTypeFilter(val wire:String){ALL("all"),APPSEC("appsec"),LOGS("logs")}. AlertsApiClient: @Query ipOwner->ip_owner; add alert_type/is_appsec/appsec_rule/appsec_host; precedence alertType>isAppsec; rule/host only non-null non-empty (no trim, iOS parity). No UI for rule/host (none in iOS).
D3 · S3/F7 · AlertsFiltersSheet MainFilterContent: SingleChoiceSegmentedButtonRow (All/WAF only/Non-WAF) above FilterRows, selected = filters.alertType ?: ALL; onChange -> viewModel.updateFilters(filters.copy(alertType=it, isAppsec=null)) draft only. Existing applyFilters/resetFilters flow unchanged (defaults null make reset clear).
D4 · S4/F7 · AlertListItem Content: WAF chip (primary bg, white bold, capsule) above author when alert.isAppsec==true.
D5 · S5/F7 · AlertDetailsContent: AppSec section between Scenario and Origin when isAppsec==true or any appsec* non-null; rows Type(displayAlertKind localized)/Rule/Method/URI/Host only when non-empty, Host reuses R.string.field_host; leakspeed row only when data.leakspeed.isNotEmpty() with scenarioGroupSize recount (existing conditional pattern).
D6 · S6/F7 · EventItem.kt: pure fun appSecEventFields(meta, fallbackMethod, fallbackHost) returning data class AppSecEventFields(host,uri,method,ruleName,matchedZones,message) with first-non-empty extraction and ?? fallbacks; @Composable AppSecEventItem reusing RoundedCornersListTile/EventBadge/EventFullDetailsSheet (host right-aligned, method uppercase chip primary, rule shield icon, zones, message; omit empties). AlertDetailsContent picks AppSecEventItem iff data.isAppsec==true, legacy EventItem otherwise unchanged.
D7 · S7/F7 · ScenarioParser.kt: fun isAppSecScenario (lowercase contains appsec||vpatch-, iOS shortcut comment) and sealed AlertKindDisplay {Waf,Capi,Papi,CrowdSec,BotDetection,Raw(value)} + fun displayAlertKind(kind): AlertKindDisplay case-insensitive, Raw preserves original. Pure JVM; Compose localizes (BotDetection -> R.string.bot_detection, Waf -> R.string.waf, others literal).
D8 · S8/F7 · DashboardItem SCENARIO: WAF pill (primary pill like author pill) before author pill when isAppSecScenario(label) on full label.
D9 · S9,S10/F6,F7 · DashboardBarChart.kt: pure data class AlertBarSegments(logs,waf) + fun alertBarSegments(entry) with min/max clamping formula. Render 3 grouped bars/day (Decisions existing red, Log existing orange alertColor, WAF MaterialTheme.colorScheme.primary captured before remember), 3-item legend (decisions/log_alerts/waf_alerts). Popup single-value and grouped-not-stacked = intentional platform difference (compose-charts 0.2.5 limitation), recorded here.
D10 · S11 · Strings en/es/de: alert_type, all, waf_only, non_waf, log_alerts, waf_alerts, appsec, bot_detection, rule, uri, waf. Values from iOS xcstrings (es/de: Alertas de logs/Log-Alarme etc.); de bot_detection='Bot-Erkennung', rule='Regel' are Android-new (missing in iOS). Reuse existing method/type/field_host.
D11 · S12 · Lists: no code change; visual check only.
Test plan (exact case names frozen): AlertsApiClientIntegrationTest += fetchAlertsDecodesAppSecFields, fetchAlertsDecodesWithoutAppSecFields, fetchAlertsPrefersAlertTypeOverIsAppsec, fetchAlertsSendsIsAppsecWhenAlertTypeMissing, fetchAlertsOmitsEmptyAppSecParams, fetchAlertsSendsIpOwnerSnakeCaseParam (MockWebServer takeRequest URL assertions, precedent NotificationChannelsApiClientTest). ScenarioParserTest += isAppSecScenarioDetectsAppsecAndVpatchMarkers, isAppSecScenarioRejectsNonAppSecScenarios, displayAlertKindMapsKnownKinds, displayAlertKindUnknownPassthrough. AlertsListViewModelTest += alertTypeDraftNotAppliedUntilApply, resetFiltersClearsAlertType. New AppSecEventFieldsTest (event package): appSecEventFieldsPreferMetaValues, appSecEventFieldsUseUriAndMsgFallbackKeys, appSecEventFieldsEmptyMetaAllNull. New AppSecStringsTest (Robolectric en/es/de like LanguageStringsTest): appSecStringsEnglish, appSecStringsSpanish, appSecStringsGerman. New DashboardBarChartSegmentsTest (dashboard components package): alertBarSegmentsSplitsLogsAndWaf, alertBarSegmentsFallbackAllLogs, alertBarSegmentsClampsWafToTotal, alertBarSegmentsUsesExplicitLogsCount, alertBarSegmentsZeroDay.

## Test plan

### alerts-api · test · S1, S2

    ./gradlew :app:testDebugUnitTest --tests '*AlertsApiClientIntegrationTest' --rerun-tasks

Expected passing evidence: BUILD SUCCESSFUL.

Required report: {"format": "junit", "path": "app/build/test-results/testDebugUnitTest/TEST-*.xml", "cases": ["fetchAlertsDecodesAppSecFields", "fetchAlertsDecodesWithoutAppSecFields", "fetchAlertsPrefersAlertTypeOverIsAppsec", "fetchAlertsSendsIsAppsecWhenAlertTypeMissing", "fetchAlertsOmitsEmptyAppSecParams", "fetchAlertsSendsIpOwnerSnakeCaseParam"]}

Expected failure before implementation: Unresolved reference|AssertionError|isAppsec|alertType.

### alerts-domain · test · S3, S6, S7, S11

    ./gradlew :app:testDebugUnitTest --tests '*ScenarioParserTest' --tests '*AlertsListViewModelTest' --tests '*AppSecEventFieldsTest' --tests '*AppSecStringsTest' --rerun-tasks

Expected passing evidence: BUILD SUCCESSFUL.

Required report: {"format": "junit", "path": "app/build/test-results/testDebugUnitTest/TEST-*.xml", "cases": ["isAppSecScenarioDetectsAppsecAndVpatchMarkers", "isAppSecScenarioRejectsNonAppSecScenarios", "displayAlertKindMapsKnownKinds", "displayAlertKindUnknownPassthrough", "alertTypeDraftNotAppliedUntilApply", "resetFiltersClearsAlertType", "appSecEventFieldsPreferMetaValues", "appSecEventFieldsUseUriAndMsgFallbackKeys", "appSecEventFieldsEmptyMetaAllNull", "appSecStringsEnglish", "appSecStringsSpanish", "appSecStringsGerman"]}

Expected failure before implementation: Unresolved reference|AssertionError|alertBarSegments|isAppSecScenario|displayAlertKind|appSecEventFields.

### dashboard-segments · test · S9

    ./gradlew :app:testDebugUnitTest --tests '*DashboardBarChartSegmentsTest' --rerun-tasks

Expected passing evidence: BUILD SUCCESSFUL.

Required report: {"format": "junit", "path": "app/build/test-results/testDebugUnitTest/TEST-*.xml", "cases": ["alertBarSegmentsSplitsLogsAndWaf", "alertBarSegmentsFallbackAllLogs", "alertBarSegmentsClampsWafToTotal", "alertBarSegmentsUsesExplicitLogsCount", "alertBarSegmentsZeroDay"]}

Expected failure before implementation: Unresolved reference|AssertionError|alertBarSegments.

### suite · test · S1, S2, S3, S6, S7, S9, S11

    ./gradlew :app:testDebugUnitTest --rerun-tasks

Expected passing evidence: BUILD SUCCESSFUL.

Required report: {"format": "junit", "path": "app/build/test-results/testDebugUnitTest/TEST-*.xml", "cases": ["fetchAlertsDecodesAppSecFields", "fetchAlertsDecodesWithoutAppSecFields", "fetchAlertsPrefersAlertTypeOverIsAppsec", "fetchAlertsSendsIsAppsecWhenAlertTypeMissing", "fetchAlertsOmitsEmptyAppSecParams", "fetchAlertsSendsIpOwnerSnakeCaseParam", "isAppSecScenarioDetectsAppsecAndVpatchMarkers", "isAppSecScenarioRejectsNonAppSecScenarios", "displayAlertKindMapsKnownKinds", "displayAlertKindUnknownPassthrough", "alertTypeDraftNotAppliedUntilApply", "resetFiltersClearsAlertType", "appSecEventFieldsPreferMetaValues", "appSecEventFieldsUseUriAndMsgFallbackKeys", "appSecEventFieldsEmptyMetaAllNull", "appSecStringsEnglish", "appSecStringsSpanish", "appSecStringsGerman", "alertBarSegmentsSplitsLogsAndWaf", "alertBarSegmentsFallbackAllLogs", "alertBarSegmentsClampsWafToTotal", "alertBarSegmentsUsesExplicitLogsCount", "alertBarSegmentsZeroDay"]}

### build · build · S3, S4, S5, S6, S8, S10

    ./gradlew :app:assembleDebug

Expected passing evidence: BUILD SUCCESSFUL.

TDD exception for S4 · Pure Compose rendering; predicate isAppsec==true covered by S1 decode tests. Alternative: proofloop-ui emulator screenshots on integrated build (chip present on AppSec alert, absent on log alert).

TDD exception for S5 · Compose section/row visibility; only logic displayAlertKind is RED-covered via S7. Alternative: proofloop-ui screenshots of details (full AppSec, subset rows, non-AppSec empty leakspeed).

TDD exception for S8 · Compose pill; logic isAppSecScenario RED-covered via S7. Alternative: proofloop-ui screenshots phone+tablet/full-list.

TDD exception for S10 · Chart rendering via compose-charts 0.2.5 grouped-only bars and single-value popup (recorded library limitation); segment logic RED-covered via S9. Alternative: proofloop-ui screenshots with distinct Decisions/Log/WAF counts, 3-item legend, single-value popup.

TDD exception for S12 · No code change by D11: ListsListPane already has unconditional 12.dp padding; no failing behavior to reproduce. Alternative: proofloop-ui compact Lists screenshot unclipped.
