package com.sardonicus.tobaccocellar.ui.addEditItems

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.Image
import androidx.compose.foundation.LocalIndication
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.focusable
import androidx.compose.foundation.hoverable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsDraggedAsState
import androidx.compose.foundation.interaction.collectIsHoveredAsState
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Arrangement.Absolute.spacedBy
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Grid
import androidx.compose.foundation.layout.GridTrackSize
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.columns
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.text.TextAutoSize
import androidx.compose.foundation.text.input.TextFieldLineLimits
import androidx.compose.foundation.text.input.clearText
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RichTooltip
import androidx.compose.material3.RichTooltipColors
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.material3.TooltipAnchorPosition.Companion.Above
import androidx.compose.material3.TooltipBox
import androidx.compose.material3.TooltipDefaults
import androidx.compose.material3.TooltipDefaults.rememberTooltipPositionProvider
import androidx.compose.material3.rememberTooltipState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.compositeOver
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalWindowInfo
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.res.vectorResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.LineBreak
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDirection
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.em
import androidx.compose.ui.unit.sp
import com.sardonicus.tobaccocellar.R
import com.sardonicus.tobaccocellar.data.LocalCellarApplication
import com.sardonicus.tobaccocellar.ui.AutoCompleteData
import com.sardonicus.tobaccocellar.ui.BlendTypes
import com.sardonicus.tobaccocellar.ui.blendDetails.formatDecimal
import com.sardonicus.tobaccocellar.ui.composables.AutoCompleteText
import com.sardonicus.tobaccocellar.ui.composables.CustomCheckbox
import com.sardonicus.tobaccocellar.ui.composables.CustomDropDown
import com.sardonicus.tobaccocellar.ui.composables.IncreaseDecrease
import com.sardonicus.tobaccocellar.ui.composables.RatingPopup
import com.sardonicus.tobaccocellar.ui.composables.RatingRow
import com.sardonicus.tobaccocellar.ui.theme.LocalCustomColors
import com.sardonicus.tobaccocellar.ui.utilities.autoSizeMarquee
import com.sardonicus.tobaccocellar.ui.utilities.localizationUtil.LanguageState
import com.sardonicus.tobaccocellar.ui.utilities.localizationUtil.getLocalizedContext
import com.sardonicus.tobaccocellar.ui.utilities.localizationUtil.getLocalizedType
import com.sardonicus.tobaccocellar.ui.utilities.localizationUtil.safeString
import com.sardonicus.tobaccocellar.ui.utilities.localizationUtil.stripControlCharTransform
import com.sardonicus.tobaccocellar.ui.utilities.localizationUtil.toLtr
import com.sardonicus.tobaccocellar.ui.utilities.toCleanString
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.withTimeoutOrNull
import kotlin.time.Duration.Companion.milliseconds

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DetailsEntry(
    itemDetails: ItemDetails,
    autoComplete: AutoCompleteData,
    isEditEntry: Boolean,
    onValueChange: (ItemDetails) -> Unit,
    showRatingPop: Boolean,
    onShowRatingPop: (Boolean) -> Unit,
    fieldDragged: (Boolean) -> Unit,
    tooltipVisible: (Boolean) -> Unit,
    modifier: Modifier = Modifier
) {
    Spacer(Modifier.height(20.dp))
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        val label = if (LanguageState.isRtl) 2 else 1
        val field = if (LanguageState.isRtl) 1 else 2

        Grid(
            modifier = Modifier.fillMaxWidth(),
            config = {
                if (LanguageState.isRtl) { columns(GridTrackSize.MinMax(0.dp, .98.fr), GridTrackSize.MinMax(85.dp, .02.fr)) }
                else { columns(GridTrackSize.MinMax(85.dp, .02.fr), GridTrackSize.MinMax(0.dp, .98.fr)) }
                repeat(9) { row(GridTrackSize.Auto) }
                gap(8.dp)
            },
        ) {
            Text(stringResource(R.string.brand_label_v2), Modifier.gridItem(1, label, 1, 1, Alignment.CenterStart), maxLines = 1, autoSize = TextAutoSize.StepBased(12.sp, 16.sp))
            Text(stringResource(R.string.blend_label_v2), Modifier.gridItem(2, label, 1, 1, Alignment.CenterStart), maxLines = 1, autoSize = TextAutoSize.StepBased(12.sp, 16.sp))
            Text(stringResource(R.string.type_label_v2), Modifier.gridItem(3, label, 1, 1, Alignment.CenterStart), maxLines = 1, autoSize = TextAutoSize.StepBased(12.sp, 16.sp))
            Text(stringResource(R.string.subgenre_label_v2), Modifier.gridItem(4, label, 1, 1, Alignment.CenterStart), maxLines = 1, autoSize = TextAutoSize.StepBased(12.sp, 16.sp))
            Text(stringResource(R.string.cut_label_v2), Modifier.gridItem(5, label, 1, 1, Alignment.CenterStart), maxLines = 1, autoSize = TextAutoSize.StepBased(12.sp, 16.sp))
            Text(stringResource(R.string.components_label_v2), Modifier.gridItem(6, label, 1, 1, Alignment.CenterStart), maxLines = 1, autoSize = TextAutoSize.StepBased(12.sp, 16.sp))
            Text(stringResource(R.string.flavoring_label_v2), Modifier.gridItem(7, label, 1, 1, Alignment.CenterStart), maxLines = 1, autoSize = TextAutoSize.StepBased(12.sp, 16.sp))
            Text(stringResource(R.string.no_of_tins_label_v2), Modifier.gridItem(8, label, 1, 1, Alignment.CenterStart), maxLines = 2, autoSize = TextAutoSize.StepBased(12.sp, 16.sp),
                style = LocalTextStyle.current.copy(lineBreak = LineBreak.Paragraph))
            Text(stringResource(R.string.rating_label_v2), Modifier.gridItem(9, label, 1, 1, Alignment.CenterStart), maxLines = 1, autoSize = TextAutoSize.StepBased(12.sp, 16.sp))

            val brandSource = remember { MutableInteractionSource() }
            val blendSource = remember { MutableInteractionSource() }
            val subgenreSource = remember { MutableInteractionSource() }
            val cutSource = remember { MutableInteractionSource() }
            val componentsSource = remember { MutableInteractionSource() }
            val flavoringSource = remember { MutableInteractionSource() }

            val brandDrag = brandSource.collectIsDraggedAsState()
            val blendDrag = blendSource.collectIsDraggedAsState()
            val subgenreDrag = subgenreSource.collectIsDraggedAsState()
            val cutDrag = cutSource.collectIsDraggedAsState()
            val componentsDrag = componentsSource.collectIsDraggedAsState()
            val flavoringDrag = flavoringSource.collectIsDraggedAsState()

            LaunchedEffect(Unit, Dispatchers.Default) {
                combine(
                    snapshotFlow { brandDrag.value }, snapshotFlow { blendDrag.value }, snapshotFlow { subgenreDrag.value },
                    snapshotFlow { cutDrag.value }, snapshotFlow { componentsDrag.value }, snapshotFlow { flavoringDrag.value }
                ) { it[0] || it[1] || it[2] || it[3] || it[4] || it[5] }.collectLatest { fieldDragged(it) }
            }

            AutoCompleteText(
                state = itemDetails.brand,
                inputTransformation = { stripControlCharTransform },
                allItems = autoComplete.brands,
                onOptionSelected = { onValueChange(itemDetails) },
                modifier = Modifier
                    .gridItem(1, field, 1, 1, Alignment.CenterStart)
                    .fillMaxWidth(),
                placeholder = {
                    if (isEditEntry) {
                        val text = if (itemDetails.originalItem.brand.isNotEmpty()) {
                            stringResource(R.string.parenthetical_v2, itemDetails.originalItem.brand) } else ""
                        Text(
                            text = text,
                            modifier = Modifier.alpha(0.66f),
                            fontSize = 14.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    } else {
                        Text(
                            text = stringResource(R.string.required_v2),
                            modifier = Modifier.alpha(0.66f),
                            fontSize = 14.sp,
                            lineHeight = 1.em,
                            maxLines = 1,
                            color = MaterialTheme.colorScheme.error
                        )
                    }
                },
                trailingIcon = {
                    if (itemDetails.brand.text.isNotEmpty()) {
                        Icon(
                            imageVector = ImageVector.vectorResource(id = R.drawable.clear_24),
                            contentDescription = "Clear",
                            modifier = Modifier
                                .clickable(
                                    null,
                                    LocalIndication.current
                                ) { itemDetails.brand.clearText() }
                                .alpha(0.66f)
                                .size(20.dp)
                                .focusable(false)
                        )
                    }
                },
                keyboardOptions = KeyboardOptions(
                    capitalization = KeyboardCapitalization.Sentences,
                    keyboardType = KeyboardType.Text,
                    imeAction = ImeAction.Next,
                ),
                lineLimits = TextFieldLineLimits.SingleLine,
                interactionSource = brandSource
            )

            TextField(
                state = itemDetails.blend,
                inputTransformation = { stripControlCharTransform },
                modifier = Modifier
                    .gridItem(2, field, 1, 1, Alignment.CenterStart)
                    .fillMaxWidth(),
                placeholder = {
                    if (isEditEntry) {
                        val text = if (itemDetails.originalItem.blend.isNotEmpty()) {
                            stringResource(R.string.parenthetical_v2, itemDetails.originalItem.blend) } else ""
                        Text(
                            text = text,
                            modifier = Modifier.alpha(0.66f),
                            fontSize = 14.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    } else {
                        Text(
                            text = stringResource(R.string.required_v2),
                            modifier = Modifier.alpha(0.66f),
                            fontSize = 14.sp,
                            maxLines = 1,
                            color = MaterialTheme.colorScheme.error
                        )
                    }
                },
                trailingIcon = {
                    if (itemDetails.blend.text.isNotEmpty()) {
                        Icon(
                            imageVector = ImageVector.vectorResource(id = R.drawable.clear_24),
                            contentDescription = "Clear",
                            modifier = Modifier
                                .clickable(
                                    null,
                                    LocalIndication.current
                                ) { itemDetails.blend.clearText() }
                                .alpha(0.66f)
                                .size(20.dp)
                                .focusable(false)
                        )
                    }
                },
                keyboardOptions = KeyboardOptions(
                    capitalization = KeyboardCapitalization.Sentences,
                    keyboardType = KeyboardType.Text,
                    imeAction = ImeAction.Next,
                ),
                lineLimits = TextFieldLineLimits.SingleLine,
                colors = TextFieldDefaults.colors(
                    focusedIndicatorColor = Color.Transparent,
                    unfocusedIndicatorColor = Color.Transparent,
                    disabledIndicatorColor = Color.Transparent,
                    focusedContainerColor = LocalCustomColors.current.textField,
                    unfocusedContainerColor = LocalCustomColors.current.textField,
                    disabledContainerColor = LocalCustomColors.current.textField,
                ),
                shape = MaterialTheme.shapes.extraSmall,
                interactionSource = blendSource
            )

            val context = getLocalizedContext(LocalCellarApplication.current)
            val typeMap = remember { BlendTypes.entries.filterNot { it == BlendTypes.UNASSIGNED }.associate { context.safeString(it.resId) to it.name } }

            CustomDropDown(
                selectedValue = getLocalizedType(itemDetails.type, false),
                onValueChange = { onValueChange(itemDetails.copy(type = typeMap[it] ?: "")) },
                options = listOf("") + typeMap.keys.toList(),
                modifier = Modifier
                    .gridItem(3, field, 1, 1, Alignment.CenterStart)
                    .fillMaxWidth()
            )

            AutoCompleteText(
                state = itemDetails.subGenre,
                inputTransformation = { stripControlCharTransform },
                allItems = autoComplete.subgenres,
                onOptionSelected = { onValueChange(itemDetails) },
                modifier = Modifier
                    .gridItem(4, field, 1, 1, Alignment.CenterStart)
                    .fillMaxWidth(),
                trailingIcon = {
                    if (itemDetails.subGenre.text.isNotEmpty()) {
                        Icon(
                            imageVector = ImageVector.vectorResource(id = R.drawable.clear_24),
                            contentDescription = "Clear",
                            modifier = Modifier
                                .clickable(
                                    null,
                                    LocalIndication.current
                                ) { itemDetails.subGenre.clearText() }
                                .alpha(0.66f)
                                .size(20.dp)
                                .focusable(false)
                        )
                    }
                },
                keyboardOptions = KeyboardOptions(
                    capitalization = KeyboardCapitalization.None,
                    keyboardType = KeyboardType.Text,
                    imeAction = ImeAction.Next,
                ),
                lineLimits = TextFieldLineLimits.SingleLine,
                interactionSource = subgenreSource
            )

            AutoCompleteText(
                state = itemDetails.cut,
                inputTransformation = { stripControlCharTransform },
                allItems = autoComplete.cuts,
                onOptionSelected = { onValueChange(itemDetails) },
                modifier = Modifier
                    .gridItem(5, field, 1, 1, Alignment.CenterStart)
                    .fillMaxWidth(),
                trailingIcon = {
                    if (itemDetails.cut.text.isNotEmpty()) {
                        Icon(
                            imageVector = ImageVector.vectorResource(id = R.drawable.clear_24),
                            contentDescription = "Clear",
                            modifier = Modifier
                                .clickable(
                                    null,
                                    LocalIndication.current
                                ) { itemDetails.cut.clearText() }
                                .alpha(0.66f)
                                .size(20.dp)
                                .focusable(false)
                        )
                    }
                },
                keyboardOptions = KeyboardOptions(
                    capitalization = KeyboardCapitalization.None,
                    keyboardType = KeyboardType.Text,
                    imeAction = ImeAction.Next,
                ),
                lineLimits = TextFieldLineLimits.SingleLine,
                interactionSource = cutSource
            )

            AutoCompleteText(
                state = itemDetails.componentString,
                inputTransformation = { stripControlCharTransform },
                allItems = autoComplete.components,
                componentField = true,
                onOptionSelected = { onValueChange(itemDetails) },
                modifier = Modifier
                    .gridItem(6, field, 1, 1, Alignment.CenterStart)
                    .fillMaxWidth(),
                trailingIcon = {
                    if (itemDetails.componentString.text.isNotEmpty()) {
                        Icon(
                            imageVector = ImageVector.vectorResource(id = R.drawable.clear_24),
                            contentDescription = "Clear",
                            modifier = Modifier
                                .clickable(
                                    null,
                                    LocalIndication.current
                                ) { itemDetails.componentString.clearText() }
                                .alpha(0.66f)
                                .size(20.dp)
                                .focusable(false)
                        )
                    }
                },
                keyboardOptions = KeyboardOptions(
                    capitalization = KeyboardCapitalization.None,
                    keyboardType = KeyboardType.Text,
                    imeAction = ImeAction.Next
                ),
                lineLimits = TextFieldLineLimits.SingleLine,
                placeholder = {
                    var over by remember { mutableStateOf(false) }
                    Text(
                        text = stringResource(R.string.separate_comma_v2),
                        autoSize = TextAutoSize.StepBased(11.sp, 13.sp, .1.sp),
                        lineHeight = 1.em,
                        maxLines = 1,
                        onTextLayout = { over = it.hasVisualOverflow },
                        modifier = Modifier
                            .alpha(0.66f)
                            .autoSizeMarquee(over)
                    )
                },
                interactionSource = componentsSource
            )

            AutoCompleteText(
                state = itemDetails.flavoringString,
                inputTransformation = { stripControlCharTransform },
                allItems = autoComplete.flavorings,
                componentField = true,
                onOptionSelected = { onValueChange(itemDetails) },
                modifier = Modifier
                    .gridItem(7, field, 1, 1, Alignment.CenterStart)
                    .fillMaxWidth(),
                trailingIcon = {
                    if (itemDetails.flavoringString.text.isNotEmpty()) {
                        Icon(
                            imageVector = ImageVector.vectorResource(id = R.drawable.clear_24),
                            contentDescription = "Clear",
                            modifier = Modifier
                                .clickable(
                                    null,
                                    LocalIndication.current
                                ) { itemDetails.flavoringString.clearText() }
                                .alpha(0.66f)
                                .size(20.dp)
                                .focusable(false)
                        )
                    }
                },
                keyboardOptions = KeyboardOptions(
                    capitalization = KeyboardCapitalization.None,
                    keyboardType = KeyboardType.Text,
                    imeAction = if (itemDetails.syncTins) ImeAction.Done else ImeAction.Next,
                ),
                lineLimits = TextFieldLineLimits.SingleLine,
                placeholder = {
                    var over by remember { mutableStateOf(false) }
                    Text(
                        text = stringResource(R.string.separate_comma_v2),
                        autoSize = TextAutoSize.StepBased(11.sp, 13.sp, .1.sp),
                        lineHeight = 1.em,
                        maxLines = 1,
                        onTextLayout = { over = it.hasVisualOverflow },
                        modifier = Modifier
                            .alpha(0.66f)
                            .autoSizeMarquee(over)
                    )
                },
                interactionSource = flavoringSource
            )

            Row(
                modifier = Modifier
                    .gridItem(8, field, 1, 1, Alignment.CenterStart)
                    .height(IntrinsicSize.Min),
                horizontalArrangement = Arrangement.spacedBy(0.dp, Alignment.Start),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                val pattern = remember { Regex("^(\\s*|\\d{0,2})$") }
                SideEffect(itemDetails.syncTins, Dispatchers.Default) {
                    if (itemDetails.syncTins) {
                        itemDetails.quantityString.edit { replace(0, length, itemDetails.quantity.toString()) }
                    }
                }

                TextField(
                    state = itemDetails.quantityString,
                    inputTransformation = {
                        if (!itemDetails.syncTins) {
                            stripControlCharTransform
                            if (!this.toString().matches(pattern)) { revertAllChanges() }
                        }
                    },
                    modifier = Modifier.width(54.dp),
                    enabled = !itemDetails.syncTins,
                    textStyle = LocalTextStyle.current.copy(
                        textDirection = TextDirection.Ltr,
                        textAlign = TextAlign.End
                    ),
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Number,
                        imeAction = ImeAction.Done
                    ),
                    lineLimits = TextFieldLineLimits.SingleLine,
                    colors = TextFieldDefaults.colors(
                        focusedIndicatorColor = Color.Transparent,
                        unfocusedIndicatorColor = Color.Transparent,
                        disabledIndicatorColor = Color.Transparent,
                        focusedContainerColor = LocalCustomColors.current.textField,
                        unfocusedContainerColor = LocalCustomColors.current.textField,
                        disabledContainerColor = LocalCustomColors.current.textField.copy(alpha = 0.66f),
                        disabledTextColor = LocalContentColor.current.copy(alpha = 0.66f),
                    ),
                    shape = MaterialTheme.shapes.extraSmall
                )

                // Tin field options //
                Row(
                    modifier = Modifier.fillMaxSize(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.Start),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    // Increase/Decrease Buttons //
                    IncreaseDecrease(
                        increaseClick = {
                            if (itemDetails.quantityString.toCleanString().isEmpty()) {
                                itemDetails.quantityString.edit { replace(0, length, "1") }
                                onValueChange(itemDetails.copy(quantity = 1))
                            } else {
                                val current = itemDetails.quantityString.text.toString().toInt()
                                val next = (current + 1).coerceAtMost(99)
                                itemDetails.quantityString.edit { replace(0, length, next.toString()) }
                                onValueChange(itemDetails.copy(quantity = next))
                            }
                        },
                        decreaseClick = {
                            if (itemDetails.quantityString.toCleanString().isEmpty()) {
                                itemDetails.quantityString.edit { replace(0, length, "0") }
                                onValueChange(itemDetails.copy(quantity = 0))
                            } else {
                                val current = itemDetails.quantityString.text.toString().toInt()
                                val next = (current - 1).coerceAtLeast(0)
                                itemDetails.quantityString.edit { replace(0, length, next.toString()) }
                                onValueChange(itemDetails.copy(quantity = next))
                            }
                        },
                        increaseEnabled = !itemDetails.syncTins,
                        decreaseEnabled = !itemDetails.syncTins,
                        modifier = Modifier.fillMaxHeight()
                    )

                    // Sync Tins? //
                    Row(
                        modifier = Modifier
                            .padding(start = 8.dp)
                            .fillMaxHeight(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = spacedBy(2.dp, Alignment.CenterHorizontally)
                    ) {
                        val tooltipState = rememberTooltipState(isPersistent = true)
                        val syncSource = remember { MutableInteractionSource() }
                        val hovered by syncSource.collectIsHoveredAsState()
                        val pressed by syncSource.collectIsPressedAsState()
                        val width = LocalWindowInfo.current.containerDpSize.width

                        LaunchedEffect(tooltipState.isVisible) {
                            tooltipVisible(tooltipState.isVisible)

                            if (tooltipState.isVisible) {
                                withTimeoutOrNull(30000.milliseconds) { // 30-second overall timeout, dismiss no matter what
                                    delay(5000.milliseconds) // 5 seconds minimum visibility
                                    val held = hovered || pressed // check at 5 sec if we're holding
                                    snapshotFlow { hovered || pressed }.first { !it } // wait for release
                                    if (held) { delay(250.milliseconds) } // add 1/4 second after release if was held
                                }
                                tooltipState.dismiss()
                            }
                        }

                        BackHandler(tooltipState.isVisible) { tooltipState.dismiss() }

                        TooltipBox(
                            positionProvider = rememberTooltipPositionProvider(Above, 3.dp),
                            tooltip = {
                                RichTooltip(
                                    maxWidth = width * .55f,
                                    colors = RichTooltipColors(
                                        containerColor = LocalCustomColors.current.darkNeutral,
                                        contentColor = LocalContentColor.current,
                                        titleContentColor = Color.Transparent,
                                        actionContentColor = Color.Transparent
                                    ),
                                    modifier = Modifier
                                        .border(Dp.Hairline, MaterialTheme.colorScheme.outlineVariant, TooltipDefaults.richTooltipContainerShape)
                                ) { Text(stringResource(R.string.sync_tooltip_v2)) }
                            },
                            state = tooltipState
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = spacedBy(2.dp, Alignment.CenterHorizontally),
                                modifier = Modifier
                                    .hoverable(syncSource)
                                    .clickable(syncSource, null) {
                                        onValueChange(
                                            itemDetails.copy(
                                                syncTins = !itemDetails.syncTins
                                            )
                                        )
                                    }
                            ) {
                                val coroutineScope = rememberCoroutineScope()
                                if (LanguageState.isRtl) {
                                    Box(
                                        contentAlignment = Alignment.CenterStart,
                                        modifier = Modifier
                                            .fillMaxHeight()
                                            .width(40.dp)
                                            .clickable(
                                                syncSource,
                                                null
                                            ) { coroutineScope.launch { tooltipState.show() } }
                                    ) {
                                        Image(
                                            painter = painterResource(id = R.drawable.help_outline),
                                            contentDescription = "Help",
                                            colorFilter = ColorFilter.tint(MaterialTheme.colorScheme.primary.copy(alpha = .75f).compositeOver(MaterialTheme.colorScheme.onBackground)),
                                            modifier = Modifier
                                                .size(15.dp)
                                                .offset(3.dp, (-9).dp)
                                        )
                                    }
                                    CustomCheckbox(
                                        checked = itemDetails.syncTins,
                                        onCheckedChange = { onValueChange(itemDetails.copy(syncTins = it)) },
                                        size = 34.dp,
                                        checkedIcon = R.drawable.check_box_24,
                                        interactionSource = syncSource,
                                        uncheckedIcon = R.drawable.check_box_outline_24
                                    )
                                    Text(
                                        text = stringResource(R.string.sync_q_v2).toLtr(),
                                        modifier = Modifier
                                            .offset(x = 0.dp, y = 1.dp)
                                            .widthIn(max = 40.dp),
                                        lineHeight = 1.em,
                                        autoSize = TextAutoSize.StepBased(11.sp, 14.sp),
                                        maxLines = 1
                                    )
                                } else {
                                    Text(
                                        text = stringResource(R.string.sync_q_v2),
                                        modifier = Modifier
                                            .offset(x = 0.dp, y = 1.dp)
                                            .widthIn(max = 40.dp),
                                        lineHeight = 1.em,
                                        autoSize = TextAutoSize.StepBased(11.sp, 14.sp),
                                        maxLines = 1
                                    )
                                    CustomCheckbox(
                                        checked = itemDetails.syncTins,
                                        onCheckedChange = { onValueChange(itemDetails.copy(syncTins = it)) },
                                        size = 34.dp,
                                        checkedIcon = R.drawable.check_box_24,
                                        interactionSource = syncSource,
                                        uncheckedIcon = R.drawable.check_box_outline_24
                                    )
                                    Box(
                                        contentAlignment = Alignment.CenterStart,
                                        modifier = Modifier
                                            .fillMaxHeight()
                                            .width(40.dp)
                                            .clickable(
                                                syncSource,
                                                null
                                            ) { coroutineScope.launch { tooltipState.show() } }
                                    ) {
                                        Image(
                                            painter = painterResource(id = R.drawable.help_outline),
                                            contentDescription = "Help",
                                            colorFilter = ColorFilter.tint(MaterialTheme.colorScheme.primary.copy(alpha = .75f).compositeOver(MaterialTheme.colorScheme.onBackground)),
                                            modifier = Modifier
                                                .size(15.dp)
                                                .offset((-3).dp, (-9).dp)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            Row(
                modifier = Modifier
                    .gridItem(9, field, 1, 1, Alignment.CenterStart)
                    .heightIn(min = 42.dp)
                    .clickable(null, null) { onShowRatingPop(true) },
                horizontalArrangement = Arrangement.spacedBy(2.dp, Alignment.Start),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                RatingRow(
                    rating = itemDetails.rating,
                    showEmpty = true,
                    starSize = 24.dp,
                    emptyColor = LocalContentColor.current,
                )
                if (itemDetails.rating != null) {
                    Text(
                        text = stringResource(R.string.parenthetical_v2, formatDecimal(itemDetails.rating)),
                        fontSize = 13.sp,
                        modifier = Modifier.alpha(0.75f)
                    )
                }
            }
        }

        // Favorite or Disliked? //
        Row(
            modifier = modifier
                .fillMaxWidth()
                .padding(top = 10.dp, bottom = 2.dp, start = 12.dp, end = 12.dp),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically
        ) {
            val favSource = remember { MutableInteractionSource() }
            val disSource = remember { MutableInteractionSource() }
            val favClick = { onValueChange(itemDetails.copy(favorite = !itemDetails.favorite, disliked = false)) }
            val disClick = { onValueChange(itemDetails.copy(favorite = false, disliked = !itemDetails.disliked)) }
            Row(
                modifier = Modifier.clickable(favSource, null) { favClick() },
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = stringResource(R.string.favorite_v2),
                    modifier = Modifier.offset(x = 0.dp, y = 1.dp)
                )
                CustomCheckbox(
                    checked = itemDetails.favorite,
                    onCheckedChange = { favClick() },
                    checkedIcon = R.drawable.heart_filled_24,
                    uncheckedIcon = R.drawable.heart_outline_24,
                    size = 34.dp,
                    interactionSource = favSource,
                    colors = IconButtonDefaults.iconToggleButtonColors(
                        checkedContentColor = LocalCustomColors.current.favHeart,
                    )
                )
            }
            Row(
                modifier = Modifier.clickable(disSource, null) { disClick() },
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = stringResource(R.string.disliked_v2),
                    modifier = Modifier.offset(x = 0.dp, y = 1.dp)
                )
                CustomCheckbox(
                    checked = itemDetails.disliked,
                    onCheckedChange = { disClick() },
                    checkedIcon = R.drawable.heartbroken_filled_24,
                    uncheckedIcon = R.drawable.heartbroken_outlined_24,
                    size = 34.dp,
                    interactionSource = disSource,
                    colors = IconButtonDefaults.iconToggleButtonColors(
                        checkedContentColor = LocalCustomColors.current.disHeart,
                    )
                )
            }
        }

        // Production Status //
        val prodSource = remember { MutableInteractionSource() }
        val prodClick = { onValueChange(itemDetails.copy(inProduction = !itemDetails.inProduction)) }
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 12.dp)
                .clickable(prodSource, null) { prodClick() },
            horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = stringResource(R.string.in_production_v2),
                modifier = Modifier.offset(x = 0.dp, y = 1.dp)
            )
            CustomCheckbox(
                checked = itemDetails.inProduction,
                onCheckedChange = { onValueChange(itemDetails.copy(inProduction = it)) },
                checkedIcon = R.drawable.check_box_24,
                size = 34.dp,
                interactionSource = prodSource,
                uncheckedIcon = R.drawable.check_box_outline_24
            )
        }
    }

    if (showRatingPop) {
        RatingPopup(
            currentRating = itemDetails.rating,
            onDismiss = { onShowRatingPop(false) },
            onRatingSelected = { onValueChange(itemDetails.copy(rating = it)); onShowRatingPop(false) }
        )
    }
}