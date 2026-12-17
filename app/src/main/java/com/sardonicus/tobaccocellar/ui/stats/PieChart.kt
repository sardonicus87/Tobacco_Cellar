package com.sardonicus.tobaccocellar.ui.stats

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.MaterialTheme.colorScheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Fill
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.TextMeasurer
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.sardonicus.tobaccocellar.R
import com.sardonicus.tobaccocellar.ui.blendDetails.formatDecimal
import com.sardonicus.tobaccocellar.ui.theme.LocalCustomColors
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlin.math.cos
import kotlin.math.min
import kotlin.math.sin

@Composable
fun PieChart(
    data: Map<String, Int>,
    modifier: Modifier = Modifier,
    showValues: Boolean = false,
    colors: List<Color> = listOf(
        LocalCustomColors.current.pieOne,
        LocalCustomColors.current.pieTwo,
        LocalCustomColors.current.pieThree,
        LocalCustomColors.current.pieFour,
        LocalCustomColors.current.pieFive,
        LocalCustomColors.current.pieSix,
        LocalCustomColors.current.pieSeven,
        LocalCustomColors.current.pieEight,
        LocalCustomColors.current.pieNine,
        LocalCustomColors.current.pieTen)
) {
    val total = data.values.sum()
    val textMeasurer = rememberTextMeasurer()

    val isLightTheme = LocalCustomColors.current.isLightTheme
    val background = colorScheme.background

    val otherLabel = stringResource(R.string.chart_other_v2)
    val density = LocalDensity.current

    BoxWithConstraints (modifier.aspectRatio(1f)) {
        val width = constraints.maxWidth.toFloat()
        val height = constraints.maxHeight.toFloat()
        val centerX = width / 2
        val centerY = height / 2
        val insideLabel = min(centerX, centerY) * .6f
        val outsideLabel = (min(centerX, centerY) * (1f)) + with(density) { ((20.dp.toPx() * .6f)) }

        val labelStyle = TextStyle(
            fontSize = 13.sp,
            fontWeight = FontWeight.Bold,
            textAlign = TextAlign.Start
        )
        val percentStyle = TextStyle(
            fontSize = 11.sp,
            fontWeight = FontWeight.Medium,
            textAlign = TextAlign.Center
        )

        Canvas(Modifier.fillMaxSize()) { drawSlices(data, colors, total) }

        val calculatedLabels by produceState(
            initialValue = emptyList(),
            data, total, showValues, isLightTheme, centerX, centerY, height
        ) {
            value = withContext(Dispatchers.Default) {
                calculateLabels(
                    data = data,
                    total = total,
                    showValues = showValues,
                    textMeasurer = textMeasurer,
                    labelStyle = labelStyle,
                    percentStyle = percentStyle,
                    outlineColor = Color.White,
                    outlineColorAlt = if (isLightTheme) Color.Black else background,
                    backgroundColor = background,
                    colors = colors,
                    centerX = centerX,
                    centerY = centerY,
                    insideRadius = insideLabel,
                    outsideRadius = outsideLabel,
                    otherLabel = otherLabel,
                    density = density,
                    height = height
                )
            }
        }

        calculatedLabels.forEach {
            StrokeText(
                text = it.text,
                color = it.color,
                outline = it.outline,
                strokeWidth = 12f,
                offset = Offset(it.x, it.y),
                style = it.style
            )
        }
    }
}

private fun DrawScope.drawSlices(
    data: Map<String, Int>,
    colors: List<Color>,
    total: Int,
) {
    var currentStartAngle = 270f

    data.forEach { [label, value] ->
        val sweepAngle = (value.toFloat() / total) * 360f

        drawArc(
            color = colors[data.keys.indexOf(label) % colors.size],
            startAngle = currentStartAngle,
            sweepAngle = sweepAngle,
            useCenter = true,
            style = Fill,
        )
        currentStartAngle += sweepAngle
    }
}

