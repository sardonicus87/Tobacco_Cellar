package com.sardonicus.tobaccocellar.ui.stats

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.LocalIndication
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.TextAutoSize
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme.colorScheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.sardonicus.tobaccocellar.R
import com.sardonicus.tobaccocellar.ui.utilities.localizationUtil.rtlIsolate
import kotlinx.coroutines.delay
import kotlin.time.Duration.Companion.milliseconds

@Composable
fun QuickStatsSection(
    rawStats: RawStats,
    filteredStats: FilteredStats,
    availableSections: AvailableSections,
    selectionKey: () -> Int,
    selectionFocused: (Boolean) -> Unit,
    expanded: Boolean,
    contract: () -> Unit,
    expand: () -> Unit,
    modifier: Modifier = Modifier
) {
    var iconExpanded by remember { mutableStateOf(expanded) }

    LaunchedEffect(expanded) {
        if (expanded) { delay(250.milliseconds); iconExpanded = true }
        else { delay(250.milliseconds); iconExpanded = false }
    }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(start = 12.dp),
        horizontalAlignment = Alignment.Start,
        verticalArrangement = Arrangement.Top
    ) {
        Row(
            modifier = Modifier
                .padding(vertical = 2.dp)
                .padding(horizontal = 12.dp),
            horizontalArrangement = Arrangement.Start,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = stringResource(R.string.raw_stats_v2),
                modifier = Modifier.weight(1f),
                autoSize = TextAutoSize.StepBased(14.sp, 16.sp),
                maxLines = 1,
                fontWeight = FontWeight.Medium,
                textAlign = TextAlign.Start,
                color = colorScheme.onBackground
            )
            Spacer(Modifier.width(32.dp))
            Text(
                text = stringResource(R.string.filtered_stats_v2),
                modifier = Modifier.weight(1f),
                autoSize = TextAutoSize.StepBased(14.sp, 16.sp),
                maxLines = 1,
                fontWeight = FontWeight.Medium,
                textAlign = TextAlign.Start,
                color = colorScheme.onBackground
            )
        }
        // First Section basic counts
        Row(
            modifier = Modifier
                .padding(vertical = 2.dp)
                .padding(horizontal = 12.dp)
                .fillMaxWidth()
        ) {
            val showFavDis = rawStats.favoriteCount > 0 || rawStats.dislikedCount > 0

            val rawText = buildBroadStats(
                rawStats.blendsCount, rawStats.brandsCount, rawStats.averageRating,
                rawStats.favoriteCount, rawStats.dislikedCount, rawStats.totalQuantity,
                rawStats.estimatedWeight, rawStats.totalZeroQuantity, rawStats.totalOpened,
                showFavDis)
            val filteredText = buildBroadStats(
                filteredStats.blendsCount, filteredStats.brandsCount, filteredStats.averageRating,
                filteredStats.favoriteCount, filteredStats.dislikedCount, filteredStats.totalQuantity,
                filteredStats.estimatedWeight, filteredStats.totalZeroQuantity, filteredStats.totalOpened,
                showFavDis)
            key(selectionKey()) { SelectionContainer(Modifier
                .weight(1f)
                .onFocusChanged { selectionFocused(it.isFocused) }
            ) {
                Text(
                    text = rawText,
                    modifier = Modifier
                        .weight(1f)
                        .padding(bottom = 12.dp),
                    autoSize = TextAutoSize.StepBased(11.sp, 15.sp),
                    textAlign = TextAlign.Start,
                    softWrap = false
                )
            } }
            Spacer(Modifier.width(32.dp))
            key(selectionKey()) { SelectionContainer(Modifier
                .weight(1f)
                .onFocusChanged { selectionFocused(it.isFocused) }
            ) {
                Text(
                    text = filteredText,
                    modifier = Modifier.weight(1f),
                    autoSize = TextAutoSize.StepBased(11.sp, 15.sp),
                    textAlign = TextAlign.Start,
                    softWrap = false,
                )
            } }
        }

        // Second Section counts per type
        if (availableSections.type) {
            StatSubSection(
                label = stringResource(R.string.type_v2),
                rawField = rawStats.totalByType,
                filteredField = filteredStats.totalByType,
                selectionKey = selectionKey,
                selectionFocused = selectionFocused,
                modifier = Modifier
                    .padding(start = 12.dp)
            )
        }
        if (availableSections.anyAvailable) {
            AnimatedVisibility (
                visible = expanded,
                enter = expandVertically(tween(250), Alignment.Top) + fadeIn(tween(250)),
                exit = shrinkVertically(tween(250), Alignment.Top) + fadeOut(tween(250))
            ) {
                Column {
                    availableSections.available.forEach { (label, raw, filtered) ->
                        StatSubSection(
                            label = label,
                            rawField = raw,
                            filteredField = filtered,
                            selectionKey = selectionKey,
                            selectionFocused = selectionFocused,
                            modifier = Modifier.padding(start = 12.dp)
                        )
                    }
                }
            }

            // Expand/collapse
            Row(
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(24.dp)
                    .padding(start = 4.dp, end = 16.dp)
                    .clip(RoundedCornerShape(25))
                    .clickable(null, LocalIndication.current) { if (expanded) { contract() } else { expand() } }
                    .padding(horizontal = 8.dp)
            ) {
                HorizontalDivider(Modifier.weight(1f), 1.dp)
                Icon(
                    painter = painterResource(id = if (iconExpanded) R.drawable.double_up else R.drawable.double_down),
                    contentDescription = "collapse",
                    modifier = Modifier
                        .padding(horizontal = 4.dp)
                        .size(18.dp),
                    tint = LocalContentColor.current.copy(alpha = 0.5f)
                )
                HorizontalDivider(Modifier.weight(1f), 1.dp)
            }
        }

        Spacer(Modifier.height(8.dp))
    }
}

