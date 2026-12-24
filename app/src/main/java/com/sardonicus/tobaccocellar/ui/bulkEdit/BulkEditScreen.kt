package com.sardonicus.tobaccocellar.ui.bulkEdit

import android.content.res.Configuration
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.LocalIndication
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.focusable
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsDraggedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Grid
import androidx.compose.foundation.layout.GridTrackSize
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.columns
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.text.TextAutoSize
import androidx.compose.foundation.text.input.TextFieldLineLimits
import androidx.compose.foundation.text.input.clearText
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Checkbox
import androidx.compose.material3.DividerDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.LocalMinimumInteractiveComponentSize
import androidx.compose.material3.LocalRippleConfiguration
import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SecondaryTabRow
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRowDefaults.SecondaryIndicator
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.VerticalDivider
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusManager
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.res.vectorResource
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.LineBreak
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.em
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.sardonicus.tobaccocellar.CellarTopAppBar
import com.sardonicus.tobaccocellar.R
import com.sardonicus.tobaccocellar.data.Items
import com.sardonicus.tobaccocellar.data.ItemsComponentsAndTins
import com.sardonicus.tobaccocellar.data.LocalCellarApplication
import com.sardonicus.tobaccocellar.ui.BlendTypes
import com.sardonicus.tobaccocellar.ui.composables.AutoCompleteText
import com.sardonicus.tobaccocellar.ui.composables.CustomCheckbox
import com.sardonicus.tobaccocellar.ui.composables.CustomDropDown
import com.sardonicus.tobaccocellar.ui.composables.GlowBox
import com.sardonicus.tobaccocellar.ui.composables.GlowColor
import com.sardonicus.tobaccocellar.ui.composables.GlowSize
import com.sardonicus.tobaccocellar.ui.composables.LoadingIndicator
import com.sardonicus.tobaccocellar.ui.composables.RatingPopup
import com.sardonicus.tobaccocellar.ui.composables.RatingRow
import com.sardonicus.tobaccocellar.ui.theme.LocalCustomColors
import com.sardonicus.tobaccocellar.ui.utilities.DismissSnackbar
import com.sardonicus.tobaccocellar.ui.utilities.EventBus
import com.sardonicus.tobaccocellar.ui.utilities.autoSizeMarquee
import com.sardonicus.tobaccocellar.ui.utilities.localizationUtil.LanguageState
import com.sardonicus.tobaccocellar.ui.utilities.localizationUtil.getLocalizedContext
import com.sardonicus.tobaccocellar.ui.utilities.localizationUtil.getLocalizedType
import com.sardonicus.tobaccocellar.ui.utilities.localizationUtil.safeString
import com.sardonicus.tobaccocellar.ui.utilities.localizationUtil.stripControlCharTransform
import com.sardonicus.tobaccocellar.ui.utilities.localizationUtil.toLtr
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.combine

@Composable
fun BulkEditScreen(
    modifier: Modifier = Modifier,
    onNavigateUp: () -> Unit,
    twoColumnTabs: Boolean,
    canNavigateBack: Boolean = true,
    viewModel: BulkEditViewModel = viewModel(),
){
    val scrollBehavior = TopAppBarDefaults.pinnedScrollBehavior()
    val focusManager = LocalFocusManager.current
    val bulkEditUiState by viewModel.bulkEditUiState.collectAsState()
    val saveIndicator by viewModel.saveIndicator.collectAsState()

    DisposableEffect(Unit) { onDispose { EventBus.tryEmit(DismissSnackbar) } }

    Scaffold(
        modifier = modifier
            .nestedScroll(scrollBehavior.nestedScrollConnection)
            .clickable(indication = null, interactionSource = null) { focusManager.clearFocus() },
        topBar = {
            CellarTopAppBar(
                title = stringResource(R.string.batch_edit_title_v2),
                scrollBehavior = scrollBehavior,
                canNavigateBack = canNavigateBack,
                modifier = Modifier,
                navigateUp = onNavigateUp,
                showMenu = false,
            )
        }
    ) { innerPadding ->
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Top,
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            BulkEditBody(
                saveIndicator = saveIndicator,
                twoColumnTabs = twoColumnTabs,
                items = bulkEditUiState.items,
                selectedItems = viewModel.editingState.selectedItems,
                editingState = viewModel.editingState,
                updateSelection = viewModel::updateSelection,
                clearSelections = viewModel::resetSelectedItems,
                selectAll = viewModel::selectAll,
                onValueChange = viewModel::onValueChange,
                enableSave = viewModel.enableSave,
                batchEdit = viewModel::batchEditSave,
                autoGenres = bulkEditUiState.autoGenres,
                autoCuts = bulkEditUiState.autoCuts,
                autoComps = bulkEditUiState.autoComps,
                autoFlavor = bulkEditUiState.autoFlavor,
                focusManager = focusManager,
                modifier = modifier
                    .padding(0.dp)
                    .fillMaxSize(),
            )
        }
    }
}

