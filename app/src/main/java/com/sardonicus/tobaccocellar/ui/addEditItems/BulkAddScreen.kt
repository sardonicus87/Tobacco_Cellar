package com.sardonicus.tobaccocellar.ui.addEditItems

import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.isImeVisible
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalWindowInfo
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.DialogProperties
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.window.core.layout.WindowSizeClass.Companion.HEIGHT_DP_MEDIUM_LOWER_BOUND
import com.sardonicus.tobaccocellar.CellarTopAppBar
import com.sardonicus.tobaccocellar.R
import com.sardonicus.tobaccocellar.data.LocalCellarApplication
import com.sardonicus.tobaccocellar.ui.composables.LoadingIndicator
import com.sardonicus.tobaccocellar.ui.utilities.localizationUtil.getLocalizedComma
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

@Composable
fun BulkAddScreen(
    modifier: Modifier = Modifier,
    navigateBack: () -> Unit,
    canNavigateBack: Boolean = true,
    twoColumnTabs: Boolean = false,
    viewModel: BulkAddViewModel = viewModel(),
) {
    val scrollBehavior = TopAppBarDefaults.pinnedScrollBehavior()
    val coroutineScope = rememberCoroutineScope()
    val focusManager = LocalFocusManager.current

    val imeOpen = WindowInsets.isImeVisible
    val window = LocalWindowInfo.current
    val short = window.containerDpSize.height.value.toInt() <= HEIGHT_DP_MEDIUM_LOWER_BOUND
    val shouldCollapse by remember(twoColumnTabs, imeOpen, short) { derivedStateOf { !twoColumnTabs && imeOpen && short } }
    val topBarHeight = animateDpAsState(if (shouldCollapse) 0.dp else 56.dp, tween(250))

    DisposableEffect(Unit) { onDispose { focusManager.clearFocus(); viewModel.finishBulkAdd() } }

    val autoComplete by LocalCellarApplication.current.filterViewModel.autoComplete.collectAsState()
    val loading by viewModel.loading.collectAsState()

    var showSaved by remember { mutableStateOf(false) }
    val savedItems by viewModel.savedItems.collectAsState()

    Scaffold(
        modifier = modifier
            .nestedScroll(scrollBehavior.nestedScrollConnection)
            .clickable(indication = null, interactionSource = null) { focusManager.clearFocus() },
        topBar = {
            Box(
                Modifier
                    .fillMaxWidth()
                    .height(topBarHeight.value)
                    .graphicsLayer { translationY = topBarHeight.value.toPx() - 56.dp.toPx() }
            ) {
                CellarTopAppBar(
                    title = stringResource(R.string.bulk_add_title),
                    scrollBehavior = scrollBehavior,
                    canNavigateBack = canNavigateBack,
                    modifier = Modifier,
                    navigateUp = navigateBack,
                    showMenu = false,
                )
            }
        },
    ) { innerPadding ->
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Top,
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            Box {
                Column {
                    BulkAddHeader(
                        savedItems = savedItems,
                        onShowSaved = { showSaved = true },
                        clearAll = viewModel::clearAll,
                        modifier = Modifier.padding(16.dp, 2.dp))
                    AddEntryBody(
                        twoColumnTabs = { twoColumnTabs },
                        itemUiState = viewModel.itemUiState,
                        autoComplete = autoComplete,
                        tabErrorState = viewModel.tabErrorState,
                        existState = viewModel.existState.value,
                        resetExistState = viewModel::resetExistState,
                        onItemValueChange = viewModel::updateUiState,
                        onTinValueChange = viewModel::updateTinDetails,
                        addTin = viewModel::addTin,
                        removeTin = viewModel::removeTin,
                        onSaveClick = {
                            coroutineScope.launch {
                                withContext(Dispatchers.Main) {
                                    viewModel.checkItemExistsOnSave()
                                    if (!viewModel.existState.value.exists) {
                                        viewModel.saveBulkEntry()
                                    }
                                }
                            }
                        },
                        isBulkAdd = true,
                        onSecondButtonClick = { viewModel.finishBulkAdd(); navigateBack() },
                        focusManager = focusManager,
                        modifier = modifier
                            .padding(0.dp)
                            .fillMaxSize(),
                    )
                }
                androidx.compose.animation.AnimatedVisibility(
                    visible = loading,
                    enter = fadeIn(tween(250)),
                    exit = fadeOut(tween(250))
                ) { LoadingIndicator(scrimColor = Color.Black.copy(alpha = 0.33f)) }
            }

            if (viewModel.existState.value.exists) {
                ItemExistsEditDialog(onItemExistsConfirm = { viewModel.resetExistState() })
            }

            if (showSaved) {
                SavedDialog({ showSaved = false }, savedItems)
            }
        }
    }
}

@Composable
private fun BulkAddHeader(
    savedItems: List<SavedItem>,
    onShowSaved: () -> Unit,
    clearAll: () -> Unit,
    modifier: Modifier = Modifier
) {
    Row(modifier.fillMaxWidth(), Arrangement.SpaceEvenly, Alignment.CenterVertically) {
        TextButton(
            onClick = onShowSaved, Modifier.heightIn(32.dp, Dp.Unspecified), savedItems.isNotEmpty(),
            contentPadding = PaddingValues(12.dp, 4.dp)
        ) { Text(stringResource(R.string.show_saved, savedItems.size)) }

        TextButton(clearAll, Modifier.heightIn(32.dp, Dp.Unspecified), contentPadding = PaddingValues(12.dp, 4.dp)) {
            Text(stringResource(R.string.clear_form)) }
    }
}

@Composable
private fun SavedDialog(
    onDismiss: () -> Unit,
    savedItems: List<SavedItem>,
    modifier: Modifier = Modifier
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { },
        modifier = modifier.fillMaxWidth(),
        properties = DialogProperties(dismissOnBackPress = true, dismissOnClickOutside = true),
        text = {
            FlowRow(
                modifier = Modifier
                    .fillMaxWidth()
                    .wrapContentHeight(),
                horizontalArrangement = Arrangement.spacedBy(4.dp, Alignment.Start),
                verticalArrangement = Arrangement.spacedBy(4.dp, Alignment.Top)
            ) { savedItems.forEachIndexed { index, it ->
                SavedText(it.brand, it.blend, index == savedItems.lastIndex) } }
        },
        confirmButton = { TextButton(onDismiss) { Text(stringResource(R.string.close_v2)) } },
        containerColor = MaterialTheme.colorScheme.background,
        textContentColor = MaterialTheme.colorScheme.onBackground,
    )
}

@Composable
private fun SavedText(
    brand: String,
    blend: String,
    trimComma: Boolean,
    modifier: Modifier = Modifier
) {
    Row(modifier) {
        Text(brand, modifier.weight(1f, false), fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
        Text(" - ")
        Text(blend, modifier.weight(1f, false), maxLines = 1, overflow = TextOverflow.Ellipsis)
        if (!trimComma) Text(getLocalizedComma())
    }
}