package com.sardonicus.tobaccocellar.ui.plaintext

import android.content.ClipData
import android.content.Context
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandHorizontally
import androidx.compose.animation.shrinkHorizontally
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.requiredSize
import androidx.compose.foundation.layout.requiredWidth
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.sizeIn
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.TextAutoSize.Companion.StepBased
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.LocalRippleConfiguration
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.compositeOver
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.LayoutCoordinates
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInParent
import androidx.compose.ui.layout.positionOnScreen
import androidx.compose.ui.platform.ClipEntry
import androidx.compose.ui.platform.LocalClipboard
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalWindowInfo
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.DpOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.em
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.PopupProperties
import com.sardonicus.tobaccocellar.R
import com.sardonicus.tobaccocellar.ui.FilterViewModel
import com.sardonicus.tobaccocellar.ui.composables.CustomDropdownItem
import com.sardonicus.tobaccocellar.ui.composables.TightText
import com.sardonicus.tobaccocellar.ui.theme.LocalCustomColors
import com.sardonicus.tobaccocellar.ui.utilities.localizationUtil.LanguageState
import com.sardonicus.tobaccocellar.ui.utilities.localizationUtil.rtlIsolate
import kotlinx.coroutines.launch

@Composable
fun PlaintextActionRow(
    viewModel: PlaintextViewModel,
    filterViewModel: FilterViewModel,
    actionRowBounds: (LayoutCoordinates) -> Unit,
    otherBounds: (LayoutCoordinates) -> Unit,
    expanded: Boolean,
    toggleActionRow: () -> Unit,
    showPrintDialog: () -> Unit,
    plainList: String,
    context: Context,
    modifier: Modifier = Modifier
) {
    val coroutineScope = rememberCoroutineScope()
    val clipboard = LocalClipboard.current

    val buttonAlpha = animateFloatAsState(if (expanded) 1f else .5f, tween(300))
    val buttonColor = animateColorAsState(if (expanded) LocalCustomColors.current.homeHeaderBg
        else LocalCustomColors.current.whiteBlack)
    val borderColor = animateColorAsState(if (expanded) MaterialTheme.colorScheme.secondaryContainer.copy(alpha = .5f)
        else MaterialTheme.colorScheme.outlineVariant.copy(alpha = .5f))
    val backgroundAlpha = animateFloatAsState(if (expanded) 1f else 0f, tween(250))
    val iconRotation = animateFloatAsState(if (expanded) 180f else -0f, tween(450))

    SideEffect(plainList) { if (plainList.isBlank() && expanded) { toggleActionRow() } }

    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = modifier
            .background(
                LocalCustomColors.current.homeHeaderBg.copy(alpha = backgroundAlpha.value),
                RoundedCornerShape(8.dp)
            )
            .border(1.dp, borderColor.value, RoundedCornerShape(8.dp))
            .padding(end = if (expanded) 8.dp else 0.dp)
    ) {
        CompositionLocalProvider(LocalRippleConfiguration provides null) {
            IconButton(
                onClick = toggleActionRow,
                shape = RoundedCornerShape(25),
                enabled = plainList.isNotBlank(),
                modifier = Modifier
                    .size(40.dp)
                    .graphicsLayer { alpha = buttonAlpha.value }
                    .onGloballyPositioned { actionRowBounds(it) },
                colors = IconButtonDefaults.iconButtonColors(
                    contentColor = MaterialTheme.colorScheme.onBackground,
                    containerColor = buttonColor.value
                )
            ) {
                Icon(
                    painter = painterResource(R.drawable.arrow_left),
                    contentDescription = if (expanded) "Hide Action Row" else "Show Action Row",
                    modifier = Modifier.graphicsLayer { rotationZ = iconRotation.value },
                )
            }
        }

        AnimatedVisibility(
            visible = expanded,
            enter = expandHorizontally(tween(300), Alignment.Start),
            exit = shrinkHorizontally(tween(300), Alignment.Start)
        ) {
            Row(
                modifier = Modifier.onGloballyPositioned { otherBounds(it) },
                horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Open filter sheet
                Box(contentAlignment = Alignment.Center) {
                    val filteringApplied by filterViewModel.isFilterApplied.collectAsState()
                    val borderColor =
                        if (filteringApplied) MaterialTheme.colorScheme.primary else Color.Transparent
                    val indicatorColor =
                        if (filteringApplied) LocalCustomColors.current.indicatorCircle else Color.Transparent

                    IconButton(
                        onClick = filterViewModel::openBottomSheet,
                        colors = IconButtonDefaults.iconButtonColors(
                            contentColor = MaterialTheme.colorScheme.primary,
                            disabledContentColor = LocalContentColor.current.copy(alpha = 0.38f)
                        ),
                        modifier = Modifier.size(40.dp)
                    ) { Icon(painterResource(id = R.drawable.filter_24), "Filter") }
                    Box(
                        modifier = Modifier
                            .align(Alignment.CenterEnd)
                            .size(7.dp)
                            .offset((-5).dp, (-9).dp)
                            .clip(CircleShape)
                            .border(0.5.dp, borderColor, CircleShape)
                            .background(indicatorColor)
                    )
                }

                // Sorting
                SortingButton(viewModel)

                val copied = stringResource(R.string.copied_clipboard_v2)
                // Copy
                IconButton(
                    onClick = {
                        coroutineScope.launch {
                            clipboard.setClipEntry(ClipEntry(ClipData.newPlainText("Plaintext", plainList)))
                            Toast.makeText(context, copied, Toast.LENGTH_SHORT).show()
                        }
                    },
                    enabled = plainList.isNotBlank(),
                    colors = IconButtonDefaults.iconButtonColors(
                        contentColor = MaterialTheme.colorScheme.primary,
                        disabledContentColor = LocalContentColor.current.copy(alpha = 0.38f)
                    ),
                    modifier = Modifier.size(40.dp),
                ) {
                    Icon(
                        painter = painterResource(id = R.drawable.copy_icon),
                        contentDescription = "Copy all",
                        modifier = Modifier.padding(0.dp)
                    )
                }

                // Print
                IconButton(
                    onClick = { showPrintDialog() },
                    enabled = plainList.isNotBlank(),
                    colors = IconButtonDefaults.iconButtonColors(
                        contentColor = MaterialTheme.colorScheme.primary,
                        disabledContentColor = LocalContentColor.current.copy(alpha = 0.38f)
                    ),
                    modifier = Modifier.size(40.dp)
                ) {
                    Icon(
                        painter = painterResource(id = R.drawable.print_icon),
                        contentDescription = "Print",
                        modifier = Modifier.padding(0.dp),
                    )
                }
            }
        }
    }
}


