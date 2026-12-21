@file:Suppress("SameParameterValue")

package com.sardonicus.tobaccocellar

import android.app.Activity
import android.content.Intent
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.LocalIndication
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.indication
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.displayCutout
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.requiredSize
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.style.ExperimentalFoundationStyleApi
import androidx.compose.foundation.style.graphicsLayer
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.text.TextAutoSize
import androidx.compose.foundation.text.input.TextFieldLineLimits
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.BottomAppBar
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.LocalRippleConfiguration
import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.TopAppBarScrollBehavior
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.Stable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDirection
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntRect
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.em
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Popup
import androidx.compose.ui.window.PopupPositionProvider
import androidx.navigation3.runtime.NavKey
import com.sardonicus.tobaccocellar.data.LocalCellarApplication
import com.sardonicus.tobaccocellar.ui.BottomSheetState
import com.sardonicus.tobaccocellar.ui.FilterViewModel
import com.sardonicus.tobaccocellar.ui.composables.CustomDropDown
import com.sardonicus.tobaccocellar.ui.composables.GlowBox
import com.sardonicus.tobaccocellar.ui.composables.GlowColor
import com.sardonicus.tobaccocellar.ui.composables.GlowSize
import com.sardonicus.tobaccocellar.ui.filtering.FilterSheet
import com.sardonicus.tobaccocellar.ui.navigation.AboutDestination
import com.sardonicus.tobaccocellar.ui.navigation.CellarNavigation
import com.sardonicus.tobaccocellar.ui.navigation.DatesDestination
import com.sardonicus.tobaccocellar.ui.navigation.HomeDestination
import com.sardonicus.tobaccocellar.ui.navigation.NavigationState
import com.sardonicus.tobaccocellar.ui.navigation.Navigator
import com.sardonicus.tobaccocellar.ui.navigation.StatsDestination
import com.sardonicus.tobaccocellar.ui.navigation.rememberNavigationState
import com.sardonicus.tobaccocellar.ui.theme.LocalCustomColors
import com.sardonicus.tobaccocellar.ui.theme.onPrimaryLight
import com.sardonicus.tobaccocellar.ui.utilities.DeviceCorners
import com.sardonicus.tobaccocellar.ui.utilities.ExportCsvHandler
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch

@Composable
fun CellarApp(
    twoPaneAllowed: Boolean,
    twoColumnTabs: Boolean,
    navigationState: NavigationState = rememberNavigationState(
        startRoute = HomeDestination,
        topLevelRoutes = setOf(HomeDestination, StatsDestination, DatesDestination, AboutDestination),
        twoPaneAllowed = twoPaneAllowed
    ),
    navigator: Navigator = remember(navigationState, twoPaneAllowed) { Navigator(navigationState, twoPaneAllowed) },
    filterViewModel: FilterViewModel = LocalCellarApplication.current.filterViewModel,
) {
    CellarNavigation(navigator, navigationState, twoPaneAllowed, twoColumnTabs,
        filterViewModel)

    FilterSheet(filterViewModel, twoPaneAllowed)
}

