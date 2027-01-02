package com.jgeek00.crowdsecmonitor.ui.screens.dashboard.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.res.stringResource
import com.jgeek00.crowdsecmonitor.R
import com.jgeek00.crowdsecmonitor.constants.Enums
import com.jgeek00.crowdsecmonitor.ui.components.toFlagEmoji
import uk.co.bocajsolutions.cardshape.Shape
import java.util.Locale
import kotlin.math.roundToInt
import androidx.compose.ui.platform.LocalLocale
import com.jgeek00.crowdsecmonitor.ui.components.RoundedCornersListTile
import com.jgeek00.crowdsecmonitor.utils.isAppSecScenario
import com.jgeek00.crowdsecmonitor.utils.parseScenario
import com.jgeek00.crowdsecmonitor.ui.theme.LocalDarkTheme

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun DashboardItem(
    index: Int,
    listLength: Int,
    itemType: Enums.DashboardItemType,
    label: String,
    amount: Int,
    percentage: Double,
    color: Color? = null,
    isHighlighted: Boolean = false,
    modifier: Modifier = Modifier
) {
    val rowBackground by animateColorAsState(
        targetValue = if (isHighlighted) MaterialTheme.colorScheme.primaryContainer
                      else (
                        if (LocalDarkTheme.current)
                            MaterialTheme.colorScheme.surfaceContainerHighest
                        else
                            MaterialTheme.colorScheme.surface
                      ),
        animationSpec = tween(durationMillis = 120),
        label = "itemHighlight"
    )

    Box(
        modifier = modifier
    ) {
        RoundedCornersListTile(
            index = index,
            totalItems = listLength,
            customBackground = rowBackground
        ) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .padding(vertical = 6.dp)
                    .fillMaxWidth()
            ) {
                Row(
                    horizontalArrangement = Arrangement.Start,
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f)
                ) {
                    if (color != null) {
                        ColorDot(color)
                        Spacer(Modifier.width(8.dp))
                    }
                    when (itemType) {
                        Enums.DashboardItemType.COUNTRY -> {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(label.toFlagEmoji())
                                Spacer(Modifier.width(8.dp))
                                Text(
                                    text = Locale(
                                        "",
                                        label.uppercase()
                                    ).getDisplayCountry(LocalLocale.current.platformLocale)
                                        .ifBlank { label.uppercase() },
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }

                        Enums.DashboardItemType.IP_OWNER -> {
                            Text(text = label, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        }

                        Enums.DashboardItemType.SCENARIO -> {
                            val parts = parseScenario(label)
                            val type = parts.author.trim()
                            val name = parts.name.trim()
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                val showWafPill = isAppSecScenario(label)
                                if (showWafPill) {
                                    Text(
                                        text = stringResource(R.string.waf),
                                        style = MaterialTheme.typography.bodySmall,
                                        fontWeight = FontWeight.SemiBold,
                                        color = Color.White,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                        modifier = Modifier
                                            .clip(
                                                RoundedCornerShape(
                                                    topStart = 20.dp,
                                                    bottomStart = 20.dp,
                                                    topEnd = 0.dp,
                                                    bottomEnd = 0.dp
                                                )
                                            )
                                            .background(MaterialTheme.colorScheme.primary)
                                            .padding(horizontal = 8.dp, vertical = 2.dp)
                                    )
                                    Spacer(Modifier.width(2.dp))
                                }
                                Text(
                                    text = type,
                                    style = MaterialTheme.typography.bodySmall,
                                    fontWeight = FontWeight.SemiBold,
                                    color = Color.White,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier
                                        .clip(
                                            if (showWafPill) {
                                                RoundedCornerShape(
                                                    topStart = 0.dp,
                                                    bottomStart = 0.dp,
                                                    topEnd = 20.dp,
                                                    bottomEnd = 20.dp
                                                )
                                            } else {
                                                RoundedCornerShape(20.dp)
                                            }
                                        )
                                        .background(Color.Gray)
                                        .padding(horizontal = 8.dp, vertical = 2.dp)
                                )
                                Spacer(Modifier.width(8.dp))
                                Text(
                                    text = name,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }

                        Enums.DashboardItemType.TARGET -> {
                            Text(text = label, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        }
                    }
                }
                Row(
                    horizontalArrangement = Arrangement.End,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "$amount",
                        maxLines = 1,
                        overflow = TextOverflow.Visible
                    )
                    Spacer(Modifier.width(4.dp))
                    Text(
                        text = "(${(percentage * 100).roundToInt()}%)",
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        fontSize = 12.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Visible
                    )
                }
            }
        }
    }
}

@Composable
private fun ColorDot(color: Color) {
    Box(
        modifier = Modifier
            .size(12.dp)
            .clip(CircleShape)
            .background(color)
    )
}

