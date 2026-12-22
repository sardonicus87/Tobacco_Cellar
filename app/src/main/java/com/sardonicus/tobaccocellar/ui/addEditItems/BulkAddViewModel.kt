package com.sardonicus.tobaccocellar.ui.addEditItems

import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.foundation.text.input.setTextAndPlaceCursorAtEnd
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.sardonicus.tobaccocellar.CellarApplication
import com.sardonicus.tobaccocellar.R
import com.sardonicus.tobaccocellar.data.ItemsRepository
import com.sardonicus.tobaccocellar.data.PreferencesRepo
import com.sardonicus.tobaccocellar.data.multiDeviceSync.SyncStateManager
import com.sardonicus.tobaccocellar.ui.FilterViewModel
import com.sardonicus.tobaccocellar.ui.utilities.EventBus
import com.sardonicus.tobaccocellar.ui.utilities.ShowSnackbar
import com.sardonicus.tobaccocellar.ui.utilities.localizationUtil.getLocalizedContext
import com.sardonicus.tobaccocellar.ui.utilities.localizationUtil.rtlIsolate
import com.sardonicus.tobaccocellar.ui.utilities.localizationUtil.safeString
import com.sardonicus.tobaccocellar.ui.utilities.toCleanString
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

class BulkAddViewModel(
    private val filterViewModel: FilterViewModel,
    private val itemsRepository: ItemsRepository,
    private val preferencesRepo: PreferencesRepo,
    private val app: CellarApplication
): ViewModel() {


    var itemUiState by mutableStateOf(ItemUiState())
        private set

    var tabErrorState by mutableStateOf(TabErrorState())
        private set

    private val _savedItems = MutableStateFlow<List<SavedItem>>(emptyList())
    val savedItems = _savedItems.asStateFlow()

    private val _loading = MutableStateFlow(false)
    val loading: StateFlow<Boolean> = _loading.asStateFlow()

    val existState = mutableStateOf(ExistState())
    val tinConversion = mutableStateOf(TinConversion())

    init {
        viewModelScope.launch(Dispatchers.Default) {
            launch {
                combine(
                    preferencesRepo.tinOzConversionRate,
                    preferencesRepo.tinGramsConversionRate,
                    preferencesRepo.defaultSyncOption
                ) { ozRate, gramsRate, defaultSync -> Triple(ozRate, gramsRate, defaultSync) }
                    .first().let { [ozRate, gramsRate, defaultSync] ->
                        tinConversion.value = TinConversion(ozRate = ozRate, gramsRate = gramsRate)
                        if (defaultSync) updateUiState(itemUiState.itemDetails.copy(syncTins = true))
                    }
            }
            launch {
                snapshotFlow { itemUiState.itemDetails.quantityString.toCleanString() }
                    .collectLatest {
                        val quantity =
                            if (!itemUiState.itemDetails.syncTins) it.toIntOrNull() ?: 1
                            else itemUiState.itemDetails.quantity
                        updateUiState(itemUiState.itemDetails.copy(quantity = quantity))
                    }
            }
            launch {
                combine(
                    snapshotFlow { itemUiState.itemDetails.brand.toCleanString() },
                    snapshotFlow { itemUiState.itemDetails.blend.toCleanString() }
                ) { itemUiState.itemDetails }.collectLatest {
                    val valid = validateInput(itemUiState.itemDetails, itemUiState.itemDetails.tinDetailsList) { tabErrorState = it }
                    if (itemUiState.isEntryValid != valid) itemUiState = itemUiState.copy(isEntryValid = valid)
                }
            }
        }
    }

    suspend fun checkItemExistsOnSave() {
        val exists = itemsRepository.exists(itemUiState.itemDetails.brand.toCleanString(), itemUiState.itemDetails.blend.toCleanString())
        existState.value = ExistState(exists = exists, transferId = 0)
    }

    fun resetExistState() { existState.value = ExistState(exists = false, transferId = 0) }

    suspend fun saveBulkEntry() {
        _loading.value = true
        SyncStateManager.schedulingPaused = true

        val details = itemUiState.itemDetails
        if (validateInput(details, details.tinDetailsList)) {
            val savedId = insertItem(details, itemsRepository, filterViewModel.autoComplete.value)
            EventBus.emit(ItemSavedEvent(savedId))

            val context = getLocalizedContext(app)
            val brand = details.brand.text.toString().rtlIsolate()
            val blend = details.blend.text.toString().rtlIsolate()
            val blendString = context.safeString(R.string.bulk_add_snackbar, brand, blend)

            updateUiState(details.copy(
                blend = TextFieldState(""),
                notes = TextFieldState(""),
                rating = null,
                tinDetailsList = emptyList()
            ))

            _savedItems.value += SavedItem(brand, blend)

            EventBus.emit(ShowSnackbar(blendString))
        }

        _loading.value = false
    }

    fun clearAll() { updateUiState(ItemDetails()) }

    fun finishBulkAdd() {
        app.applicationScope.launch {
            SyncStateManager.schedulingPaused = false
            itemsRepository.triggerUploadWorker()
        }
    }

    fun updateUiState(itemDetails: ItemDetails) {
        val updatedDetails = if (itemDetails.syncTins) {
            val syncedTins = calculateSyncTinsDetails(itemDetails.tinDetailsList, tinConversion.value)
            if (itemDetails.quantity != syncedTins) {
                itemUiState.itemDetails.quantityString.setTextAndPlaceCursorAtEnd("$syncedTins")
            }
            itemDetails.copy(quantity = syncedTins)
        } else { itemDetails }

        itemUiState = ItemUiState(
            itemDetails = updatedDetails,
            isEntryValid = validateInput(updatedDetails, updatedDetails.tinDetailsList) { tabErrorState = it }
        )
    }

    fun updateTinDetails(tinDetails: TinDetails) {
        val newList = itemUiState.itemDetails.tinDetailsList.map {
            if (it.tempTinId == tinDetails.tempTinId) {
                tinDetails.copy(labelIsValid = isTinLabelValid(itemUiState.itemDetails.tinDetailsList, tinDetails.tinLabel.toCleanString(), tinDetails.tempTinId))
            } else {
                it.copy(labelIsValid = isTinLabelValid(itemUiState.itemDetails.tinDetailsList, it.tinLabel.toCleanString(), it.tempTinId))
            }
        }
        updateUiState(itemUiState.itemDetails.copy(tinDetailsList = newList))
    }


    /** add/remove tins **/
    fun addTin() {
        val current = itemUiState.itemDetails.tinDetailsList
        val newTempId = if (current.isEmpty()) 1 else current.maxOf { it.tempTinId } + 1
        val newTin = TinDetails(tempTinId = newTempId, tinLabel = TextFieldState(""))
        updateUiState(itemUiState.itemDetails.copy(tinDetailsList = current + newTin))
    }

    fun removeTin(index: Int) {
        val newList = itemUiState.itemDetails.tinDetailsList.toMutableList().apply { removeAt(index) }
        updateUiState(itemUiState.itemDetails.copy(tinDetailsList = newList))
    }

}

data class SavedItem(
    val brand: String,
    val blend: String
)