/** App bars **/
@Composable
fun CellarTopAppBar(
    title: String,
    canNavigateBack: Boolean,
    modifier: Modifier = Modifier,
    showMenu: Boolean = false,
    currentDestination: NavKey? = null,
    navigateUp: () -> Unit = {},
    navigateToBulkEdit: () -> Unit = {},
    navigateToCsvImport: () -> Unit = {},
    navigateToPlaintext: () -> Unit = {},
    navigateToHelp: () -> Unit = {},
    navigateToAbout: () -> Unit = {},
    navigateToSettings: () -> Unit = {},
    exportCsvHandler: ExportCsvHandler? = null,
    scrollBehavior: TopAppBarScrollBehavior? = null,
    overrideBack: Boolean = false,
    filterViewModel: FilterViewModel = LocalCellarApplication.current.filterViewModel
) {
    val exportCsvPopup by filterViewModel.exportCsvPopup.collectAsState()
    val coroutineScope = rememberCoroutineScope()

    val exportCsvLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == Activity.RESULT_OK) {
            val uri = result.data?.data
            val data = filterViewModel.exportCsvState.value
            exportCsvHandler?.onExportCsvClick(uri, data.allItems, data.exportRating)
        }
    }
    val exportAsTinsLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == Activity.RESULT_OK) {
            val uri = result.data?.data
            val data = filterViewModel.exportCsvState.value
            exportCsvHandler?.onTinsExportCsvClick(uri, data.allItems, data.exportRating)
        }
    }
    val exportCsvIntent = remember {
        Intent(Intent.ACTION_CREATE_DOCUMENT).apply {
            addCategory(Intent.CATEGORY_OPENABLE)
            type = "text/csv"
            putExtra(Intent.EXTRA_TITLE, "tobacco_cellar.csv")
        }
    }
    val exportAsTinsIntent = remember {
        Intent(Intent.ACTION_CREATE_DOCUMENT).apply {
            addCategory(Intent.CATEGORY_OPENABLE)
            type = "text/csv"
            putExtra(Intent.EXTRA_TITLE, "tobacco_cellar_as_tins.csv")
        }
    }

    val onConfirmExport: (String, String) -> Unit = remember(exportCsvLauncher, exportAsTinsLauncher) {
        { max, rounding ->
            coroutineScope.launch {
                filterViewModel.saveExportRating(max, rounding)

                when (filterViewModel.exportType.value) {
                    ExportType.ITEMS -> exportCsvLauncher.launch(exportCsvIntent)
                    ExportType.TINS -> exportAsTinsLauncher.launch(exportAsTinsIntent)
                    null -> {}
                }

                filterViewModel.showExportCsv(false)
            }
        }
    }

    val density = LocalDensity.current
    val direction = LocalLayoutDirection.current
    val isTwoPane by filterViewModel.twoPaneState.collectAsState()
    val default = TopAppBarDefaults.windowInsets
    val atEdge = WindowInsets.safeDrawing.asPaddingValues().calculateTopPadding() <= 0.dp
    val extraLeft = with(density) { (DeviceCorners.topLeft * .85f).toPx() }.toInt()
    val extraRight = with(density) { (DeviceCorners.topRight * .85f).toPx() }.toInt()
    val left = if (atEdge) maxOf(default.getLeft(density, direction), extraLeft) else default.getLeft(density, direction)
    val right = if (atEdge && !isTwoPane) maxOf(default.getRight(density, direction), extraRight) else default.getRight(density, direction)
    val insets = WindowInsets(left, default.getTop(density), right, default.getBottom(density))

    TopAppBar(
        title = { Text(title) },
        modifier = modifier,
        windowInsets = insets,
        navigationIcon = {
            if (canNavigateBack) {
                val icon = if (overrideBack) painterResource(id = R.drawable.arrow_forward) else painterResource(id = R.drawable.arrow_back)
                IconButton(onClick = navigateUp) { Icon(icon, null) }
            }
        },
        actions = {
            if (showMenu) {
                Box {
                    IconButton(filterViewModel::toggleMenu, Modifier.size(36.dp)) {
                        Icon(painterResource(R.drawable.more_vert), null, Modifier.size(24.dp)) }
                    TopBarMenu(
                        filterViewModel = filterViewModel,
                        currentDestination = currentDestination,
                        navigateToBulkEdit = navigateToBulkEdit,
                        navigateToCsvImport = navigateToCsvImport,
                        navigateToPlaintext = navigateToPlaintext,
                        navigateToHelp = navigateToHelp,
                        navigateToAbout = navigateToAbout,
                        navigateToSettings = navigateToSettings,
                        exportCsvHandler = exportCsvHandler
                    )
                }
            }
        },
        expandedHeight = 56.dp,
        colors = TopAppBarDefaults.topAppBarColors(
            containerColor = LocalCustomColors.current.appBarContainer,
            scrolledContainerColor = LocalCustomColors.current.appBarContainer,
            navigationIconContentColor = onPrimaryLight,
            actionIconContentColor = onPrimaryLight,
            titleContentColor = onPrimaryLight,
        ),
        scrollBehavior = scrollBehavior,
    )

    if (exportCsvPopup) {
        ExportCsvDialog(onConfirmExport, filterViewModel) { filterViewModel.showExportCsv(false) }
    }
}

