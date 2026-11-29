package com.sardonicus.tobaccocellar.ui.csvimport

import android.annotation.SuppressLint
import android.app.Activity
import android.content.Intent
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.LocalIndication
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.triStateToggleable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.text.TextAutoSize.Companion.StepBased
import androidx.compose.foundation.text.input.TextFieldLineLimits
import androidx.compose.foundation.text.input.clearText
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxColors
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExposedDropdownMenuAnchorType
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.TriStateCheckbox
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.res.vectorResource
import androidx.compose.ui.state.ToggleableState
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.rememberTextMeasurer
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
import com.sardonicus.tobaccocellar.data.CsvHelper
import com.sardonicus.tobaccocellar.data.CsvResult
import com.sardonicus.tobaccocellar.ui.composables.LoadingIndicator
import com.sardonicus.tobaccocellar.ui.navigation.CsvImportDestination
import com.sardonicus.tobaccocellar.ui.theme.LocalCustomColors
import com.sardonicus.tobaccocellar.ui.utilities.autoSizeMarquee
import com.sardonicus.tobaccocellar.ui.utilities.localizationUtil.LanguageState
import com.sardonicus.tobaccocellar.ui.utilities.toCleanString
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch
import java.text.DecimalFormatSymbols

@Composable
fun CsvImportScreen(
    navKey: CsvImportDestination,
    modifier: Modifier = Modifier,
    navigateToCsvHelp: () -> Unit,
    navigateToImportResults: (Int, Int, Int, Int, Int, Boolean, Boolean) -> Unit,
    navigateToHome: () -> Unit,
    onNavigateUp: () -> Unit,
    canNavigateBack: Boolean = true,
    viewModel: CsvImportViewModel = viewModel(key = navKey.id)
) {
    val scrollBehavior = TopAppBarDefaults.pinnedScrollBehavior()
    val focusManager = LocalFocusManager.current
    val csvImportState = viewModel.csvImportState.value
    val csvUiState = viewModel.csvUiState

    Scaffold(
        modifier = modifier
            .nestedScroll(scrollBehavior.nestedScrollConnection)
            .clickable(null, null) { focusManager.clearFocus() },
        topBar = {
            CellarTopAppBar(
                title = stringResource(R.string.csv_import_title_v2),
                scrollBehavior = scrollBehavior,
                canNavigateBack = canNavigateBack,
                navigateUp = onNavigateUp,
                showMenu = false,
            )
        },
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            CsvImportBody(
                csvImportState = csvImportState,
                viewModel = viewModel,
                csvUiState = csvUiState,
                navigateToCsvHelp = navigateToCsvHelp,
                navigateToImportResults = navigateToImportResults,
                navigateToHome = navigateToHome,
                modifier = modifier.fillMaxSize(),
            )
        }
    }
}

@Composable
fun CsvImportBody(
    navigateToImportResults: (Int, Int, Int, Int, Int, Boolean, Boolean) -> Unit,
    navigateToHome: () -> Unit,
    navigateToCsvHelp: () -> Unit,
    csvImportState: CsvImportState,
    csvUiState: CsvUiState,
    viewModel: CsvImportViewModel,
    modifier: Modifier = Modifier
) {
    val coroutineScope = rememberCoroutineScope()
    val showErrorDialog by viewModel.showErrorDialog.collectAsState()
    val importStatus by viewModel.importStatus.collectAsState()
    val context = LocalContext.current
    val csvHelper = CsvHelper()
    val csvEmpty = stringResource(R.string.csv_empty_v2)
    val launcher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == Activity.RESULT_OK) {
            val uri = result.data?.data
            try {
                uri?.let {
                    val contentResolver = context.contentResolver
                    contentResolver.openInputStream(uri)?.use { inputStream ->
                        when (val result = csvHelper.csvFileReader(inputStream)) {
                            is CsvResult.Success -> {
                                viewModel.onCsvLoaded(uri, result.header, result.firstFullRecord, result.recordCount)
                                viewModel.generateColumns(result.columnCount)
                            }

                            is CsvResult.Error -> {
                                viewModel.onShowError(true)
                                viewModel.onCsvError(result.exception.message)
                            }

                            is CsvResult.Empty -> {
                                viewModel.onShowError(true)
                                viewModel.onCsvError(csvEmpty)
                            }
                        }

                    }
                }
            } catch (_: Exception) { viewModel.onShowError(true) }
        }
    }
    val onSelectFile = {
        val intent = Intent(Intent.ACTION_OPEN_DOCUMENT).apply {
            addCategory(Intent.CATEGORY_OPENABLE); type = "text/*" }
        launcher.launch(intent)
    }

    if (showErrorDialog) { LoadErrorDialog(viewModel, { viewModel.onShowError(false) }) }

    LaunchedEffect(viewModel.navigateToResults) {
        viewModel.navigateToResults.collect {
            navigateToImportResults(
                it.totalRecords, it.successfulConversions, it.successfulInsertions,
                it.successfulUpdates, it.successfulTins, it.updateFlag, it.tinFlag
            )
        }
    }

    Column(modifier.fillMaxSize()) {
        when (importStatus) {
            is ImportStatus.Loading -> { LoadingIndicator() }
            is ImportStatus.Error -> {
                ImportError(
                    onTryAgain = { coroutineScope.launch { viewModel.resetImportState() } },
                    navigateToHome = { navigateToHome() },
                    exception = (importStatus as ImportStatus.Error).exception,
                    modifier = Modifier.fillMaxSize()
                )
            }
            is ImportStatus.Success -> {}
            else -> {
                // Initial screen load before CSV loaded //
                if (csvUiState.columns.isEmpty()) {
                    Spacer(Modifier.weight(1f))
                    Button(
                        onClick = onSelectFile,
                        enabled = true,
                        modifier = Modifier
                            .padding(8.dp)
                            .height(48.dp)
                            .align(Alignment.CenterHorizontally),
                    ) {
                        Text(
                            text = stringResource(R.string.select_csv_v2),
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 17.sp,
                        )
                    }
                    Text(
                        text = stringResource(R.string.to_see_help_v2),
                        modifier = Modifier
                            .padding(top = 12.dp)
                            .fillMaxWidth(.66f)
                            .align(Alignment.CenterHorizontally),
                        fontSize = 12.sp,
                        color = LocalContentColor.current.copy(alpha = .5f),
                        textAlign = TextAlign.Center,
                    )
                    Spacer(Modifier.weight(2.5f))
                }
                else {
                    CsvLoadedBody(
                        viewModel = viewModel,
                        csvImportState = csvImportState,
                        csvUiState = csvUiState,
                        onSelectFile = onSelectFile,
                        navigateToCsvHelp = navigateToCsvHelp,
                        modifier = Modifier.fillMaxSize()
                    )
                }
            }
        }
    }
}