@Composable
fun BulkEditBody(
    saveIndicator: Boolean,
    twoColumnTabs: Boolean,
    items: List<ItemsComponentsAndTins>,
    selectedItems: Set<Int>,
    editingState: EditingState,
    updateSelection: (Int) -> Unit,
    clearSelections: () -> Unit,
    selectAll: () -> Unit,
    onValueChange: (EditingState) -> Unit,
    enableSave: Boolean,
    batchEdit: () -> Unit,
    autoGenres: List<String>,
    autoCuts: List<String>,
    autoComps: List<String>,
    autoFlavor: List<String>,
    focusManager: FocusManager,
    modifier: Modifier = Modifier,
) {
    var tabIndex by remember { mutableIntStateOf(0) }
    val pagerState = rememberPagerState(initialPage = tabIndex) { 2 }
    var textFieldFocused by remember { mutableStateOf(false) }
    var isSaving by remember { mutableStateOf(false) }
    LaunchedEffect(saveIndicator) {
        if (isSaving && !saveIndicator) { tabIndex = 0 }
        isSaving = saveIndicator
    }

    var unfocusedFieldScroll by remember { mutableStateOf(false) }

    var anythingFocused by remember { mutableStateOf(false) }

    BackHandler(anythingFocused) { focusManager.clearFocus() }

    SideEffect(pagerState.currentPage) {
        if (pagerState.currentPage == pagerState.targetPage) {
            if (pagerState.currentPage != tabIndex) { tabIndex = pagerState.currentPage }
        }
    }
    LaunchedEffect(tabIndex) {
        if (pagerState.currentPage != tabIndex) { pagerState.animateScrollToPage(tabIndex) }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .onFocusChanged { anythingFocused = it.hasFocus },
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Top
    ) {
        val titles = listOf(stringResource(R.string.select_entries_v2), stringResource(R.string.batch_edit_title_v2))

        Box {
            Column(
                modifier = modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.Top,
                horizontalAlignment = Alignment.Start
            ) {
                if (twoColumnTabs) {
                    Row(Modifier.fillMaxWidth()) {
                        Column(
                            modifier = Modifier
                                .weight(1f)
                                .onFocusChanged { if (it.hasFocus && tabIndex == 1) tabIndex = 0 }
                                .pointerInput(tabIndex) {
                                    if (tabIndex == 1) {
                                        awaitEachGesture {
                                            val down =
                                                awaitFirstDown(pass = PointerEventPass.Initial)
                                            if (anythingFocused) {
                                                focusManager.clearFocus(); down.consume()
                                            } else tabIndex = 0
                                        }
                                    }
                                }
                        ) {
                            BulkSelections(
                                items = items,
                                selectedItems = selectedItems,
                                updateSelection = updateSelection,
                                clearSelections = clearSelections,
                                selectAll = selectAll,
                                modifier = Modifier
                            )
                        }

                        VerticalDivider()

                        Column(
                            modifier = Modifier
                                .weight(1f)
                                .onFocusChanged { if (it.hasFocus && tabIndex == 0) tabIndex = 1 }
                                .pointerInput(tabIndex) {
                                    if (tabIndex == 0) {
                                        awaitEachGesture {
                                            awaitFirstDown(pass = PointerEventPass.Initial)
                                            tabIndex = 1
                                        }
                                    }
                                }
                        ) {
                            BulkEditing(
                                isLargeScreen = true,
                                editingState = editingState,
                                onValueChange = onValueChange,
                                enableSave = enableSave,
                                batchEdit = batchEdit,
                                autoGenres = autoGenres,
                                autoCuts = autoCuts,
                                autoComps = autoComps,
                                autoFlavor = autoFlavor,
                                fieldFocused = { textFieldFocused = it }
                            )
                        }
                    }

                } else {
                    BackHandler(pagerState.currentPage != 0 && !anythingFocused) { tabIndex = 0 }

                    SecondaryTabRow(
                        selectedTabIndex = tabIndex,
                        modifier = Modifier.padding(bottom = 1.dp),
                        containerColor = MaterialTheme.colorScheme.background,
                        contentColor = LocalContentColor.current,
                        indicator = {
                            SecondaryIndicator(
                                modifier = Modifier.tabIndicatorOffset(tabIndex),
                                color = MaterialTheme.colorScheme.inversePrimary
                            )
                        },
                        divider = {
                            HorizontalDivider(
                                modifier = Modifier,
                                thickness = Dp.Hairline,
                                color = DividerDefaults.color,
                            )
                        },
                    ) {
                        titles.forEachIndexed { index, title ->
                            CompositionLocalProvider(LocalRippleConfiguration provides null) {
                                Tab(
                                    selected = tabIndex == index,
                                    onClick = {
                                        if (anythingFocused) focusManager.clearFocus()
                                        else tabIndex = index
                                    },
                                    modifier = Modifier
                                        .background(
                                            if (tabIndex == index) MaterialTheme.colorScheme.background
                                            else LocalCustomColors.current.backgroundUnselected
                                        ),
                                    text = {
                                        Text(
                                            text = title,
                                            fontWeight = if (tabIndex == index) FontWeight.Bold else FontWeight.SemiBold,
                                        )
                                    },
                                    selectedContentColor = MaterialTheme.colorScheme.onBackground,
                                    unselectedContentColor = MaterialTheme.colorScheme.outline,
                                    interactionSource = remember { MutableInteractionSource() }
                                )
                            }
                        }
                    }
                    HorizontalPager(
                        state = pagerState,
                        modifier = Modifier.fillMaxSize(),
                        userScrollEnabled = !textFieldFocused && !unfocusedFieldScroll,
                        verticalAlignment = Alignment.Top
                    ) { targetIndex ->
                        Column(
                            modifier = Modifier
                                .padding(0.dp)
                                .fillMaxSize(),
                        ) {
                            when (targetIndex) {
                                0 ->
                                    BulkSelections(
                                        items = items,
                                        selectedItems = selectedItems,
                                        updateSelection = updateSelection,
                                        clearSelections = clearSelections,
                                        selectAll = selectAll
                                    )

                                1 ->
                                    BulkEditing(
                                        isLargeScreen = false,
                                        editingState = editingState,
                                        onValueChange = onValueChange,
                                        enableSave = enableSave,
                                        batchEdit = batchEdit,
                                        autoGenres = autoGenres,
                                        autoCuts = autoCuts,
                                        autoComps = autoComps,
                                        autoFlavor = autoFlavor,
                                        fieldFocused = { textFieldFocused = it },
                                        isDragging = { unfocusedFieldScroll = it }
                                    )

                                else ->
                                    BulkSelections(
                                        items = items,
                                        selectedItems = selectedItems,
                                        updateSelection = updateSelection,
                                        clearSelections = clearSelections,
                                        selectAll = selectAll
                                    )
                            }
                        }
                    }
                }
            }

            if (saveIndicator) { LoadingIndicator(scrimColor = Color.Black.copy(alpha = .38f)) }
        }
    }
}