@Composable
fun TopBarMenu(
    filterViewModel: FilterViewModel,
    modifier: Modifier = Modifier,
    currentDestination: NavKey? = null,
    navigateToBulkEdit: () -> Unit = {},
    navigateToCsvImport: () -> Unit = {},
    navigateToPlaintext: () -> Unit = {},
    navigateToHelp: () -> Unit = {},
    navigateToAbout: () -> Unit = {},
    navigateToSettings: () -> Unit = {},
    exportCsvHandler: ExportCsvHandler? = null,
) {
    val menuState by filterViewModel.topAppBarMenuState.collectAsState()
    val isTwoPane by filterViewModel.twoPaneState.collectAsState()

    DropdownMenu(
        expanded = menuState.menuExpanded,
        onDismissRequest = { filterViewModel.showMenu(false) },
        modifier = modifier,
        containerColor = LocalCustomColors.current.textField,
        shadowElevation = 6.dp
    ) {
        when (menuState.topMenuState) {
            TopMenuState.MAIN -> {
                DropdownMenuItem(
                    text = { Text(stringResource(R.string.batch_edit_title_v2)) },
                    onClick = { filterViewModel.showMenu(false); navigateToBulkEdit() },
                    enabled = currentDestination == HomeDestination
                )
                DropdownMenuItem(
                    text = { Text(stringResource(R.string.import_csv_v2)) },
                    onClick = { filterViewModel.showMenu(false); navigateToCsvImport() },
                    enabled = currentDestination == HomeDestination
                )
                DropdownMenuItem(
                    text = {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(stringResource(R.string.export_csv_v2))
                            Icon(
                                painterResource(R.drawable.arrow_right), "Export Options",
                                Modifier.size(20.dp), LocalContentColor.current.copy(alpha = 0.75f))
                        }
                    },
                    onClick = { filterViewModel.changeMenuState(TopMenuState.EXPORT_CSV) },
                    enabled = currentDestination == HomeDestination && exportCsvHandler != null,
                    contentPadding = PaddingValues(12.dp, 0.dp)
                )
                DropdownMenuItem(
                    text = { Text(stringResource(R.string.plaintext_v2)) },
                    onClick = { filterViewModel.showMenu(false); navigateToPlaintext() },
                    enabled = currentDestination == HomeDestination
                )
                DropdownMenuItem(
                    text = { Text(stringResource(R.string.help_faq_v2)) },
                    onClick = { filterViewModel.showMenu(false); navigateToHelp() },
                )
                DropdownMenuItem(
                    text = { Text(if (isTwoPane) stringResource(R.string.about_settings_v2) else stringResource(R.string.about_title_v2)) },
                    onClick = { filterViewModel.showMenu(false); navigateToAbout() },
                )
                if (!isTwoPane) {
                    DropdownMenuItem(
                        text = { Text(stringResource(R.string.settings_title_v2)) },
                        onClick = { filterViewModel.showMenu(false); navigateToSettings() },
                    )
                }
            }
            TopMenuState.EXPORT_CSV -> {
                DropdownMenuItem(
                    text = {
                        Icon(
                            painterResource(R.drawable.arrow_left), "Back",
                            Modifier.size(20.dp), LocalContentColor.current.copy(alpha = 0.75f)
                        )
                    },
                    onClick = { filterViewModel.changeMenuState(TopMenuState.MAIN) }
                )
                DropdownMenuItem(
                    text = { Text(stringResource(R.string.normal_v2)) },
                    onClick = {
                        filterViewModel.changeExportType(ExportType.ITEMS)
                        filterViewModel.showExportCsv(true)
                        filterViewModel.showMenu(false)
                    },
                    enabled = currentDestination == HomeDestination && exportCsvHandler != null,
                    contentPadding = PaddingValues(12.dp, 0.dp)
                )
                DropdownMenuItem(
                    text = { Text(stringResource(R.string.as_tins_v2)) },
                    onClick = {
                        filterViewModel.showMenu(false)
                        filterViewModel.changeExportType(ExportType.TINS)
                        filterViewModel.showExportCsv(true)
                    },
                    enabled = currentDestination == HomeDestination && exportCsvHandler != null,
                    contentPadding = PaddingValues(12.dp, 0.dp)
                )
            }
        }
    }
}