@Composable
fun CsvLoadedBody(
    viewModel: CsvImportViewModel,
    csvImportState: CsvImportState,
    csvUiState: CsvUiState,
    onSelectFile: () -> Unit,
    navigateToCsvHelp: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val importOption by viewModel.importOption.collectAsState()
    val overwriteSelections by viewModel.overwriteSelections.collectAsState()
    val mappingOptions = viewModel.mappingOptions

    val coroutineScope = rememberCoroutineScope()
    val context = LocalContext.current

    Column(
        modifier = modifier.verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.Top,
        horizontalAlignment = Alignment.Start,
    ) {
        Spacer(Modifier.height(12.dp))
        // Select CSV and Help buttons //
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp, Alignment.CenterHorizontally),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Button(
                onClick = onSelectFile,
                modifier = Modifier
                    .padding(8.dp)
                    .height(40.dp),
                colors = ButtonDefaults.buttonColors(
                    disabledContainerColor = MaterialTheme.colorScheme.primary.copy(alpha = .5f),
                    disabledContentColor = MaterialTheme.colorScheme.onPrimary
                )
            ) {
                Text(
                    text = stringResource(R.string.select_csv_v2),
                    fontWeight = FontWeight.SemiBold,
                )
            }
            Button(
                onClick = { navigateToCsvHelp() },
                enabled = true,
                modifier = Modifier
                    .padding(8.dp)
                    .height(40.dp),
            ) {
                Row(
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = stringResource(R.string.help_button_v2),
                        fontWeight = FontWeight.SemiBold,
                    )
                    Icon(
                        imageVector = ImageVector.vectorResource(id = R.drawable.help_outline),
                        contentDescription = "Help?",
                        modifier = Modifier.size(16.dp),
                        tint = LocalContentColor.current
                    )
                }
            }
        }

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp),
            verticalArrangement = Arrangement.Top,
            horizontalAlignment = Alignment.Start,
        ) {
            // CSV parse test //
            Column(
                modifier = Modifier
                    .padding(bottom = 16.dp)
                    .background(
                        MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.3f),
                        RoundedCornerShape(8.dp)
                    )
                    .border(
                        1.dp,
                        MaterialTheme.colorScheme.secondaryContainer,
                        RoundedCornerShape(8.dp)
                    )
                    .padding(vertical = 8.dp, horizontal = 12.dp),
            ) {
                Text(
                    text = stringResource(R.string.possible_header_v2),
                    modifier = Modifier.fillMaxWidth(),
                    fontWeight = FontWeight.Bold,
                )
                Text(
                    text = csvImportState.header.joinToString(", "),
                    modifier = Modifier.padding(start = 8.dp, bottom = 8.dp),
                )
                Text(
                    text = stringResource(R.string.possible_record_v2),
                    modifier = Modifier.fillMaxWidth(),
                    fontWeight = FontWeight.Bold,
                )
                val parseTest =
                    if (csvImportState.firstFullRecord.isEmpty()) stringResource(R.string.parse_error_v2)
                    else csvImportState.firstFullRecord.joinToString(", ")

                Text(
                    text = parseTest,
                    modifier = Modifier.padding(start = 8.dp),
                )
            }

            // Import options //
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 16.dp)
                    .padding(8.dp),
            ) {
                // Has header option and record count //
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.Center
                    ) {
                        LabeledCheckbox(
                            text = stringResource(R.string.has_header_v2),
                            width = 96.dp,
                            checked = mappingOptions.hasHeader,
                            onCheckedChange = viewModel::updateHeaderOption
                        )
                    }
                    // record count //
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.Center,
                        horizontalAlignment = Alignment.End
                    ) {
                        Text(
                            text =
                                if (mappingOptions.hasHeader) {
                                    stringResource(R.string.record_count_v2, "${csvImportState.recordCount - 1}")
                                } else { stringResource(R.string.record_count_v2, "${csvImportState.recordCount}") },
                            textAlign = TextAlign.End
                        )
                    }
                }
                // Collate Tins option and warning //
                Row(Modifier
                    .fillMaxWidth()
                    .padding(bottom = 8.dp)
                ) {
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(8.dp, Alignment.Top)
                    ) {
                        LabeledCheckbox(
                            text = stringResource(R.string.collate_tins_v2),
                            maxLines = 1,
                            width = 96.dp,
                            checked = mappingOptions.collateTins,
                            onCheckedChange = viewModel::updateCollateTinsOption
                        )
                        LabeledCheckbox(
                            text = stringResource(R.string.sync_tins_q_v2),
                            maxLines = 1,
                            width = 96.dp,
                            checked = mappingOptions.syncTins,
                            enabled = mappingOptions.collateTins,
                            onCheckedChange = viewModel::updateSyncTinsOption,
                        )
                    }
                    // Warning //
                    Column(
                        modifier = Modifier.weight(1f),
                        horizontalAlignment = Alignment.End,
                        verticalArrangement = Arrangement.Center,
                    ) {
                        Text(
                            text = if (mappingOptions.collateTins && importOption == ImportOption.OVERWRITE) {
                                stringResource(R.string.overwrite_warning_v2) } else { "" },
                            color = MaterialTheme.colorScheme.error,
                            textAlign = TextAlign.End,
                            modifier = Modifier.heightIn(max = 48.dp),
                            autoSize = StepBased(8.sp, 15.sp),
                            maxLines = 3,
                        )
                    }
                }
                // Existing Records options //
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 8.dp)
                        .height(IntrinsicSize.Min),
                    horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.Start),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = stringResource(R.string.existing_entries_v2),
                        maxLines = 1,
                        modifier = Modifier.weight(.33f),
                        autoSize = StepBased(12.sp, 16.sp)
                    )
                    Row(
                        modifier = Modifier.weight(.67f),
                        horizontalArrangement = Arrangement.spacedBy(0.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        val textMeasurer = rememberTextMeasurer()
                        val baseStyle = LocalTextStyle.current.copy(fontSize = 16.sp, fontWeight = FontWeight.SemiBold)
                        val pad = with(LocalDensity.current) { 8.dp.toPx() }

                        val skipText = stringResource(R.string.skip_v2)
                        val updateText = stringResource(R.string.update_v2)
                        val overwriteText = stringResource(R.string.overwrite_v2)

                        val skipWidth = remember(skipText) { textMeasurer.measure(skipText, baseStyle).size.width.toFloat() + pad }
                        val updateWidth = remember(updateText) { textMeasurer.measure(updateText, baseStyle).size.width.toFloat() + pad }
                        val overwriteWidth = remember(overwriteText) { textMeasurer.measure(overwriteText, baseStyle).size.width.toFloat() + pad }
                        val total = (skipWidth + updateWidth + overwriteWidth).coerceAtLeast(1f)

                        val skipWeight = skipWidth/total
                        val updateWeight = updateWidth/total
                        val overwriteWeight = overwriteWidth/total

                        Box(Modifier
                            .weight(skipWeight)
                            .fillMaxHeight(), Alignment.CenterStart) {
                            Text(
                                text = skipText,
                                modifier = Modifier
                                    .clip(RoundedCornerShape(25))
                                    .clickable(
                                        null,
                                        LocalIndication.current
                                    ) { viewModel.updateImportOption(ImportOption.SKIP) }
                                    .padding(4.dp),
                                color =
                                    if (importOption == ImportOption.SKIP) MaterialTheme.colorScheme.primary
                                    else MaterialTheme.colorScheme.primary.copy(alpha = 0.7f),
                                fontWeight =
                                    if (importOption == ImportOption.SKIP) FontWeight.SemiBold
                                    else FontWeight.Normal,
                                maxLines = 1,
                                lineHeight = 1.em,
                                autoSize = StepBased(11.sp, 16.sp)
                            )
                        }
                        Box(Modifier
                            .weight(updateWeight)
                            .fillMaxHeight(), Alignment.Center) {
                            Text(
                                text = updateText,
                                modifier = Modifier
                                    .clip(RoundedCornerShape(25))
                                    .clickable(
                                        null,
                                        LocalIndication.current
                                    ) { viewModel.updateImportOption(ImportOption.UPDATE) }
                                    .padding(4.dp),
                                color =
                                    if (importOption == ImportOption.UPDATE) MaterialTheme.colorScheme.primary
                                    else MaterialTheme.colorScheme.primary.copy(alpha = 0.7f),
                                fontWeight =
                                    if (importOption == ImportOption.UPDATE) FontWeight.SemiBold
                                    else FontWeight.Normal,
                                maxLines = 1,
                                lineHeight = 1.em,
                                autoSize = StepBased(11.sp, 16.sp)
                            )
                        }
                        Box(Modifier
                            .weight(overwriteWeight)
                            .fillMaxHeight(), Alignment.CenterEnd) {
                            Text(
                                text = overwriteText,
                                modifier = Modifier
                                    .clip(RoundedCornerShape(25))
                                    .clickable(
                                        null,
                                        LocalIndication.current
                                    ) { viewModel.updateImportOption(ImportOption.OVERWRITE) }
                                    .padding(4.dp),
                                color =
                                    if (importOption == ImportOption.OVERWRITE) MaterialTheme.colorScheme.primary
                                    else MaterialTheme.colorScheme.primary.copy(alpha = 0.7f),
                                fontWeight =
                                    if (importOption == ImportOption.OVERWRITE) FontWeight.SemiBold
                                    else FontWeight.Normal,
                                maxLines = 1,
                                lineHeight = 1.em,
                                autoSize = StepBased(11.sp, 16.sp)
                            )
                        }
                    }
                }
            }

            HorizontalDivider(Modifier.padding(bottom = 16.dp))

            // column mapping options //
            Column(
                modifier = Modifier
                    .padding(start = 12.dp, top = 8.dp, end = 20.dp, bottom = 16.dp)
                    .fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(0.dp)
            ) {
                // Header
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 16.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = stringResource(R.string.db_field_v2),
                        color = MaterialTheme.colorScheme.onBackground,
                        fontWeight = FontWeight.Medium,
                        textAlign = TextAlign.Start,
                        style = LocalTextStyle.current.copy(lineBreak = LineBreak.Paragraph),
                        maxLines = 2,
                        modifier = Modifier.weight(1f),
                        autoSize = StepBased(13.sp, 14.sp),
                        lineHeight = 1.1.em
                    )
                    Spacer(Modifier.weight(1f))
                    Text(
                        text = stringResource(R.string.csv_column_v2),
                        color = MaterialTheme.colorScheme.onBackground,
                        fontWeight = FontWeight.Medium,
                        textAlign = TextAlign.Center,
                        style = LocalTextStyle.current.copy(lineBreak = LineBreak.Paragraph),
                        maxLines = 2,
                        modifier = Modifier.weight(1f),
                        autoSize = StepBased(13.sp, 14.sp),
                        lineHeight = 1.1.em
                    )
                    Spacer(Modifier.weight(1f))
                    Text(
                        text = stringResource(R.string.overwrite_allowed_v2),
                        color = MaterialTheme.colorScheme.onBackground,
                        fontWeight = FontWeight.Medium,
                        textAlign = TextAlign.End,
                        style = LocalTextStyle.current.copy(lineBreak = LineBreak.Paragraph),
                        maxLines = 2,
                        modifier = Modifier
                            .alpha(if (importOption == ImportOption.OVERWRITE) 1f else 0.5f)
                            .weight(1f),
                        autoSize = StepBased(13.sp, 14.sp),
                        lineHeight = 1.1.em
                    )
                }

                val brand = stringResource(R.string.brand_label_v2)
                val blend = stringResource(R.string.blend_label_v2)
                val required = stringResource(R.string.required_v2)
                val type = stringResource(R.string.type_label_v2)
                val subgenre = stringResource(R.string.subgenre_label_v2)
                val cut = stringResource(R.string.cut_label_v2)
                val components = stringResource(R.string.components_label_v2)
                val flavoring = stringResource(R.string.flavoring_label_v2)
                val noOfTins = stringResource(R.string.no_of_tins_label_v2)
                val rating = stringResource(R.string.rating_label_v2)
                val favorite = stringResource(R.string.favorite_label_v2)
                val disliked = stringResource(R.string.disliked_label_v2)
                val production = stringResource(R.string.production_status_label_v2)
                val notes = stringResource(R.string.notes_label_v2)

                val mainFields = remember(mappingOptions.syncTins) {
                    listOf(
                        FieldConfig(CsvField.Brand, brand, showCheckbox = false, placeholder = required),
                        FieldConfig(CsvField.Blend, blend, showCheckbox = false, placeholder = required),
                        FieldConfig(CsvField.Type, type),
                        FieldConfig(CsvField.SubGenre, subgenre),
                        FieldConfig(CsvField.Cut, cut),
                        FieldConfig(CsvField.Components, components),
                        FieldConfig(CsvField.Flavoring, flavoring),
                        FieldConfig(CsvField.Quantity, noOfTins, enabled = !mappingOptions.syncTins),
                        FieldConfig(CsvField.Rating, rating),
                        FieldConfig(CsvField.Favorite, favorite),
                        FieldConfig(CsvField.Disliked, disliked),
                        FieldConfig(CsvField.Production, production, maxLines = 2),
                        FieldConfig(CsvField.Notes, notes)
                    )
                }

                mainFields.forEach { config ->
                    MappingField(
                        label = config.label,
                        selectedColumn = mappingOptions.columnMap[config.field] ?: "",
                        csvColumns = csvUiState.columns,
                        onColumnSelected = { viewModel.updateFieldMapping(config.field, it) },
                        enabled = config.enabled,
                        showCheckbox = config.showCheckbox,
                        overwriteSelected = overwriteSelections[config.field] ?: false,
                        onOverwrite = { viewModel.updateOverwriteSelection(config.field, it) },
                        importOption = importOption,
                        placeholder = config.placeholder,
                        maxLines = config.maxLines
                    )

                    if (config.field == CsvField.Rating) {
                        val ratingNotBlank = mappingOptions.columnMap[CsvField.Rating]?.isNotBlank() == true

                        MaxValueField(
                            maxValue = mappingOptions.maxValueString,
                            onMaxValueChange = viewModel::updateMaxValue,
                            enabled = ratingNotBlank,
                            error = ratingNotBlank && mappingOptions.maxValue == null
                        )
                    }
                }
            }

            // Tins mapping options
            Column(
                modifier = Modifier
                    .padding(start = 12.dp, top = 8.dp, end = 20.dp, bottom = 16.dp)
                    .fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(0.dp)
            ) {
                val dateFormatSelected = remember(mappingOptions.dateFormat) { mappingOptions.dateFormat.isNotBlank() }
                Text(
                    text = stringResource(R.string.tins_mapping_v2),
                    textAlign = TextAlign.Center,
                    fontWeight = FontWeight.SemiBold,
                    color =
                        if (mappingOptions.collateTins) LocalContentColor.current
                        else LocalContentColor.current.copy(alpha = 0.5f)
                )
                MappingField(
                    label = stringResource(R.string.container_label_v2),
                    selectedColumn = mappingOptions.columnMap[CsvField.Container] ?: "",
                    csvColumns = csvUiState.columns,
                    onColumnSelected = { viewModel.updateFieldMapping(CsvField.Container, it) },
                    enabled = mappingOptions.collateTins
                )
                MappingField(
                    label = stringResource(R.string.quantity_label_v2),
                    selectedColumn = mappingOptions.columnMap[CsvField.TinQuantity] ?: "",
                    csvColumns = csvUiState.columns,
                    onColumnSelected = { viewModel.updateFieldMapping(CsvField.TinQuantity, it) },
                    enabled = mappingOptions.collateTins
                )

                DateFormatField(
                    selectedFormat = mappingOptions.dateFormat,
                    onFormatSelected = viewModel::updateDateFormat,
                    enabled = mappingOptions.collateTins,
                )

                Box(contentAlignment = Alignment.Center) {
                    Column {
                        MappingField(
                            label = stringResource(R.string.csv_manuf_label_v2),
                            selectedColumn = mappingOptions.columnMap[CsvField.ManufactureDate] ?: "",
                            csvColumns = csvUiState.columns,
                            onColumnSelected = { viewModel.updateFieldMapping(CsvField.ManufactureDate, it) },
                            enabled = mappingOptions.collateTins && dateFormatSelected,
                            maxLines = 2
                        )
                        MappingField(
                            label = stringResource(R.string.cellar_date_label_v2),
                            selectedColumn = mappingOptions.columnMap[CsvField.CellarDate] ?: "",
                            csvColumns = csvUiState.columns,
                            onColumnSelected = { viewModel.updateFieldMapping(CsvField.CellarDate, it) },
                            enabled = mappingOptions.collateTins && dateFormatSelected
                        )
                        MappingField(
                            label = stringResource(R.string.open_date_label_v2),
                            selectedColumn = mappingOptions.columnMap[CsvField.OpenDate] ?: "",
                            csvColumns = csvUiState.columns,
                            onColumnSelected = { viewModel.updateFieldMapping(CsvField.OpenDate, it) },
                            enabled = mappingOptions.collateTins && dateFormatSelected
                        )
                    }
                    if (mappingOptions.collateTins && !dateFormatSelected) {
                        Box(
                            modifier = Modifier
                                .background(
                                    Color.Black.copy(alpha = 0.50f),
                                    RoundedCornerShape(8.dp)
                                )
                                .matchParentSize(),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = stringResource(R.string.must_date_format_v2),
                                modifier = Modifier.background(Color.Black.copy(alpha = 0.33f)),
                                textAlign = TextAlign.Center,
                                fontWeight = FontWeight.SemiBold,
                            )
                        }
                    }
                }
                MappingField(
                    label = stringResource(R.string.finished_label_v2),
                    selectedColumn = mappingOptions.columnMap[CsvField.Finished] ?: "",
                    csvColumns = csvUiState.columns,
                    onColumnSelected = { viewModel.updateFieldMapping(CsvField.Finished, it) },
                    enabled = mappingOptions.collateTins
                )
            }

            // Confirm and  Import button //
            Button(
                onClick = { coroutineScope.launch { viewModel.confirmImport(context.contentResolver) } },
                enabled = csvUiState.isFormValid,
                modifier = Modifier
                    .padding(8.dp)
                    .height(48.dp)
                    .align(Alignment.CenterHorizontally),
            ) { Text(stringResource(R.string.confirm_import_v2), fontWeight = FontWeight.SemiBold) }

            Spacer(Modifier.height(16.dp))
        }
    }
}