@Composable
fun BulkSelections(
    items: List<ItemsComponentsAndTins>,
    selectedItems: Set<Int>,
    updateSelection: (Int) -> Unit,
    clearSelections: () -> Unit,
    selectAll: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val filterViewModel = LocalCellarApplication.current.filterViewModel

    Column(
        modifier = modifier.fillMaxSize(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(0.dp, Alignment.Top)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally)
        ) {
            TextButton(
                onClick = { selectAll() },
                modifier = Modifier,
            ) { Text(stringResource(R.string.select_all_v2)) }
            TextButton(
                onClick = { clearSelections() },
                modifier = Modifier,
                enabled = selectedItems.isNotEmpty(),
            ) { Text(stringResource(R.string.clear_all_v2)) }
            Box (contentAlignment = Alignment.Center) {
                val filteringApplied by filterViewModel.isFilterApplied.collectAsState()
                val borderColor = if (filteringApplied) MaterialTheme.colorScheme.primary else Color.Transparent
                val indicatorColor = if (filteringApplied) LocalCustomColors.current.indicatorCircle else Color.Transparent

                TextButton(
                    onClick = { filterViewModel.openBottomSheet() },
                    modifier = Modifier
                ) { Text(stringResource(R.string.filter_v2)) }
                Box(
                    modifier = Modifier
                        .align(Alignment.CenterEnd)
                        .size(8.dp)
                        .offset((-4).dp, (-6).dp)
                        .clip(CircleShape)
                        .border(1.dp, borderColor, CircleShape)
                        .background(indicatorColor)
                )
            }
        }

        LazyVerticalGrid(
            columns = GridCells.Fixed(2),
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 8.dp),
            contentPadding = PaddingValues(0.dp),
            horizontalArrangement = Arrangement.spacedBy(4.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            items(items, key = { it.items.id }) {
                val selected = selectedItems.contains(it.items.id)
                BulkSelectionsItem(
                    item = it.items,
                    selected = selected,
                    onItemClick = { updateSelection(it.items.id) },
                )
            }
            item(span = { GridItemSpan(2) }) { Spacer(Modifier.height(8.dp)) }
        }
        Spacer(Modifier.height(8.dp))

    }
}