@Composable
fun ExportCsvDialog(
    confirm: (String, String) -> Unit,
    filterViewModel: FilterViewModel,
    showExportCsv: () -> Unit,
) {
    val dialogState by filterViewModel.exportCsvState.collectAsState()
    val allowedMax = remember { Regex("^(\\s*|\\d{0,3})$") }

    AlertDialog(
        onDismissRequest = { showExportCsv() },
        title = {
            Text(
                text = stringResource(R.string.export_csv_options_v2),
                maxLines = 1,
                lineHeight = 1.em,
                autoSize = TextAutoSize.StepBased(18.sp, 24.sp)
            )
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .wrapContentHeight()
            ) {
                // Items option //
                Text(stringResource(R.string.export_csv_dialog_v2), Modifier.padding(bottom = 8.dp))
                SingleChoiceSegmentedButtonRow(
                    modifier = Modifier
                        .align(Alignment.CenterHorizontally)
                        .padding(bottom = 16.dp)
                ) {
                    listOf(stringResource(R.string.all_v2), stringResource(R.string.filtered_v2)).forEachIndexed { index, label ->
                        SegmentedButton(
                            selected = index == dialogState.selectedIndex,
                            onClick = { filterViewModel.selectAll(index == 0) },
                            shape = SegmentedButtonDefaults.itemShape(index = index, count = 2),
                            contentPadding = PaddingValues(8.dp, 4.dp),
                            icon = { },
                            label = {
                                Text(
                                    label,
                                    maxLines = 1,
                                    autoSize = TextAutoSize.StepBased(12.sp, 14.sp)
                                )
                            }
                        )
                    }
                }

                // Export Rating options //
                Column(
                    modifier = Modifier
                        .width(IntrinsicSize.Min)
                        .align(Alignment.CenterHorizontally),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(4.dp, Alignment.Top)
                ) {
                    val maxState = rememberTextFieldState(dialogState.exportRatingString.first)
                    LaunchedEffect(maxState) {
                        snapshotFlow { maxState.text.toString() }.collectLatest {
                            filterViewModel.updateExportRating(it, dialogState.exportRatingString.second)
                        }
                    }

                    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = stringResource(R.string.max_rating_label_v2),
                            modifier = Modifier
                                .width(95.dp)
                                .padding(end = 8.dp),
                            fontWeight = FontWeight.Normal,
                            autoSize = TextAutoSize.StepBased(13.sp, 15.sp),
                            maxLines = 2
                        )
                        TextField(
                            state = maxState,
                            inputTransformation = {
                                if (!this.toString().matches(allowedMax)) { revertAllChanges() }
                            },
                            keyboardOptions = KeyboardOptions(
                                keyboardType = KeyboardType.Number,
                                imeAction = ImeAction.Done
                            ),
                            textStyle = LocalTextStyle.current.copy(
                                textDirection = TextDirection.Ltr,
                                textAlign = TextAlign.End
                            ),
                            lineLimits = TextFieldLineLimits.SingleLine,
                            modifier = Modifier.width(80.dp),
                            shape = MaterialTheme.shapes.extraSmall,
                            colors = TextFieldDefaults.colors(
                                focusedIndicatorColor = Color.Transparent,
                                unfocusedIndicatorColor = Color.Transparent,
                                disabledIndicatorColor = Color.Transparent,
                                focusedContainerColor = LocalCustomColors.current.textField,
                                unfocusedContainerColor = LocalCustomColors.current.textField,
                                disabledContainerColor = LocalCustomColors.current.textField,
                                cursorColor = MaterialTheme.colorScheme.primary,
                            ),
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Start
                    ) {
                        Text(
                            text = stringResource(R.string.decimal_places_v2),
                            modifier = Modifier
                                .width(95.dp)
                                .padding(end = 8.dp),
                            fontWeight = FontWeight.Normal,
                            autoSize = TextAutoSize.StepBased(13.sp, 15.sp),
                            maxLines = 2
                        )
                        CustomDropDown(
                            selectedValue = dialogState.exportRatingString.second,
                            onValueChange = {
                                filterViewModel.updateExportRating(dialogState.exportRatingString.first, it)
                            },
                            textStyle = LocalTextStyle.current.copy(
                                textDirection = TextDirection.Ltr,
                                textAlign = TextAlign.End
                            ),
                            options = listOf("0", "1", "2"),
                            modifier = Modifier.width(80.dp)
                        )
                    }
                }
            }
        },
        modifier = Modifier,
        containerColor = MaterialTheme.colorScheme.background,
        textContentColor = MaterialTheme.colorScheme.onBackground,
        shape = MaterialTheme.shapes.large,
        dismissButton = {
            TextButton({ showExportCsv() }) { Text(stringResource(R.string.cancel_v2)) }
        },
        confirmButton = {
            TextButton(
                { confirm(dialogState.exportRatingString.first, dialogState.exportRatingString.second) }
            ) { Text(stringResource(R.string.confirm_v2)) }
        }
    )
}