/** Body Elements */
@Composable
private fun LoadErrorDialog(
    viewModel: CsvImportViewModel,
    confirmError: () -> Unit,
    modifier: Modifier = Modifier
) {
    val errorMessage by viewModel.csvErrorMessage.collectAsState()

    AlertDialog(
        onDismissRequest = { },
        title = { Text(stringResource(R.string.attention_v2)) },
        text = {
            Column {
                Text(
                    text = stringResource(R.string.csv_import_error_v2),
                    fontSize = 15.sp,
                    modifier = Modifier.padding(bottom = 8.dp)
                )
                Text(stringResource(R.string.reported_error_v2), fontSize = 15.sp)
                Text(errorMessage, fontSize = 15.sp)
            }
        },
        modifier = modifier,
        confirmButton = { TextButton(onClick = confirmError) { Text(stringResource(R.string.ok_v2)) } },
        containerColor = MaterialTheme.colorScheme.background,
        textContentColor = MaterialTheme.colorScheme.onBackground
    )
}


/** Other body conditions */
@Composable
private fun ImportError(
    onTryAgain: () -> Unit,
    navigateToHome: () -> Unit,
    exception: Throwable,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier.fillMaxSize(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Spacer(Modifier.weight(1.5f))
        Text(
            text = stringResource(R.string.csv_import_error_v2),
            modifier = Modifier.padding(bottom = 16.dp),
            fontWeight = FontWeight.Bold,
            fontSize = 30.sp
        )
        Text(
            text = stringResource(R.string.csv_try_again_v2),
            modifier = Modifier.padding(bottom = 16.dp),
            fontSize = 18.sp
        )
        Text(
            text = stringResource(R.string.error_for_reporting_v2),
            fontSize = 14.sp
        )
        SelectionContainer {
            Text(
                text = stringResource(R.string.error_cause_v2, exception.message ?: "unknown error", exception.cause?.message ?: "unknown cause"),
                fontSize = 14.sp,
                softWrap = true,
                modifier = Modifier
                    .fillMaxWidth(.75f)
                    .padding(bottom = 16.dp),
                textAlign = TextAlign.Center
            )
        }
        TextButton(
            onClick = { onTryAgain() },
            shape = MaterialTheme.shapes.small,
        ) { Text(stringResource(R.string.reset_form_v2), fontSize = 18.sp) }
        TextButton(
            onClick = { navigateToHome() },
            shape = MaterialTheme.shapes.small
        ) { Text(stringResource(R.string.go_back_cellar_v2), fontSize = 18.sp) }
        Spacer(Modifier.weight(2f))
    }
}