private fun calculateLabels(
    data: Map<String, Int>,
    total: Int,
    showValues: Boolean,
    textMeasurer: TextMeasurer,
    labelStyle: TextStyle,
    percentStyle: TextStyle,
    outlineColor: Color,
    outlineColorAlt: Color,
    backgroundColor: Color,
    colors: List<Color>,
    centerX: Float,
    centerY: Float,
    insideRadius: Float,
    outsideRadius: Float,
    otherLabel: String,
    density: Density,
    height: Float
): List<ChartLabel> = buildList {
    val startAngle = 270f
    var currentStartAngle = startAngle
    var outsideLabelCount = 0
    val outsideLabelThreshold = 25f
    val sliceCount = data.size
    val totalOutsideLabels = data.values.count { (it.toFloat() / total) * 360f < outsideLabelThreshold }
    val totalThinPercent = data.values.count {
        val normalizedMidpointAngle = (currentStartAngle + (it.toFloat() / total) * 360f) % 360f
        (it.toFloat() / total) * 360f < 10f && normalizedMidpointAngle > 245f
    }
    var thinCount = 0

    var firstOutsideLabelAngle = -1f
    var tempAngle = startAngle
    for ([_, value] in data) {
        val sweep = (value.toFloat() / total) * 360f
        if (sweep < outsideLabelThreshold) { firstOutsideLabelAngle = (tempAngle + sweep / 2f) % 360f; break }
        tempAngle += sweep
    }

    val moveToBottom = firstOutsideLabelAngle in 180f..235f

    val thinPercentMeasures = mutableMapOf<String, Float>()
    var tempMeasureAngle = startAngle

    // measure percentage pre-processing loop
    data.forEach { [label, value] ->
        val sweep = (value.toFloat() / total) * 360f
        val midpoint = tempMeasureAngle + sweep / 2f
        val normalizedMidpoint = (midpoint + 360f) % 360f

        if (sweep < 10f && normalizedMidpoint > 245f) {
            val valuePad = if (showValues) "($value) " else ""
            val percent = (value.toDouble() / total) * 100
            val percentCal = " ${formatDecimal(percent)}% " + valuePad
            val measuredWidth = textMeasurer.measure(
                text = AnnotatedString(percentCal),
                style = TextStyle(fontSize = 11.sp)
            ).size.width.toFloat()
            thinPercentMeasures[label] = measuredWidth
        }
        tempMeasureAngle += sweep
    }
    val spacing = with(density) { 3.dp.toPx() }
    val totalThinWidth = thinPercentMeasures.values.sum() + (spacing * (thinPercentMeasures.size - 1).coerceAtLeast(0))
    val orderedThinLabels = data.keys.filter { it in thinPercentMeasures.keys }

    data.forEach { [label, value] ->
        val sweepAngle = (value.toFloat() / total) * 360f
        val midpointAngle = currentStartAngle + (sweepAngle / 2)
        val normalizedMidpointAngle = (midpointAngle) % 360f
        val isOther = label == otherLabel && sweepAngle > outsideLabelThreshold
        if (sweepAngle < outsideLabelThreshold) { outsideLabelCount++ }
        if (sweepAngle < 10f && normalizedMidpointAngle > 245f) { thinCount++ }

        val radius =
            if (sweepAngle < outsideLabelThreshold && totalOutsideLabels > 1) { outsideRadius }
            else { if (sliceCount > 5 && isOther) { insideRadius * .65f } else { insideRadius } }

        /** label coloring */
        val targetColor = listOf(colors[3], colors[4], colors[5], colors[6])

        val labelColor = if (totalOutsideLabels > 1) {
            if (outsideLabelCount >= 1 && !isOther) { colors[data.keys.indexOf(label) % colors.size] }
            else { Color.Black }
        } else { Color.Black }

        val percentColor = if (totalOutsideLabels > 1) {
            if (outsideLabelCount >= 1 && !isOther) { colors[data.keys.indexOf(label) % colors.size] }
            else { Color.Black }
        } else { Color.Black }

        val labelOutline =
            if (totalOutsideLabels > 1 && outsideLabelCount >= 1 && !isOther) { // list
                if (labelColor in targetColor) outlineColorAlt else backgroundColor
            } else { outlineColor } // on slice label

        val percentOutline =
            if (totalOutsideLabels > 1 && outsideLabelCount >= 1 && !isOther) {
                if (percentColor in targetColor) outlineColorAlt else backgroundColor
            } else { outlineColor }


        /** label text formatting */
        val labelPad = " $label "
        val valuePad = if (showValues) "($value) " else ""
        val percent = (value.toDouble() / total) * 100
        val percentageCal = " ${formatDecimal(percent)}% " + valuePad

        val textLabel = textMeasurer.measure(
            text = AnnotatedString(labelPad),
            style = labelStyle,
            constraints = Constraints(maxWidth = 250),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )

        val percentageLabel = textMeasurer.measure(
            text = AnnotatedString(percentageCal),
            style = percentStyle,
            maxLines = 1
        )


        /** label positioning */
        val labelWidth = textLabel.size.width.toFloat()
        val labelHeight = textLabel.size.height.toFloat()
        val percentageWidth = percentageLabel.size.width.toFloat()
        val percentageHeight = percentageLabel.size.height.toFloat()
        val combinedHeight = labelHeight + percentageHeight

        val labelX = centerX + radius * cos(Math.toRadians(midpointAngle.toDouble())).toFloat()
        val labelY = centerY + radius * sin(Math.toRadians(midpointAngle.toDouble())).toFloat()
        val percentageX = centerX + radius * cos(Math.toRadians(midpointAngle.toDouble())).toFloat()
        val percentageY = centerY + radius * sin(Math.toRadians(midpointAngle.toDouble())).toFloat()

        val labelList = (labelHeight + spacing) * (outsideLabelCount - 1)
        val listHeight = (labelHeight + spacing) * totalOutsideLabels
        val listX = (centerX - outsideRadius) - 125

        val listY = (centerY - outsideRadius) - (percentageHeight * 1.5f)


        /** additional adjustment based on quadrant */
        val xOffsetFactor = when (normalizedMidpointAngle) {
            in 0f..90f -> (normalizedMidpointAngle - 0f) / (180f) // 0 to 0.5
            in 90f..180f -> (normalizedMidpointAngle - 0f) / (180f) // 0.5 to 1
            in 180f..270f -> (360f - normalizedMidpointAngle) / (180f)  // 1 to 0.5
            in 270f..360f -> (360f - normalizedMidpointAngle) / (180f) // 0.5 to 0
            else -> 0f
        }
        val yOffsetFactor = when (normalizedMidpointAngle) {
            in 0f..90f -> (90f - normalizedMidpointAngle) / (180f) // 0.5 to 0
            in 90f..180f -> (normalizedMidpointAngle - 90f) / (180f) // 0 to 0.5
            in 180f..270f -> (normalizedMidpointAngle - 90f) / (180f)  // 0.5 to 1
            in 270f..360f -> (450f - normalizedMidpointAngle) / (180f) // 1 to 0.5
            else -> 0f
        }


        /** final adjustment */
        val adjustedLabelX =
            if (sweepAngle < outsideLabelThreshold && totalOutsideLabels > 1) { listX } // list
            else { labelX - (labelWidth * xOffsetFactor) } // normal on-slice labels

        val adjustedLabelY =
            if (sweepAngle < outsideLabelThreshold && totalOutsideLabels > 1) { // list placement
                val listBase = if (moveToBottom) { height - listHeight } else { 0f }
                listBase + labelList }
            else { labelY - (combinedHeight * yOffsetFactor) } // normal on slice labels

        val adjustedPercentageX =
            if (sweepAngle < outsideLabelThreshold && totalOutsideLabels > 1) { // very thin slices extra adjustment
                if (sweepAngle < 10f && normalizedMidpointAngle > 245f && totalThinPercent > 0) { // list
                    val start = centerY - (totalThinWidth / 2)
                    val index = orderedThinLabels.indexOf(label)
                    val precedingWidth = orderedThinLabels.take(index).sumOf { thinPercentMeasures[it]?.toDouble() ?: 0.0 }.toFloat()
                    val precedingSpace = spacing * index

                    start + precedingWidth + precedingSpace
                }
                else { percentageX - (percentageWidth * xOffsetFactor) } // normal outside slice placement
            }
            else { adjustedLabelX + (labelWidth - percentageWidth) / 2 } // normal inside slice placement

        val adjustedPercentageY =
            if (sweepAngle < outsideLabelThreshold && totalOutsideLabels > 1) {
                if (sweepAngle < 10f && normalizedMidpointAngle > 245f && totalThinPercent > 1) { listY } // list placement
                else { percentageY - (percentageHeight * yOffsetFactor) } // outside slice placement
            }
            else { adjustedLabelY + labelHeight } // normal inside slice placement

        add(
            ChartLabel(
                text = labelPad,
                x = adjustedLabelX,
                y = adjustedLabelY,
                color = labelColor,
                outline = labelOutline,
                style = labelStyle
            )
        )

        add(
            ChartLabel(
                text = percentageCal,
                x = adjustedPercentageX,
                y = adjustedPercentageY,
                color = percentColor,
                outline = percentOutline,
                style = percentStyle
            )
        )

        currentStartAngle += sweepAngle
    }
}

@Composable
private fun StrokeText(
    text: String,
    color: Color,
    outline: Color,
    strokeWidth: Float,
    offset: Offset,
    style: TextStyle = LocalTextStyle.current
) {
    val density = LocalDensity.current
    val x = with(density) { offset.x.toDp() }
    val y = with(density) { offset.y.toDp() }
    val constraints = Constraints(maxWidth = 250)
    val width = with(density) { constraints.maxWidth.toDp() }
    Box(Modifier.offset(x, y).widthIn(max = width), Alignment.Center) {
        Text(
            text = text,
            color = outline,
            style = style.copy(drawStyle = Stroke(strokeWidth, 2f, StrokeCap.Round, StrokeJoin.Round)),
            overflow = TextOverflow.Ellipsis,
            maxLines = 1,
            modifier = Modifier.alpha(.75f)
        )
        Text(
            text = text,
            color = color,
            style = style,
            overflow = TextOverflow.Ellipsis,
            maxLines = 1
        )
    }
}

private data class ChartLabel(
    val text: String,
    val x: Float,
    val y: Float,
    val color: Color,
    val outline: Color,
    val style: TextStyle
)