@Composable
private fun buildBroadStats(
    blendsCount: Int,
    brandsCount: Int,
    averageRating: String,
    favoriteCount: Int,
    dislikedCount: Int,
    totalQuantity: Int,
    estimatedWeight: String,
    totalZeroQuantity: Int,
    totalOpened: Int?,
    showFavDis: Boolean
): String {
    val blendsBrands = stringResource(R.string.stats_blends_brands_v2, blendsCount, brandsCount)
    val avgRatingStr = if (averageRating.isNotBlank()) stringResource(R.string.stats_average_rating_v2, averageRating) else null
    val favDisStr = if (showFavDis) stringResource(R.string.stats_favorites_disliked_v2, favoriteCount, dislikedCount) else null
    val totalTinsStr = stringResource(R.string.stats_total_tins_v2, totalQuantity)
    val estWeightStr = stringResource(R.string.stats_estimated_weight_v2, estimatedWeight).rtlIsolate()
    val outOfStockStr = stringResource(R.string.stats_out_of_stock_v2, totalZeroQuantity)
    val openedStr = totalOpened?.let { stringResource(R.string.stats_opened_v2, it) }

    return remember(blendsCount, brandsCount, averageRating, favoriteCount, dislikedCount,
        totalQuantity, estimatedWeight, totalZeroQuantity, totalOpened, showFavDis) {
        buildString { append(blendsBrands); if (!avgRatingStr.isNullOrBlank()) append("\n")
            .append(avgRatingStr); if (favDisStr != null) append("\n").append(favDisStr)
            append("\n").append(totalTinsStr).append("\n").append(estWeightStr).append("\n")
                .append(outOfStockStr); if (openedStr != null) append("\n").append(openedStr)
        }
    }
}