@Composable
fun BulkEditing(
    isLargeScreen: Boolean,
    editingState: EditingState,
    onValueChange: (EditingState) -> Unit,
    enableSave: Boolean,
    batchEdit: () -> Unit,
    autoGenres: List<String>,
    autoCuts: List<String>,
    autoComps: List<String>,
    autoFlavor: List<String>,
    fieldFocused: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
    isDragging: (Boolean) -> Unit = {},
) {
    var confirmEdit by remember { mutableStateOf(false) }
    var showRatingPop by remember { mutableStateOf(false) }
    val enabledFields = listOf(
        editingState.genreSelected,
        editingState.cutSelected,
        editingState.compsSelected,
        editingState.flavorSelected
    )
    fun nextOrDone(enabledFields: List<Boolean>, currentIndex: Int): ImeAction {
        val hasNext = enabledFields.drop(currentIndex + 1).any { it }
        return if (hasNext) ImeAction.Next else ImeAction.Done
    }

    Column {
        GlowBox(
            color = GlowColor(MaterialTheme.colorScheme.background),
            size = GlowSize(vertical = 8.dp),
            modifier = Modifier
                .weight(1f)
                .padding(bottom = 24.dp)
        ) {
            Column(
                modifier = modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp)
                    .onFocusChanged { fieldFocused(it.hasFocus) }
                    .verticalScroll(rememberScrollState()),
                horizontalAlignment = Alignment.Start,
                verticalArrangement = Arrangement.spacedBy(8.dp, Alignment.Top)
            ) {
                if (isLargeScreen) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = stringResource(R.string.edit_v2),
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 15.sp,
                            modifier = Modifier
                        )
                    }
                } else { Spacer(Modifier.height(12.dp)) }

                val isRtl = LanguageState.isRtl
                val labelCol = if (isRtl) 2 else 1
                val fieldCol = if (isRtl) 1 else 2
                Grid(
                    config = {
                        if (isRtl) { columns(GridTrackSize.MinMax(0.dp, .92.fr), GridTrackSize.MinMax(100.dp, .08.fr)) }
                        else { columns(GridTrackSize.MinMax(100.dp, .08.fr), GridTrackSize.MinMax(0.dp, .92.fr)) }
                        repeat(9) { row(GridTrackSize.Auto) }
                        gap(8.dp)
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 16.dp)
                ) {

                    val subgenreSource = remember { MutableInteractionSource() }
                    val cutSource = remember { MutableInteractionSource() }
                    val compSource = remember { MutableInteractionSource() }
                    val flavorSource = remember { MutableInteractionSource() }

                    val subD = subgenreSource.collectIsDraggedAsState()
                    val cutD = cutSource.collectIsDraggedAsState()
                    val compD = compSource.collectIsDraggedAsState()
                    val flavorD = flavorSource.collectIsDraggedAsState()

                    LaunchedEffect(Unit, Dispatchers.Default) {
                        combine(
                            snapshotFlow { subD.value }, snapshotFlow { cutD.value }, snapshotFlow { compD.value },
                            snapshotFlow { flavorD.value }
                        ) { it[0] || it[1] || it[2] || it[3] }.collectLatest { isDragging(it) }
                    }

                    RowLabel(
                        text = stringResource(R.string.type_label_v2),
                        checked = editingState.typeSelected,
                        onCheckedChange = { onValueChange(editingState.copy(typeSelected = it)) },
                        modifier = Modifier.gridItem(1, labelCol, 1, 1, Alignment.CenterStart)
                    )
                    RowLabel(
                        text = stringResource(R.string.subgenre_label_v2),
                        checked = editingState.genreSelected,
                        onCheckedChange = { onValueChange(editingState.copy(genreSelected = it)) },
                        modifier = Modifier.gridItem(2, labelCol, 1, 1, Alignment.CenterStart)
                    )
                    RowLabel(
                        text = stringResource(R.string.cut_label_v2),
                        checked = editingState.cutSelected,
                        onCheckedChange = { onValueChange(editingState.copy(cutSelected = it)) },
                        modifier = Modifier.gridItem(3, labelCol, 1, 1, Alignment.CenterStart)
                    )
                    RowLabel(
                        text = stringResource(R.string.components_label_v2),
                        checked = editingState.compsSelected,
                        onCheckedChange = { onValueChange(editingState.copy(compsSelected = it)) },
                        modifier = Modifier.gridItem(4, labelCol, 1, 1, Alignment.CenterStart)
                    )
                    RowLabel(
                        text = stringResource(R.string.flavoring_label_v2),
                        checked = editingState.flavorSelected,
                        onCheckedChange = { onValueChange(editingState.copy(flavorSelected = it)) },
                        modifier = Modifier.gridItem(5, labelCol, 1, 1, Alignment.CenterStart)
                    )
                    RowLabel(
                        text = stringResource(R.string.rating_label_v2),
                        checked = editingState.ratingSelected,
                        onCheckedChange = { onValueChange(editingState.copy(ratingSelected = it)) },
                        modifier = Modifier.gridItem(6, labelCol, 1, 1, Alignment.CenterStart)
                    )
                    RowLabel(
                        text = stringResource(R.string.fav_dis_label_v2),
                        checked = editingState.favoriteDisSelected,
                        onCheckedChange = { onValueChange(editingState.copy(favoriteDisSelected = it)) },
                        modifier = Modifier.gridItem(7, labelCol, 1, 1, Alignment.CenterStart),
                        maxLines = 2
                    )
                    RowLabel(
                        text = stringResource(R.string.production_status_label_v2),
                        checked = editingState.productionSelected,
                        onCheckedChange = { onValueChange(editingState.copy(productionSelected = it)) },
                        modifier = Modifier.gridItem(8, labelCol, 1, 1, Alignment.CenterStart),
                        maxLines = 2
                    )
                    RowLabel(
                        text = stringResource(R.string.sync_entry_tin_q_v2),
                        checked = editingState.syncTinsSelected,
                        onCheckedChange = { onValueChange(editingState.copy(syncTinsSelected = it)) },
                        modifier = Modifier.gridItem(9, labelCol, 1, 1, Alignment.CenterStart),
                        maxLines = 2
                    )

                    val context = getLocalizedContext(LocalCellarApplication.current)
                    val typeMap = remember {
                        BlendTypes.entries.filterNot { it == BlendTypes.UNASSIGNED }
                            .associate { context.safeString(it.resId) to it.name }
                    }

                    CustomDropDown(
                        selectedValue = getLocalizedType(editingState.type, false),
                        onValueChange = { onValueChange(editingState.copy(type = it)) },
                        options = listOf("") + typeMap.keys.toList(),
                        modifier = Modifier
                            .gridItem(1, fieldCol, 1, 1, Alignment.CenterStart)
                            .fillMaxWidth(),
                        enabled = editingState.typeSelected
                    )
                    AutoCompleteText(
                        state = editingState.subGenre,
                        inputTransformation = { stripControlCharTransform },
                        onOptionSelected = { onValueChange(editingState) },
                        allItems = autoGenres,
                        modifier = Modifier
                            .gridItem(2, fieldCol, 1, 1, Alignment.CenterStart)
                            .fillMaxWidth(),
                        trailingIcon = {
                            if (editingState.subGenre.text.isNotEmpty()) {
                                Icon(
                                    imageVector = ImageVector.vectorResource(id = R.drawable.clear_24),
                                    contentDescription = "Clear",
                                    modifier = Modifier
                                        .clickable(null, LocalIndication.current) { editingState.subGenre.clearText() }
                                        .alpha(0.66f)
                                        .size(20.dp)
                                        .focusable(false)
                                )
                            }
                        },
                        keyboardOptions = KeyboardOptions(
                            capitalization = KeyboardCapitalization.None,
                            keyboardType = KeyboardType.Text,
                            imeAction = nextOrDone(enabledFields, 0)
                        ),
                        lineLimits = TextFieldLineLimits.SingleLine,
                        enabled = editingState.genreSelected,
                        interactionSource = subgenreSource
                    )

                    AutoCompleteText(
                        state = editingState.cut,
                        inputTransformation = { stripControlCharTransform },
                        onOptionSelected = { onValueChange(editingState) },
                        allItems = autoCuts,
                        modifier = Modifier
                            .gridItem(3, fieldCol, 1, 1, Alignment.CenterStart)
                            .fillMaxWidth(),
                        trailingIcon = {
                            if (editingState.cut.text.isNotEmpty()) {
                                Icon(
                                    imageVector = ImageVector.vectorResource(id = R.drawable.clear_24),
                                    contentDescription = "Clear",
                                    modifier = Modifier
                                        .clickable(null, LocalIndication.current) { editingState.cut.clearText() }
                                        .alpha(0.66f)
                                        .size(20.dp)
                                        .focusable(false)
                                )
                            }
                        },
                        keyboardOptions = KeyboardOptions(
                            capitalization = KeyboardCapitalization.None,
                            keyboardType = KeyboardType.Text,
                            imeAction = nextOrDone(enabledFields, 1)
                        ),
                        lineLimits = TextFieldLineLimits.SingleLine,
                        enabled = editingState.cutSelected,
                        interactionSource = cutSource
                    )

                    val compColor =
                        if (editingState.compsAdd) MaterialTheme.colorScheme.primary
                        else MaterialTheme.colorScheme.error
                    val compAlpha = if (editingState.compsSelected) 0.66f else .33f

                    AutoCompleteText(
                        state = editingState.compsString,
                        inputTransformation = { stripControlCharTransform },
                        componentField = true,
                        onOptionSelected = { onValueChange(editingState) },
                        allItems = autoComps,
                        modifier = Modifier
                            .gridItem(4, fieldCol, 1, 1, Alignment.CenterStart)
                            .fillMaxWidth(),
                        trailingIcon = {
                            if (editingState.compsSelected) {
                                val addIcon =
                                    if (editingState.compsAdd) R.drawable.add_circle else R.drawable.remove_circle
                                Icon(
                                    imageVector = ImageVector.vectorResource(id = addIcon),
                                    contentDescription = "Add or remove",
                                    tint = compColor,
                                    modifier = Modifier
                                        .clickable(null, LocalIndication.current) {
                                            onValueChange(editingState.copy(compsAdd = !editingState.compsAdd))
                                        }
                                        .size(20.dp)
                                        .focusable(false)
                                )
                            }
                        },
                        keyboardOptions = KeyboardOptions(
                            capitalization = KeyboardCapitalization.None,
                            keyboardType = KeyboardType.Text,
                            imeAction = nextOrDone(enabledFields, 2)
                        ),
                        textStyle = LocalTextStyle.current.copy(color = compColor.copy(alpha = compAlpha)),
                        enabled = editingState.compsSelected,
                        lineLimits = TextFieldLineLimits.SingleLine,
                        placeholder = {
                            if (editingState.compsSelected) {
                                var over by remember { mutableStateOf(false) }
                                Text(
                                    text = stringResource(R.string.separate_comma_v2),
                                    autoSize = TextAutoSize.StepBased(11.sp, 13.sp),
                                    lineHeight = 1.em,
                                    maxLines = 1,
                                    overflow = TextOverflow.Visible,
                                    onTextLayout = { over = it.hasVisualOverflow },
                                    modifier = Modifier
                                        .alpha(.66f)
                                        .autoSizeMarquee(over)
                                )
                            }
                        },
                        interactionSource = compSource
                    )

                    val flavorColor =
                        if (editingState.flavorAdd) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.error
                    val flavorAlpha = if (editingState.flavorSelected) 0.66f else .33f

                    AutoCompleteText(
                        state = editingState.flavorString,
                        inputTransformation = { stripControlCharTransform },
                        componentField = true,
                        onOptionSelected = { onValueChange(editingState) },
                        allItems = autoFlavor,
                        modifier = Modifier
                            .gridItem(5, fieldCol, 1, 1, Alignment.CenterStart)
                            .fillMaxWidth(),
                        trailingIcon = {
                            if (editingState.flavorSelected) {
                                val addIcon =
                                    if (editingState.flavorAdd) R.drawable.add_circle else R.drawable.remove_circle
                                Icon(
                                    imageVector = ImageVector.vectorResource(id = addIcon),
                                    contentDescription = "Add or remove",
                                    tint = flavorColor,
                                    modifier = Modifier
                                        .clickable(null, LocalIndication.current) {
                                            onValueChange(editingState.copy(flavorAdd = !editingState.flavorAdd))
                                        }
                                        .size(20.dp)
                                        .focusable(false)
                                )
                            }
                        },
                        keyboardOptions = KeyboardOptions(
                            capitalization = KeyboardCapitalization.None,
                            keyboardType = KeyboardType.Text,
                            imeAction = ImeAction.Done
                        ),
                        textStyle = LocalTextStyle.current.copy(color = flavorColor.copy(alpha = flavorAlpha)),
                        enabled = editingState.flavorSelected,
                        lineLimits = TextFieldLineLimits.SingleLine,
                        placeholder = {
                            if (editingState.flavorSelected) {
                                var over by remember { mutableStateOf(false) }
                                Text(
                                    text = stringResource(R.string.separate_comma_v2),
                                    autoSize = TextAutoSize.StepBased(11.sp, 13.sp),
                                    lineHeight = 1.em,
                                    maxLines = 1,
                                    overflow = TextOverflow.Visible,
                                    onTextLayout = { over = it.hasVisualOverflow },
                                    modifier = Modifier
                                        .alpha(.66f)
                                        .autoSizeMarquee(over)
                                )
                            }
                        },
                        interactionSource = flavorSource
                    )
                    RatingRow(
                        rating = editingState.rating,
                        showEmpty = true,
                        starSize = 24.dp,
                        emptyColor =
                            if (!editingState.ratingSelected) LocalContentColor.current.copy(alpha = .5f)
                            else {
                                if (editingState.rating == null) LocalContentColor.current else LocalCustomColors.current.starRating
                            },
                        modifier = Modifier
                            .gridItem(6, fieldCol, 1, 1, Alignment.CenterStart)
                            .clickable(null, null, editingState.ratingSelected) { showRatingPop = true }
                    )
                    Row(
                        modifier = modifier
                            .gridItem(7, fieldCol, 1, 1, Alignment.CenterStart)
                            .fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceEvenly,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        val favSource = remember { MutableInteractionSource() }
                        val favClick = { onValueChange(editingState.copy(favorite = !editingState.favorite, disliked = false)) }
                        val disSource = remember { MutableInteractionSource() }
                        val disClick = { onValueChange(editingState.copy(favorite = false, disliked = !editingState.disliked)) }
                        // Favorite
                        Row(
                            modifier = Modifier.padding(0.dp)
                                .clickable(favSource, null, editingState.favoriteDisSelected) { favClick() },
                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(
                                text = stringResource(R.string.favorite_v2),
                                autoSize = TextAutoSize.StepBased(13.sp, 16.sp),
                                maxLines = 1,
                                modifier = Modifier.offset(x = 0.dp, y = 1.dp),
                                color =
                                    if (!editingState.favoriteDisSelected) LocalContentColor.current.copy(alpha = 0.50f)
                                    else LocalContentColor.current
                            )
                            CustomCheckbox(
                                checked = editingState.favorite,
                                onCheckedChange = { favClick() },
                                checkedIcon = R.drawable.heart_filled_24,
                                uncheckedIcon = R.drawable.heart_outline_24,
                                modifier = Modifier.padding(0.dp),
                                size = 34.dp,
                                colors = IconButtonDefaults.iconToggleButtonColors(
                                    checkedContentColor = LocalCustomColors.current.favHeart
                                ),
                                interactionSource = favSource,
                                enabled = editingState.favoriteDisSelected
                            )
                        }
                        // Disliked
                        Row(
                            modifier = Modifier
                                .padding(0.dp)
                                .clickable(disSource, null, editingState.favoriteDisSelected) { disClick() },
                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(
                                text = stringResource(R.string.disliked_v2),
                                autoSize = TextAutoSize.StepBased(13.sp, 16.sp),
                                maxLines = 1,
                                modifier = Modifier.offset(x = 0.dp, y = 1.dp),
                                color =
                                    if (!editingState.favoriteDisSelected) LocalContentColor.current.copy(alpha = 0.50f)
                                    else LocalContentColor.current
                            )
                            CustomCheckbox(
                                checked = editingState.disliked,
                                onCheckedChange = { disClick() },
                                checkedIcon = R.drawable.heartbroken_filled_24,
                                uncheckedIcon = R.drawable.heartbroken_outlined_24,
                                size = 34.dp,
                                colors = IconButtonDefaults.iconToggleButtonColors(
                                    checkedContentColor = LocalCustomColors.current.disHeart,
                                ),
                                interactionSource = disSource,
                                enabled = editingState.favoriteDisSelected
                            )
                        }
                    }
                    Row(
                        modifier = Modifier
                            .gridItem(8, fieldCol, 1, 1, Alignment.CenterStart)
                            .fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(4.dp, Alignment.CenterHorizontally),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        val prodSource = remember { MutableInteractionSource() }
                        val prodClick = { onValueChange(editingState.copy(inProduction = !editingState.inProduction)) }
                        Text(
                            text = stringResource(R.string.in_production_v2),
                            modifier = Modifier
                                .offset(x = 0.dp, y = 1.dp)
                                .clickable(prodSource, null, editingState.productionSelected) { prodClick() },
                            color =
                                if (!editingState.productionSelected) LocalContentColor.current.copy(alpha = 0.50f)
                                else LocalContentColor.current
                        )
                        CustomCheckbox(
                            checked = editingState.inProduction,
                            onCheckedChange = { onValueChange(editingState.copy(inProduction = it)) },
                            checkedIcon = R.drawable.check_box_24,
                            uncheckedIcon = R.drawable.check_box_outline_24,
                            size = 34.dp,
                            interactionSource = prodSource,
                            enabled = editingState.productionSelected
                        )
                    }
                    Row(
                        modifier = Modifier
                            .gridItem(9, fieldCol, 1, 1, Alignment.CenterStart)
                            .fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(4.dp, Alignment.CenterHorizontally),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        val syncSource = remember { MutableInteractionSource() }
                        val syncClick = { onValueChange(editingState.copy(syncTins = !editingState.syncTins)) }
                        Text(
                            text = stringResource(R.string.sync_q_v2).toLtr(),
                            modifier = Modifier
                                .offset(x = 0.dp, y = 1.dp)
                                .clickable(syncSource, null, editingState.syncTinsSelected) { syncClick() },
                            color = if (!editingState.syncTinsSelected) LocalContentColor.current.copy(alpha = 0.50f) else LocalContentColor.current
                        )
                        CustomCheckbox(
                            checked = editingState.syncTins,
                            onCheckedChange = { onValueChange(editingState.copy(syncTins = it)) },
                            checkedIcon = R.drawable.check_box_24,
                            uncheckedIcon = R.drawable.check_box_outline_24,
                            modifier = Modifier.padding(0.dp),
                            size = 34.dp,
                            interactionSource = syncSource,
                            enabled = editingState.syncTinsSelected
                        )
                    }
                }
            }
        }

        // Batch edit confirm //
        Button(
            onClick = { confirmEdit = true },
            modifier = Modifier
                .padding(horizontal = 24.dp)
                .fillMaxWidth()
                .align(Alignment.CenterHorizontally),
            enabled = enableSave,
            shape = MaterialTheme.shapes.small
        ) { Text(stringResource(R.string.save_v2)) }

        val landscape = LocalConfiguration.current.orientation == Configuration.ORIENTATION_LANDSCAPE

        Spacer(Modifier.height(if (isLargeScreen || landscape) 24.dp else 80.dp))

        if (confirmEdit) {
            ConfirmEditDialog(
                onEditConfirm = { confirmEdit = false; batchEdit() },
                onEditCancel = { confirmEdit = false }
            )
        }

        if (showRatingPop) {
            RatingPopup(
                currentRating = editingState.rating,
                onDismiss = { showRatingPop = false },
                onRatingSelected = { onValueChange(editingState.copy(rating = it)); showRatingPop = false }
            )
        }
    }
}