/** Custom composables */
// Custom checkbox //
@Composable
private fun LabeledCheckbox(
    text: String,
    checked: Boolean,
    onCheckedChange: ((Boolean) -> Unit)?,
    modifier: Modifier = Modifier,
    width: Dp = Dp.Unspecified,
    enabled: Boolean = true,
    fontColor: Color = LocalContentColor.current,
    maxLines: Int = Int.MAX_VALUE,
    interactionSource: MutableInteractionSource = remember { MutableInteractionSource() },
    colors: CheckboxColors = CheckboxDefaults.colors(),
) {
    Row(
        modifier = modifier
            .padding(start = 1.dp)
            .height(24.dp)
            .clickable(interactionSource, null, enabled) { onCheckedChange?.invoke(!checked) },
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Start
    ) {
        Text(
            text = text,
            modifier = Modifier.width(width),
            color = if(!enabled) fontColor.copy(alpha = .5f) else fontColor,
            maxLines = maxLines
        )
        TriStateCheckbox(
            state = ToggleableState(checked),
            onClick = null,
            interactionSource = interactionSource,
            modifier = Modifier
                .triStateToggleable(
                    state = ToggleableState(checked),
                    interactionSource = interactionSource,
                    indication = null,
                    enabled = enabled,
                    onClick = { if (onCheckedChange != null) run { onCheckedChange(!checked) } }
                )
                .padding(start = 6.dp, end = 6.dp),
            enabled = enabled,
            colors = colors
        )
    }
}