@Composable
private fun StatSubSection(
    label: String,
    rawField: Map<String, Int>,
    filteredField: Map<String, Int>,
    selectionKey: () -> Int,
    selectionFocused: (Boolean) -> Unit,
    modifier: Modifier = Modifier
) {
    Box (
        modifier = modifier.fillMaxWidth(),
        contentAlignment = Alignment.TopStart
    ) {
        Text(
            text = label,
            fontSize = 13.5.sp,
            modifier = Modifier
                .padding(start = 2.dp)
                .offset(y = (-2).dp),
            fontWeight = FontWeight.Medium,
            textAlign = TextAlign.Start,
            color = colorScheme.onBackground.copy(alpha = 0.4f)
        )
        Row(
            horizontalArrangement = Arrangement.Start,
            verticalAlignment = Alignment.Top,
            modifier = Modifier
                .fillMaxWidth()
                .height(IntrinsicSize.Min)
        ) {
            // Raw Stats
            Column (
                modifier = Modifier
                    .weight(1f)
                    .padding(bottom = 16.dp)
            ) {
                HorizontalDivider(Modifier
                    .padding(bottom = 20.dp)
                    .fillMaxWidth(.65f), 1.dp)
                key(selectionKey()) { SelectionContainer(
                    Modifier
                        .fillMaxWidth()
                        .onFocusChanged { selectionFocused(it.isFocused) }
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(start = 4.dp),
                        horizontalArrangement = Arrangement.Start,
                        verticalAlignment = Alignment.Top,
                    ) {
                        // Value
                        Column(
                            modifier = Modifier
                                .width(IntrinsicSize.Min)
                                .padding(end = 6.dp),
                            horizontalAlignment = Alignment.Start,
                            verticalArrangement = Arrangement.Top,
                        ) {
                            rawField.forEach {
                                Text(
                                    text = "${it.value} ",
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(end = 1.dp),
                                    textAlign = TextAlign.Start,
                                    fontSize = 15.sp,
                                )
                            }
                        }
                        // Key
                        Column(
                            modifier = Modifier
                                .fillMaxWidth(),
                            horizontalAlignment = Alignment.Start,
                            verticalArrangement = Arrangement.Top,
                        ) {
                            val height: Dp = with(LocalDensity.current) { 24.sp.toDp() }
                            rawField.forEach {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth(.8f)
                                        .height(height),
                                    contentAlignment = Alignment.CenterStart
                                ) {
                                    Text(
                                        text = it.key,
                                        style = TextStyle(
                                            color = LocalContentColor.current,
                                        ),
                                        maxLines = 2,
                                        autoSize = TextAutoSize.StepBased(
                                            minFontSize = 9.sp,
                                            maxFontSize = 15.sp,
                                            stepSize = .02.sp
                                        ),
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                        }
                    }
                } }
            }

            Spacer(Modifier.width(8.dp))

            // Filtered Stats
            Column (
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight()
            ) {
                HorizontalDivider(Modifier
                    .padding(bottom = 20.dp)
                    .fillMaxWidth(.65f), 1.dp)
                key(selectionKey()) { SelectionContainer(
                    Modifier.onFocusChanged { selectionFocused(it.isFocused) }
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(start = 4.dp),
                        horizontalArrangement = Arrangement.Start,
                        verticalAlignment = Alignment.Top,
                    ) {
                        if (filteredField.any { it.value > 0 } ) {
                            // Value
                            Column(
                                modifier = Modifier
                                    .width(IntrinsicSize.Min)
                                    .padding(end = 12.dp),
                                horizontalAlignment = Alignment.Start,
                                verticalArrangement = Arrangement.Top,
                            ) {
                                filteredField.forEach {
                                    if (it.value == 0) {
                                        Text(
                                            text = "",
                                            modifier = Modifier,
                                            textAlign = TextAlign.Start,
                                            fontSize = 15.sp,
                                        )
                                    } else {
                                        Text(
                                            text = "${it.value} ",
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(end = 1.dp),
                                            textAlign = TextAlign.Start,
                                            fontSize = 15.sp,
                                        )
                                    }
                                }
                            }

                            // Key
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth(),
                                horizontalAlignment = Alignment.Start,
                                verticalArrangement = Arrangement.Top,
                            ) {
                                val height: Dp = with(LocalDensity.current) { 24.sp.toDp() }
                                filteredField.forEach {
                                    if (it.value == 0) {
                                        Text(
                                            text = "--",
                                            modifier = Modifier
                                                .padding(start = 12.dp)
                                                .alpha(.5f),
                                            textAlign = TextAlign.Start,
                                            fontSize = 15.sp,
                                        )
                                    } else {
                                        Box(
                                            modifier = Modifier
                                                .fillMaxWidth(.8f)
                                                .height(height),
                                            contentAlignment = Alignment.CenterStart
                                        ) {
                                            Text(
                                                text = it.key,
                                                style = TextStyle(
                                                    color = LocalContentColor.current,
                                                ),
                                                maxLines = 2,
                                                autoSize = TextAutoSize.StepBased(
                                                    minFontSize = 9.sp,
                                                    maxFontSize = 15.sp,
                                                    stepSize = .02.sp
                                                ),
                                                overflow = TextOverflow.Ellipsis
                                            )
                                        }
                                    }
                                }
                            }
                        } else {
                            Column(
                                modifier = Modifier
                                    .fillMaxHeight()
                                    .fillMaxWidth(),
                                horizontalAlignment = Alignment.Start,
                                verticalArrangement = Arrangement.Center,
                            ) {
                                val bottom = with(LocalDensity.current) { 13.5.sp.toDp() }
                                Text(
                                    text = stringResource(R.string.nothing_found_v2),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .alpha(.6f)
                                        .padding(start = 12.dp, bottom = bottom),
                                    textAlign = TextAlign.Start,
                                    fontSize = 15.sp,
                                )
                            }
                        }
                    }
                } }
            }
        }
    }
}