@Composable
private fun SortingButton(
    viewModel: PlaintextViewModel,
    modifier: Modifier = Modifier
) {
    val sortState by viewModel.sortState.collectAsState()
    val sortOptions by viewModel.sortOptions.collectAsState()
    val sortMenuState by viewModel.sortMenuState.collectAsState()

    var mainMenu by remember { mutableStateOf(false) }
    var subMenu by remember { mutableStateOf(false) }

    val density = LocalDensity.current
    val screenWidth = with(density) { LocalWindowInfo.current.containerSize.width.toDp() }
    val screenHeight = with(density) { LocalWindowInfo.current.containerSize.height.toDp() }

    var anchorX by remember { mutableStateOf(0.dp) }
    var anchorY by remember { mutableStateOf(0.dp) }
    var mainX by remember { mutableStateOf(0.dp) }
    var mainY by remember { mutableStateOf(0.dp) }
    var mainWidth by remember { mutableStateOf(0.dp) }
    val yPositions = remember { mutableStateMapOf<PlaintextSortOption, Dp>() }
    // globallyPositioned measures to the top-left corner from top-left screen edge regardless of LTR/RTL layout
    // side-space is to the actual right on LTR, actual left on RTL
    val sideSpace = if (LanguageState.isRtl) (mainX) * .95f else (screenWidth - (mainX + mainWidth)) * .95f

    BackHandler(mainMenu) { if (mainMenu) { mainMenu = false; subMenu = false } }

    Box(
        modifier = modifier.onGloballyPositioned {
            anchorX = with(density) { it.positionOnScreen().x.toDp() }
            anchorY = with(density) { it.positionOnScreen().y.toDp() }
        }
    ) {
        val alteredAlpha = if (LocalCustomColors.current.isLightTheme) .5f else .15f
        val alteredColor = LocalCustomColors.current.listMenuScrim.copy(alpha = alteredAlpha).compositeOver(LocalCustomColors.current.textField)

        IconButton(
            onClick = {
                mainMenu = !mainMenu
                if (sortOptions.subOptions.containsKey(sortMenuState.mainSelection)) subMenu = true
            },
            enabled = viewModel.sortEnabled.collectAsState().value,
            colors = IconButtonDefaults.iconButtonColors(
                contentColor = MaterialTheme.colorScheme.primary,
                disabledContentColor = LocalContentColor.current.copy(alpha = 0.38f)
            ),
            modifier = Modifier.size(40.dp)
        ) { Icon(painterResource(id = R.drawable.sort_bars), "Sorting") }

        // Main options
        DropdownMenu(
            expanded = mainMenu,
            onDismissRequest = { mainMenu = false; subMenu = false },
            modifier = Modifier
                .heightIn(max = screenHeight * .5f)
                .onGloballyPositioned {
                    mainWidth = with(density) { it.size.width.toDp() }
                    mainX = with(density) { it.positionOnScreen().x.toDp() }
                    mainY = with(density) { it.positionOnScreen().y.toDp() }
                },
            containerColor = if (subMenu) alteredColor else LocalCustomColors.current.textField,
            shadowElevation = 6.dp
        ) {
            sortOptions.mainOptions.forEach { option ->
                val hasSubOptions = sortOptions.subOptions.containsKey(option)

                if (sortOptions.mainOptions.contains(PlaintextSortOption.TIN_DEFAULT)
                    && option == PlaintextSortOption.DEFAULT) {
                    HorizontalDivider(Modifier.padding(start = 10.dp, end = 24.dp))
                }
                CustomDropdownItem (
                    text = {
                         Row(Modifier.widthIn(max = 115.dp), Arrangement.Start, Alignment.CenterVertically) {
                             TightText(
                                 text = stringResource(option.resId),
                                 modifier = Modifier
                                     .sizeIn(maxWidth = 93.dp, maxHeight = 36.dp)
                                     .padding(end = 2.dp),
                                 color = LocalContentColor.current.copy(alpha = if (subMenu) 0.85f else 1.0f),
                                 autoSize = StepBased(9.sp, 14.sp),
                                 maxLines = 2,
                                 overflow = TextOverflow.Clip
                             )
                            if (sortState.mainSort == option) {
                                Image(
                                    painter = painterResource(id = sortState.icon),
                                    contentDescription = null,
                                    modifier = Modifier.requiredSize(20.dp),
                                    colorFilter = ColorFilter.tint(LocalContentColor.current)
                                )
                            } else if (hasSubOptions) {
                                Image(
                                    painter = painterResource(R.drawable.arrow_right),
                                    contentDescription = null,
                                    modifier = Modifier.requiredSize(20.dp),
                                    colorFilter = ColorFilter
                                        .tint(LocalContentColor.current.copy(alpha = 0.5f))
                                )
                            } else { Spacer(Modifier.requiredWidth(20.dp)) }
                        }
                    },
                    onClick = {
                        val isNew = sortMenuState.mainSelection != option
                        viewModel.updateSorting(mainOption = option)
                        subMenu = hasSubOptions && (isNew || !subMenu)
                    },
                    modifier = Modifier
                        .onGloballyPositioned {
                            yPositions[option] = with(density) { it.positionInParent().y.toDp() }
                        }
                        .height(48.dp)
                        .background(
                            color = if (sortMenuState.mainSelection == option && subMenu)
                                LocalCustomColors.current.textField else Color.Transparent
                        )
                )
            }
        }

        // Sub sorting menu
        var subWidth by remember { mutableStateOf(100.dp) }
        val ltrXOffset = if (subWidth > sideSpace) (mainX - anchorX) - subWidth else (mainX - anchorX) + mainWidth
        val rtlXOffset = if (subWidth > sideSpace) -(subWidth) else mainWidth
        val xOffset = if (LanguageState.isRtl) rtlXOffset else ltrXOffset
        val yOffset = (mainY - anchorY) + (yPositions[sortMenuState.mainSelection] ?: 0.dp)

        if (subMenu) {
            DropdownMenu(
                expanded = true,
                onDismissRequest = { },
                containerColor = LocalCustomColors.current.textField,
                properties = PopupProperties(focusable = false, clippingEnabled = false),
                offset = DpOffset(xOffset, yOffset),
                modifier = Modifier
                    .heightIn(max = screenHeight * .45f)
                    .onGloballyPositioned { subWidth = with(density) { it.size.width.toDp() } },
                shadowElevation = 6.dp
            ) {
                Text(
                    text = stringResource(R.string.sub_sorting_v2).rtlIsolate(),
                    autoSize = StepBased(12.sp, 14.sp),
                    lineHeight = 1.em,
                    maxLines = 1,
                    letterSpacing = 0.1.sp,
                    fontWeight = FontWeight.Medium,
                    color = LocalContentColor.current.copy(alpha = 0.75f),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 12.dp, top = 6.dp, bottom = 2.dp)
                )

                sortOptions.subOptions[sortMenuState.mainSelection]?.forEach { subOption ->
                    if (sortOptions.subOptions[sortMenuState.mainSelection]?.contains(PlaintextSortOption.TIN_DEFAULT) == true
                        && subOption == PlaintextSortOption.DEFAULT) {
                        HorizontalDivider(Modifier.padding(start = 12.dp, end = 24.dp))
                    }
                    CustomDropdownItem(
                        text = {
                            Row(Modifier.widthIn(max = 115.dp), Arrangement.Start, Alignment.CenterVertically) {
                                TightText(
                                    text = stringResource(subOption.resId),
                                    modifier = Modifier
                                        .sizeIn(maxWidth = 101.dp, maxHeight = 36.dp)
                                        .padding(end = 8.dp),
                                    autoSize = StepBased(9.sp, 14.sp),
                                    maxLines = 2,
                                    overflow = TextOverflow.Clip
                                )
                                Box(
                                    modifier = Modifier
                                        .size(6.dp)
                                        .clip(CircleShape)
                                        .background(
                                            if (sortMenuState.subSelection == subOption)
                                                LocalContentColor.current else Color.Transparent
                                        )
                                )
                            }
                        },
                        onClick = { viewModel.updateSorting(subOption = subOption) },
                        modifier = Modifier.height(48.dp)
                    )
                }
            }
        }
    }
}