// Field mapping composables //
@Composable
private fun DateFormatField(
    selectedFormat: String,
    onFormatSelected: (String) -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    showCheckbox: Boolean = false,
    overwriteSelected: Boolean = false,
    onOverwrite: (Boolean) -> Unit = {},
    importOption: ImportOption = ImportOption.SKIP
) {
    var expanded by remember { mutableStateOf(false) }
    val or = stringResource(R.string.or_v2)

    val formats = listOf(
        "01/24 $or 01/2024 (MM/YY)",
        "24/01 $or 2024/01 (YY/MM)",
        "01/27/24 $or 01/27/2024 (MM/DD/YY)",
        "27/01/24 $or 27/01/2024 (DD/MM/YY)",
        "24/01/01 $or 2024/01/01 (YY/MM/DD)",
        "January 27, 2024 $or Jan 27, 2024",
        "27 January, 2024 $or 27 Jan, 2024"
    )

    val state = rememberTextFieldState(selectedFormat)

    Column(modifier.padding(vertical = 4.dp)) {
        Row(Modifier.fillMaxWidth(), Arrangement.Start, Alignment.CenterVertically) {
            Box(
                modifier = Modifier
                    .padding(end = 10.dp)
                    .size(90.dp, 42.dp),
                contentAlignment = Alignment.CenterStart
            ) {
                Text(
                    text = stringResource(R.string.csv_date_format_v2),
                    color = if (enabled) LocalContentColor.current else LocalContentColor.current.copy(alpha = 0.5f),
                    textAlign = TextAlign.Start,
                    style = LocalTextStyle.current.copy(lineBreak = LineBreak.Paragraph),
                    maxLines = 2,
                    overflow = TextOverflow.Visible,
                    autoSize = StepBased(11.sp, 16.sp, .05.sp),
                    lineHeight = 1.1.em
                )
            }
            Box(Modifier.weight(1f)) {
                ExposedDropdownMenuBox(expanded, { expanded = !expanded }) {
                    OutlinedTextField(
                        state = state,
                        readOnly = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .menuAnchor(ExposedDropdownMenuAnchorType.PrimaryNotEditable, enabled),
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded) },
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = MaterialTheme.colorScheme.onBackground,
                            unfocusedBorderColor = MaterialTheme.colorScheme.onBackground,
                            disabledBorderColor = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.38f),
                            focusedContainerColor = LocalCustomColors.current.textField,
                            unfocusedContainerColor = LocalCustomColors.current.textField,
                            disabledContainerColor = LocalCustomColors.current.textField.copy(alpha = 0.38f),
                        ),
                        lineLimits = TextFieldLineLimits.SingleLine,
                        enabled = enabled
                    )
                    DropdownMenu(
                        expanded = expanded,
                        onDismissRequest = { expanded = false },
                        containerColor = LocalCustomColors.current.textField,
                    ) {
                        DropdownMenuItem(
                            text = {
                                Text(
                                    text = stringResource(R.string.blank_v2),
                                    color = LocalContentColor.current.copy(alpha = 0.5f)
                                )
                            },
                            onClick = { onFormatSelected(""); expanded = false }
                        )
                        formats.forEach { format ->
                            DropdownMenuItem(
                                text = { Text(text = format, maxLines = 1) },
                                onClick = {
                                    state.edit { replace(0, length, format) }
                                    onFormatSelected(format); expanded = false
                                }
                            )
                        }
                    }
                }
            }

            Column(Modifier.width(54.dp), Arrangement.Center, Alignment.End) {
                if (showCheckbox) {
                    Checkbox(
                        checked = overwriteSelected,
                        onCheckedChange = onOverwrite,
                        modifier = Modifier.offset(x = 6.dp),
                        enabled = importOption == ImportOption.OVERWRITE && enabled,
                    )
                }
            }
        }
    }
}