@Composable
private fun RowLabel(
    text: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
    maxLines: Int = 1
) {
    val interactionSource = remember { MutableInteractionSource() }
    Row(
        modifier = modifier
            .heightIn(min = 42.dp)
            .clickable(interactionSource, null) { onCheckedChange(!checked) },
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        CompositionLocalProvider(LocalMinimumInteractiveComponentSize provides 1.dp) {
            Checkbox(checked, onCheckedChange, Modifier.padding(start = 2.dp), interactionSource = interactionSource)
        }

        val style = LocalTextStyle.current
        Text(
            text = text,
            modifier = Modifier
                .heightIn(max = 36.dp)
                .wrapContentHeight()
                .align(Alignment.CenterVertically),
            color =
                if (!checked) LocalContentColor.current.copy(alpha = 0.50f)
                else LocalContentColor.current,
            maxLines = maxLines,
            autoSize = TextAutoSize.StepBased(9.sp, 16.sp, 0.1.sp),
            lineHeight = 1.1.em,
            textAlign = TextAlign.Start,
            style = style.copy(lineBreak = LineBreak.Paragraph)
        )
    }
}


@Composable
private fun ConfirmEditDialog(
    onEditConfirm: () -> Unit,
    onEditCancel: () -> Unit,
    modifier: Modifier = Modifier
) {
    AlertDialog(
        onDismissRequest = { /* Do nothing */ },
        title = { Text(stringResource(R.string.are_sure_q_v2)) },
        text = { Text(stringResource(R.string.are_sure_long_v2)) },
        modifier = modifier,
        containerColor = MaterialTheme.colorScheme.background,
        textContentColor = MaterialTheme.colorScheme.onBackground,
        dismissButton = { TextButton(onEditCancel) { Text(stringResource(R.string.cancel_v2)) } },
        confirmButton = { TextButton(onEditConfirm) { Text(stringResource(R.string.yes_v2)) } }
    )
}