enum class TopMenuState { MAIN, EXPORT_CSV }
enum class ExportType { ITEMS, TINS }


@OptIn(ExperimentalFoundationStyleApi::class)
@Composable
fun CellarBottomAppBar(
    currentDestination: NavKey?,
    modifier: Modifier = Modifier,
    navigateToHome: () -> Unit = {},
    navigateToStats: () -> Unit = {},
    navigateToAddEntry: () -> Unit = {},
    navigateToBulkAdd: () -> Unit = {},
    navigateToDates: () -> Unit = {},
    filterViewModel: FilterViewModel = LocalCellarApplication.current.filterViewModel,
) {
    val isTwoPane by filterViewModel.twoPaneState.collectAsState()
    val sheetState by filterViewModel.bottomSheetState.collectAsState()
    val filteringApplied by filterViewModel.isFilterApplied.collectAsState()
    val searchPerformed by filterViewModel.searchPerformed.collectAsState()
    val datesExist by filterViewModel.datesExist.collectAsState()
    val databaseEmpty by filterViewModel.emptyDatabase.collectAsState()
    val tinsReady by filterViewModel.tinsReady.collectAsState()
    var clickToAdd by remember { mutableStateOf(false) }
    SideEffect(currentDestination) { clickToAdd = false }

    val navIcon = LocalCustomColors.current.navIcon
    val indicatorCircle = LocalCustomColors.current.indicatorCircle
    val indicatorBorderCorrection = LocalCustomColors.current.indicatorBorderCorrection

    val density = LocalDensity.current
    val direction = LocalLayoutDirection.current
    val default = WindowInsets.displayCutout
//    val navigationBars = WindowInsets.navigationBars.getBottom(density)
    val atEdge = (WindowInsets.safeDrawing.asPaddingValues().calculateBottomPadding()) <= 0.dp
    val extraLeft = with(density) { (DeviceCorners.bottomLeft * .85f).toPx() }.toInt()
    val extraRight = with(density) { (DeviceCorners.bottomRight * .85f).toPx() }.toInt()
    val left = if (atEdge) maxOf(default.getLeft(density, direction), extraLeft) else default.getLeft(density, direction)
    val right = if (atEdge && !isTwoPane) maxOf(default.getRight(density, direction), extraRight) else default.getRight(density, direction)
    val insets = WindowInsets(left, default.getTop(density), right, default.getBottom(density))

    BottomAppBar(
        modifier = modifier
            .fillMaxWidth()
            .height(52.dp),
        contentPadding = PaddingValues(0.dp),
        containerColor = LocalCustomColors.current.appBarContainer,
        contentColor = LocalCustomColors.current.navIcon,
        windowInsets = insets // WindowInsets.displayCutout
    ) {
        GlowBox(GlowColor(Color.White.copy(alpha = 0.07f)), GlowSize(top = 2.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                // Home
                BottomBarButton(
                    title = { stringResource(R.string.home_title_v2) },
                    icon = { R.drawable.table_view_old },
                    onClick = { filterViewModel.getPositionTrigger(); navigateToHome() },
                    color = { if (currentDestination == HomeDestination && !clickToAdd) onPrimaryLight else navIcon },
                    modifier = Modifier.weight(1f)
                )

                // Stats
                BottomBarButton(
                    title = { stringResource(R.string.stats_title_v2) },
                    icon = { R.drawable.bar_chart },
                    onClick = { filterViewModel.getPositionTrigger(); navigateToStats() },
                    enabled = { !databaseEmpty },
                    color = {
                        if (currentDestination == StatsDestination && !clickToAdd) onPrimaryLight
                        else if (databaseEmpty) navIcon.copy(alpha = 0.5f)
                        else navIcon
                    },
                    modifier = Modifier.weight(1f)
                )

                // 3. Dates
                BottomBarButton(
                    title = { stringResource(R.string.dates_title_v2) },
                    icon = { R.drawable.calendar_month },
                    onClick = { filterViewModel.getPositionTrigger(); navigateToDates() },
                    enabled = { datesExist },
                    showIndicator = { tinsReady },
                    indicatorColor = { if (tinsReady) indicatorCircle else Color.Transparent },
                    borderColor =  {
                        if (tinsReady) {
                            if (currentDestination == DatesDestination && !clickToAdd) onPrimaryLight
                            else navIcon
                        }
                        else Color.Transparent
                    },
                    color = {
                        if (currentDestination == DatesDestination && !clickToAdd) onPrimaryLight
                        else if (datesExist) navIcon
                        else navIcon.copy(alpha = 0.5f)
                    },
                    modifier = Modifier.weight(1f)
                )

                // 4. Filtering
                if (!isTwoPane) {
                    val filterEnabled = remember(currentDestination, searchPerformed, databaseEmpty) {
                        if (currentDestination == HomeDestination && !databaseEmpty) !searchPerformed else !databaseEmpty
                    }

                    BottomBarButton(
                        title = { stringResource(R.string.filter_v2) },
                        icon = { if (currentDestination == HomeDestination && searchPerformed && filteringApplied) R.drawable.filter_search_disabled else R.drawable.filter_24 },
                        onClick = filterViewModel::openBottomSheet,
                        enabled = { filterEnabled },
                        showIndicator = { filteringApplied },
                        indicatorColor = {
                            if (filteringApplied) {
                                if (!filterEnabled) indicatorCircle.copy(alpha = 0.5f)
                                else indicatorCircle
                            }
                            else Color.Transparent
                        },
                        borderColor = {
                            if (filteringApplied) {
                                if (!filterEnabled) indicatorBorderCorrection
                                else if (sheetState == BottomSheetState.OPENED) onPrimaryLight
                                else navIcon
                            }
                            else Color.Transparent
                        },
                        color = {
                            if (!filterEnabled) navIcon.copy(alpha = .5f)
                            else if (sheetState == BottomSheetState.OPENED) onPrimaryLight
                            else navIcon
                        },
                        modifier = Modifier.weight(1f)
                    )
                }

                // 5. Add
                var width by remember { mutableStateOf(40.dp) }
                val density = LocalDensity.current

                val customPosition = remember(density) {
                    object : PopupPositionProvider {
                        override fun calculatePosition(
                            anchorBounds: IntRect,
                            windowSize: IntSize,
                            layoutDirection: LayoutDirection,
                            popupContentSize: IntSize
                        ): IntOffset {
                        //    val x = anchorBounds.left + (anchorBounds.width - popupContentSize.width) / 2
                            val x = anchorBounds.left - anchorBounds.width / 4 // popupContentSize.width
                            val spacing = with(density) { 4.dp.toPx() }.toInt()
                            val y = anchorBounds.top - popupContentSize.height - spacing
                            return IntOffset(x, y)
                        }
                    }
                }

                Box(Modifier.weight(1f)) {
                    var bulkAdd by remember { mutableStateOf(false) }
                    BottomBarButton(
                        title = { stringResource(R.string.add_v2) },
                        icon = { R.drawable.add_circle },
                        onClick = { clickToAdd = true; filterViewModel.getPositionTrigger()
                            navigateToAddEntry() },
                        enabled = { !bulkAdd },
                        onLongClick = { bulkAdd = !bulkAdd },
                        color = { if (clickToAdd) onPrimaryLight else navIcon },
                        modifier = Modifier
                            .fillMaxWidth()
                            .graphicsLayer { width = this.size.width.toDp() }
                    )
                    if (bulkAdd) {
                        Popup(
                            popupPositionProvider = customPosition,
                            onDismissRequest = { bulkAdd = false }
                        ) {
                            Box(
                                modifier = Modifier
                                    .background(
                                        LocalCustomColors.current.textField,
                                        RoundedCornerShape(8.dp))
                                    .clickable(null, null) { clickToAdd = true; bulkAdd = false
                                        filterViewModel.getPositionTrigger(); navigateToBulkAdd() }
                                    .widthIn(max = width * 2f)
                                    .padding(12.dp)
                            ) {
                                Text(
                                    text = stringResource(R.string.bulk_add_title),
                                    fontWeight = FontWeight.SemiBold,
                                    autoSize = TextAutoSize.StepBased(11.sp, 14.sp),
                                    maxLines = 1,
                                    lineHeight = 1.em,
                                    color = onPrimaryLight
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Stable
@Composable
private fun BottomBarButton(
    title: @Composable () -> String,
    icon: () -> Int,
    onClick: () -> Unit,
    color: () -> Color,
    modifier: Modifier = Modifier,
    enabled: () -> Boolean = { true },
    showIndicator: () -> Boolean = { false },
    indicatorColor: () -> Color = { Color.Transparent },
    borderColor: () -> Color = { Color.Transparent },
    onLongClick: (() -> Unit)? = null
) {
    val interactionSource = remember { MutableInteractionSource() }

    Box(modifier
        .padding(2.dp)
        .clip(RoundedCornerShape(25))
        .indication(interactionSource, LocalIndication.current),
        Alignment.Center
    ) {
        Box(Modifier, Alignment.Center) {
            if (showIndicator()) {
                Box(
                    modifier = Modifier
                        .size(8.dp)
                        .offset(x = 13.dp, y = (-17).dp)
                        .clip(CircleShape)
                        .border(1.5.dp, borderColor(), CircleShape)
                        .background(indicatorColor())
                )
            }

            CompositionLocalProvider(LocalRippleConfiguration provides null) {
                Box(
                    modifier = Modifier
                        .requiredSize(48.dp)
                        .clip(CircleShape)
                        .combinedClickable(
                            interactionSource, null, enabled(), role = Role.Button,
                            onClick = onClick, onLongClick = onLongClick
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        painter = painterResource(id = icon()),
                        contentDescription = title(),
                        modifier = Modifier
                            .requiredSize(26.dp)
                            .offset(y = (-8).dp),
                        tint = color()
                    )
                }
            }

            Text(
                text = title(),
                modifier = Modifier
                    .offset(y = 13.dp)
                    .widthIn(max = 56.dp),
                autoSize = TextAutoSize.StepBased(9.sp, 11.sp),
                maxLines = 1,
                lineHeight = 1.em,
                fontWeight = if (color() == onPrimaryLight) FontWeight.SemiBold else FontWeight.Normal,
                color = color()
            )
        }
    }
}