@Composable
private fun MaxValueField(
    maxValue: String,
    onMaxValueChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    error: Boolean = false,
    enabled: Boolean = true,
    showCheckbox: Boolean = false,
    overwriteSelected: Boolean = false,
    onOverwrite: (Boolean) -> Unit = {},
    importOption: ImportOption = ImportOption.SKIP,
) {
    Column(modifier.padding(vertical = 4.dp)) {
        val state = rememberTextFieldState(maxValue)
        LaunchedEffect(state, Dispatchers.Default) {
            snapshotFlow { state.toCleanString() }.collectLatest { onMaxValueChange(it) }
        }

        val symbols = remember { DecimalFormatSymbols.getInstance(LanguageState.locale) }
        val decimalSeparator = symbols.decimalSeparator.toString()
        val allowedPattern = remember(decimalSeparator) {
            val ds = Regex.escape(decimalSeparator)
            Regex("^(\\s*|(\\d*)?($ds\\d*)?)$")
        }

        Row(Modifier.fillMaxWidth(), Arrangement.Start, Alignment.CenterVertically) {
            Box(
                modifier = Modifier
                    .padding(end = 10.dp)
                    .size(90.dp, 42.dp),
                contentAlignment = Alignment.CenterStart
            ) {
                Text(
                    text = stringResource(R.string.csv_max_rating_v2),
                    modifier = Modifier,
                    maxLines = 2,
                    color = if (enabled) LocalContentColor.current else LocalContentColor.current.copy(alpha = 0.5f),
                    textAlign = TextAlign.Start,
                    style = LocalTextStyle.current.copy(lineBreak = LineBreak.Paragraph),
                    overflow = TextOverflow.Visible,
                    lineHeight = 1.1.em,
                    autoSize = StepBased(11.sp, 16.sp, .05.sp)
                )
            }
            Box(Modifier.weight(1f)) {
                OutlinedTextField(
                    state = state,
                    inputTransformation = {
                        if (!this.toString().matches(allowedPattern)) { revertAllChanges() }
                    },
                    modifier = Modifier.fillMaxWidth(),
                    lineLimits = TextFieldLineLimits.SingleLine,
                    enabled = enabled,
                    isError = error,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = MaterialTheme.colorScheme.onBackground,
                        unfocusedBorderColor = MaterialTheme.colorScheme.onBackground,
                        disabledBorderColor = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.38f),
                        focusedContainerColor = LocalCustomColors.current.textField,
                        unfocusedContainerColor = LocalCustomColors.current.textField,
                        errorContainerColor = LocalCustomColors.current.textField,
                        disabledContainerColor = LocalCustomColors.current.textField.copy(alpha = 0.38f),
                    ),
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Number,
                        imeAction = ImeAction.Done
                    ),
                    placeholder = {
                        var overflowing by remember { mutableStateOf(false) }
                        Text(
                            text = stringResource(R.string.required_scaling_v2),
                            color = if (enabled) LocalContentColor.current else Color.Transparent,
                            maxLines = 1,
                            autoSize = StepBased(11.sp, 16.sp),
                            onTextLayout = { overflowing = it.hasVisualOverflow },
                            modifier = Modifier.autoSizeMarquee(overflowing)
                        )
                    }
                )
            }
            Column(Modifier.width(54.dp), Arrangement.Center, Alignment.End) {
                if (showCheckbox) {
                    Checkbox(
                        checked = overwriteSelected,
                        onCheckedChange = onOverwrite,
                        modifier = Modifier.offset(x = 6.dp),
                        enabled = importOption == ImportOption.OVERWRITE && enabled
                    )
                }
            }
        }
    }
}

