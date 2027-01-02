package com.jgeek00.crowdsecmonitor.ui.screens.alerts.details

import android.content.Context
import androidx.browser.customtabs.CustomTabsIntent
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.ui.input.nestedscroll.NestedScrollConnection
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.OpenInNew
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.core.net.toUri
import com.jgeek00.crowdsecmonitor.R
import com.jgeek00.crowdsecmonitor.constants.Enums
import com.jgeek00.crowdsecmonitor.constants.URLs
import com.jgeek00.crowdsecmonitor.data.models.AlertDetailsResponse
import com.jgeek00.crowdsecmonitor.data.models.LoadingResult
import com.jgeek00.crowdsecmonitor.data.models.toDecisionsListResponseItem
import com.jgeek00.crowdsecmonitor.ui.components.CountryFlag
import com.jgeek00.crowdsecmonitor.ui.components.ListItemContent
import com.jgeek00.crowdsecmonitor.ui.components.RoundedCornersListTile
import com.jgeek00.crowdsecmonitor.ui.components.SectionHeader
import com.jgeek00.crowdsecmonitor.ui.screens.alerts.components.event.AppSecEventItem
import com.jgeek00.crowdsecmonitor.ui.screens.alerts.components.event.EventItem
import com.jgeek00.crowdsecmonitor.ui.screens.decisions.components.DecisionListItem
import com.jgeek00.crowdsecmonitor.utils.AlertKindDisplay
import com.jgeek00.crowdsecmonitor.utils.displayAlertKind
import com.jgeek00.crowdsecmonitor.utils.parseScenario
import com.jgeek00.crowdsecmonitor.utils.reverseGeocode

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun AlertDetailsContent(
    data: AlertDetailsResponse,
    innerPadding: PaddingValues,
    isRefreshing: Boolean,
    onRefresh: () -> Unit,
    onNavigateToDecision: ((Int) -> Unit)?,
    nestedScrollConnection: NestedScrollConnection,
    context: Context
) {
    var geocodedLocation by remember { mutableStateOf<LoadingResult<String>>(LoadingResult.Loading) }

    LaunchedEffect(data.source.latitude, data.source.longitude) {
        if (data.source.latitude != null && data.source.longitude != null) {
            val result = reverseGeocode(context, data.source.latitude, data.source.longitude)
            geocodedLocation = if (result != null) {
                LoadingResult.Success(result)
            } else {
                LoadingResult.Failure(Exception())
            }
        }
    }

    PullToRefreshBox(
        isRefreshing = isRefreshing,
        onRefresh = onRefresh,
        modifier = Modifier
            .fillMaxSize()
            .padding(innerPadding)
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .nestedScroll(nestedScrollConnection)
        ) {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp)
        ) {
            item {
                SectionHeader(
                    text = stringResource(R.string.message),
                    topPadding = Enums.SectionHeaderPaddingTop.NONE
                )
            }
            item {
                Card(modifier = Modifier.fillMaxWidth()) {
                    Text(
                        text = data.message,
                        style = MaterialTheme.typography.bodyMedium,
                        modifier = Modifier.padding(16.dp)
                    )
                }
            }

            item {
                SectionHeader(text = stringResource(R.string.scenario))
            }
            item {
                val parts = parseScenario(data.scenario)
                val author = parts.author
                val name = parts.name
                val hubUrl = URLs.crowdsecHubScenario(data.scenario)

                val scenarioGroupSize = buildList {
                    add(Unit) // link row always present
                    if (data.scenarioVersion.isNotBlank()) add(Unit)
                    add(Unit) // capacity
                    if (data.leakspeed.isNotEmpty()) add(Unit)
                }.size

                var idx = 0

                RoundedCornersListTile(
                    index = idx,
                    totalItems = scenarioGroupSize,
                    onClick = {
                        CustomTabsIntent.Builder()
                            .setShowTitle(true)
                            .build()
                            .launchUrl(context, hubUrl.toUri())
                    },
                ) {
                    Row(
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            if (name.isNotBlank()) {
                                Text(
                                    text = author,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Spacer(modifier = Modifier.height(2.dp))
                                Text(
                                    text = name,
                                    style = MaterialTheme.typography.bodyMedium,
                                    fontWeight = FontWeight.Medium
                                )
                            } else {
                                Text(
                                    text = data.scenario,
                                    style = MaterialTheme.typography.bodyMedium,
                                    fontWeight = FontWeight.Medium
                                )
                            }
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.OpenInNew,
                            contentDescription = stringResource(R.string.open_in_browser),
                            tint = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
                idx++

                if (data.scenarioVersion.isNotBlank()) {
                    RoundedCornersListTile(
                        index = idx,
                        totalItems = scenarioGroupSize,
                    ) {
                        ListItemContent(
                            headlineText = stringResource(R.string.version),
                            subHeadlineText = data.scenarioVersion
                        )
                    }
                    idx++
                }

                RoundedCornersListTile(
                    index = idx,
                    totalItems = scenarioGroupSize,
                ) {
                    ListItemContent(
                        headlineText = stringResource(R.string.capacity),
                        subHeadlineText = data.capacity.toString()
                    )
                }
                idx++

                if (data.leakspeed.isNotEmpty()) {
                    RoundedCornersListTile(
                        index = idx,
                        totalItems = scenarioGroupSize,
                    ) {
                        ListItemContent(
                            headlineText = stringResource(R.string.leakspeed),
                            subHeadlineText = data.leakspeed
                        )
                    }
                }
            }

            val showAppSecSection = data.isAppsec == true ||
                data.appsecRule != null || data.appsecUri != null ||
                data.appsecHost != null || data.appsecMethod != null
            if (showAppSecSection) {
                item {
                    SectionHeader(text = stringResource(R.string.appsec))
                }
                item {
                    val kindValue = data.kind?.takeIf { it.isNotEmpty() }
                    val typeValue = kindValue?.let { kind ->
                        when (val display = displayAlertKind(kind)) {
                            AlertKindDisplay.Waf -> stringResource(R.string.waf)
                            AlertKindDisplay.BotDetection -> stringResource(R.string.bot_detection)
                            AlertKindDisplay.Capi -> "CAPI"
                            AlertKindDisplay.Papi -> "PAPI"
                            AlertKindDisplay.CrowdSec -> "CrowdSec"
                            is AlertKindDisplay.Raw -> display.value
                        }
                    }
                    val appSecRows = buildList {
                        if (!typeValue.isNullOrEmpty()) add(stringResource(R.string.type) to typeValue)
                        if (!data.appsecRule.isNullOrEmpty()) add(stringResource(R.string.rule) to data.appsecRule)
                        if (!data.appsecMethod.isNullOrEmpty()) add(stringResource(R.string.method) to data.appsecMethod)
                        if (!data.appsecUri.isNullOrEmpty()) add(stringResource(R.string.uri) to data.appsecUri)
                        if (!data.appsecHost.isNullOrEmpty()) add(stringResource(R.string.field_host) to data.appsecHost)
                    }

                    appSecRows.forEachIndexed { rowIdx, (label, value) ->
                        RoundedCornersListTile(
                            index = rowIdx,
                            totalItems = appSecRows.size,
                        ) {
                            ListItemContent(
                                headlineText = label,
                                subHeadlineText = value
                            )
                        }
                    }
                }
            }

            item {
                SectionHeader(text = stringResource(R.string.origin))
            }
            item {
                val originGroupSize = buildList {
                    add(Unit) // ip address
                    if (!data.source.cn.isNullOrBlank()) add(Unit) // country
                    if (data.source.latitude != null && data.source.longitude != null) add(Unit) // location
                    if (!data.source.asName.isNullOrBlank()) add(Unit) // ip owner
                }.size

                var idx = 0

                RoundedCornersListTile(
                    index = idx,
                    totalItems = originGroupSize,
                ) {
                    ListItemContent(
                        headlineText = stringResource(R.string.ip_address),
                        subHeadlineText = data.source.value
                    )
                }
                idx++

                if (!data.source.cn.isNullOrBlank()) {
                    RoundedCornersListTile(
                        index = idx,
                        totalItems = originGroupSize,
                    ) {
                        ListItemContent(
                            headlineText = stringResource(R.string.country),
                            subHeadlineComponent = { CountryFlag(countryCode = data.source.cn) }
                        )
                    }
                    idx++
                }

                if (data.source.latitude != null && data.source.longitude != null) {
                    RoundedCornersListTile(
                        index = idx,
                        totalItems = originGroupSize,
                    ) {
                        ListItemContent(
                            headlineText = stringResource(R.string.location),
                            subHeadlineComponent = {
                                when (geocodedLocation) {
                                    is LoadingResult.Loading -> CircularProgressIndicator(
                                        modifier = Modifier.size(16.dp),
                                        strokeWidth = 2.dp
                                    )
                                    is LoadingResult.Success -> Text(
                                        text = (geocodedLocation as LoadingResult.Success<String>).value,
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                    is LoadingResult.Failure -> Text(
                                        text = stringResource(R.string.not_available),
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        )
                    }
                    idx++
                }

                if (!data.source.asName.isNullOrBlank()) {
                    RoundedCornersListTile(
                        index = idx,
                        totalItems = originGroupSize,
                    ) {
                        ListItemContent(
                            headlineText = stringResource(R.string.ip_owner),
                            subHeadlineText = data.source.asName
                        )
                    }
                }
            }

            if (data.decisions.isNotEmpty()) {
                item {
                    SectionHeader(text = stringResource(R.string.decisions))
                }
                items(data.decisions, key = { it.id }) { decision ->
                    val idx = data.decisions.indexOf(decision)
                    DecisionListItem(
                        index = idx,
                        totalListAmount = data.decisions.size,
                        decision = decision.toDecisionsListResponseItem(),
                        viewModel = null,
                        onNavigateToDetails = if (onNavigateToDecision != null) {
                            { onNavigateToDecision.invoke(decision.id) }
                        } else null
                    )
                }
            }

            if (data.events.isNotEmpty()) {
                item {
                    SectionHeader(text = stringResource(R.string.events))
                }
                items(data.events.size) { index ->
                    val event = data.events[index]
                    if (data.isAppsec == true) {
                        AppSecEventItem(
                            event = event,
                            index = index,
                            total = data.events.size,
                            fallbackMethod = data.appsecMethod,
                            fallbackHost = data.appsecHost
                        )
                    } else {
                        EventItem(
                            event = event,
                            index = index,
                            total = data.events.size
                        )
                    }
                }
            }

            item { Spacer(modifier = Modifier.height(16.dp)) }
        }
        }
    }
}