@Composable
fun BulkSelectionsItem(
    item: Items,
    selected: Boolean,
    onItemClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val background = if (selected) MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.5f) else LocalCustomColors.current.darkNeutral
    val textColor = if (selected) MaterialTheme.colorScheme.onSecondaryContainer else MaterialTheme.colorScheme.onBackground
    val borderColor = if (selected) MaterialTheme.colorScheme.primary else Color.Transparent
    val weight = if (selected) FontWeight.SemiBold else FontWeight.Normal

    Column(
        modifier = modifier
            .fillMaxWidth()
            .border(1.dp, borderColor, shape = RoundedCornerShape(4.dp))
            .background(color = background, shape = RoundedCornerShape(4.dp))
            .clickable(null, null) { onItemClick() }
            .padding(6.dp),
        horizontalAlignment = Alignment.Start,
        verticalArrangement = Arrangement.Center
    ) {
        Text(
            text = item.blend.toLtr(),
            modifier = Modifier,
            maxLines = 1,
            fontSize = 15.sp,
            overflow = TextOverflow.Ellipsis,
            color = textColor,
            fontWeight = weight,
        )
        Text(
            text = item.brand.toLtr(),
            modifier = Modifier.padding(start = 8.dp),
            maxLines = 1,
            fontSize = 13.sp,
            fontStyle = FontStyle.Italic,
            color = textColor,
            fontWeight = weight
        )
    }
}