@SuppressLint("ConfigurationScreenWidthHeight")
@Composable
private fun MappingField(
    label: String,
    selectedColumn: String,
    csvColumns: List<String>,
    onColumnSelected: (String) -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    showCheckbox: Boolean = false,
    overwriteSelected: Boolean = false,
    onOverwrite: (Boolean) -> Unit = {},
    importOption: ImportOption = ImportOption.SKIP,
    placeholder: String = "",
    maxLines: Int = 1
) {
    var expanded by remember { mutableStateOf(false) }
    val screenHeight = LocalConfiguration.current.screenHeightDp.dp
    val maxHeight by remember { mutableStateOf(screenHeight * .67f) }

    val state = rememberTextFieldState(selectedColumn)

    Column(modifier.padding(vertical = 4.dp)) {
        Row(Modifier.fillMaxWidth(), Arrangement.Start, Alignment.CenterVertically) {
            Box(
                modifier = Modifier
                    .padding(end = 10.dp)
                    .size(90.dp, 42.dp),
                contentAlignment = Alignment.CenterStart
            ) {
                Text(
                    text = label,
                    color = if (enabled) LocalContentColor.current else LocalContentColor.current.copy(alpha = 0.5f),
                    textAlign = TextAlign.Start,
                    style = LocalTextStyle.current.copy(lineBreak = LineBreak.Paragraph),
                    modifier = Modifier.wrapContentHeight(),
                    autoSize = StepBased(11.sp, 16.sp, .05.sp),
                    lineHeight = 1.1.em,
                    maxLines = maxLines
                )
            }
            Box(Modifier.weight(1f)) {
                ExposedDropdownMenuBox(
                    expanded = expanded,
                    onExpandedChange = { expanded = !expanded },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    OutlinedTextField(
                        state = state,
                        readOnly = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .menuAnchor(ExposedDropdownMenuAnchorType.PrimaryNotEditable, enabled),
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded) },
                        placeholder = {
                            var over by remember { mutableStateOf(false) }
                            Text(
                                text = placeholder,
                                maxLines = 1,
                                autoSize = StepBased(11.sp, 16.sp),
                                onTextLayout = { over = it.hasVisualOverflow },
                                modifier = Modifier.autoSizeMarquee(over)
                            )
                        },
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = MaterialTheme.colorScheme.onBackground,
                            unfocusedBorderColor = MaterialTheme.colorScheme.onBackground,
                            disabledBorderColor = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.38f),
                            focusedContainerColor = LocalCustomColors.current.textField,
                            unfocusedContainerColor = LocalCustomColors.current.textField,
                            disabledContainerColor = LocalCustomColors.current.textField.copy(alpha = 0.38f)
                        ),
                        lineLimits = TextFieldLineLimits.SingleLine,
                        enabled = enabled
                    )
                    DropdownMenu(
                        expanded = expanded,
                        onDismissRequest = { expanded = false },
                        containerColor = LocalCustomColors.current.textField,
                        modifier = Modifier.heightIn(max = maxHeight)
                    ) {
                        DropdownMenuItem(
                            text = {
                                Text(
                                    text = stringResource(R.string.blank_v2),
                                    color = LocalContentColor.current.copy(alpha = 0.5f)
                                )
                            },
                            onClick = {
                                state.clearText()
                                onColumnSelected(""); expanded = false
                            }
                        )
                        csvColumns.forEach { column ->
                            DropdownMenuItem(
                                text = { Text(text = column) },
                                onClick = {
                                    state.edit { replace(0, length, column) }
                                    onColumnSelected(column); expanded = false
                                }
                            )
                        }
                    }
                }
            }

            Column(Modifier.width(54.dp), Arrangement.Center, Alignment.End) {
                if (showCheckbox) {
                    Checkbox(
                        checked = overwriteSelected,
                        onCheckedChange = onOverwrite,
                        modifier = Modifier.offset(x = 6.dp),
                        enabled = importOption == ImportOption.OVERWRITE && enabled
                    )
                }
            }
        }
    }
}

private data class FieldConfig(
    val field: CsvField,
    val label: String,
    val showCheckbox: Boolean = true,
    val placeholder: String = "",
    val maxLines: Int = 1,
    val enabled: Boolean = true
)