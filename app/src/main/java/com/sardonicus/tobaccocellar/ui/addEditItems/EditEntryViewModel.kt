package com.sardonicus.tobaccocellar.ui.addEditItems

import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.foundation.text.input.setTextAndPlaceCursorAtEnd
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.sardonicus.tobaccocellar.data.Components
import com.sardonicus.tobaccocellar.data.Flavoring
import com.sardonicus.tobaccocellar.data.ItemsComponentsCrossRef
import com.sardonicus.tobaccocellar.data.ItemsFlavoringCrossRef
import com.sardonicus.tobaccocellar.data.ItemsRepository
import com.sardonicus.tobaccocellar.data.PreferencesRepo
import com.sardonicus.tobaccocellar.data.Tins
import com.sardonicus.tobaccocellar.data.multiDeviceSync.SyncStateManager
import com.sardonicus.tobaccocellar.ui.FilterViewModel
import com.sardonicus.tobaccocellar.ui.utilities.EventBus
import com.sardonicus.tobaccocellar.ui.utilities.localizationUtil.collator
import com.sardonicus.tobaccocellar.ui.utilities.localizationUtil.formatLocalizedList
import com.sardonicus.tobaccocellar.ui.utilities.localizationUtil.stripControlChar
import com.sardonicus.tobaccocellar.ui.utilities.toCleanString
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.mapNotNull
import kotlinx.coroutines.launch
import kotlin.time.Duration.Companion.milliseconds

class EditEntryViewModel(
    private val itemsId: Int,
    filterViewModel: FilterViewModel,
    private val itemsRepository: ItemsRepository,
    private val preferencesRepo: PreferencesRepo,
) : ViewModel() {

    /** current item state **/
    var itemUiState by mutableStateOf(ItemUiState())
        private set

    var tabErrorState by mutableStateOf(TabErrorState())
        private set

    val autoCompleteData = filterViewModel.autoComplete.value
    val tinConversion = mutableStateOf(TinConversion())

    val loading = mutableStateOf(false)

    val originalItem = MutableStateFlow(OriginalItem())
    val originalTins = MutableStateFlow<List<OriginalTin>>(emptyList())
    val originalComponentList = MutableStateFlow<List<Components>>(emptyList())
    val originalFlavoringList = MutableStateFlow<List<Flavoring>>(emptyList())

    init {
        viewModelScope.launch {
            loading.value = true

            val initialDetails = filterViewModel.everythingFlow
                .mapNotNull { list -> list.find { it.items.id == itemsId } }.first()

            val components = formatLocalizedList(initialDetails.components.map { it.componentName }.sortedWith(collator))
            val flavoring = formatLocalizedList(initialDetails.flavoring.map { it.flavoringName }.sortedWith(collator))

            val itemDetails = initialDetails.items.toItemDetails(components, flavoring)
                .let { copyOriginalDetails(it) }

            val tins = initialDetails.tins
                .sortedBy { it.tinId }
                .mapIndexed { index, it -> it.toTinDetails().copy(tempTinId = index + 1) }
                .also { copyOriginalTins(it) }

            originalComponentList.value = initialDetails.components
            originalFlavoringList.value = initialDetails.flavoring

            val updatedDetails = itemDetails.copy(tinDetailsList = tins)

            itemUiState = itemUiState.copy(
                itemDetails = updatedDetails,
                isEntryValid = validateInput(updatedDetails, updatedDetails.tinDetailsList) { tabErrorState = it },
            )

            loading.value = false
        }
        viewModelScope.launch(Dispatchers.Default) {
            launch {
                combine(
                    preferencesRepo.tinOzConversionRate,
                    preferencesRepo.tinGramsConversionRate,
                ) { ozRate, gramsRate -> ozRate to gramsRate }.first().let { [ozRate, gramsRate] ->
                    tinConversion.value = TinConversion(ozRate = ozRate, gramsRate = gramsRate)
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

    private fun copyOriginalDetails(itemDetails: ItemDetails): ItemDetails {
        val original = itemDetails.toOriginalItem()
        originalItem.value = original

        return itemDetails.copy(originalItem = original)
    }

    private fun copyOriginalTins(tins: List<TinDetails>) {
        originalTins.value = tins.map { originalTin ->
            OriginalTin(
                tinId = originalTin.tinId,
                itemsId = originalTin.itemsId,
                tinLabel = originalTin.tinLabel.toCleanString(),
                container = originalTin.container.toCleanString(),
                tinQuantity = originalTin.tinQuantity,
                unit = originalTin.unit,
                manufactureDate = originalTin.manufactureDate,
                cellarDate = originalTin.cellarDate,
                openDate = originalTin.openDate,
                finished = originalTin.finished,
                lastModified = originalTin.lastModified
            )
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
                tinDetails.copy(labelIsValid = isTinLabelValid(itemUiState.itemDetails.tinDetailsList, tinDetails.tinLabel.text.toString().stripControlChar(), tinDetails.tempTinId))
            } else {
                it.copy(labelIsValid = isTinLabelValid(itemUiState.itemDetails.tinDetailsList, it.tinLabel.text.toString().stripControlChar(), it.tempTinId))
            }
        }
        updateUiState(itemUiState.itemDetails.copy(tinDetailsList = newList))
    }


    /** add/remove tins **/
    fun addTin() {
        val tinDetailsList = itemUiState.itemDetails.tinDetailsList
        val existingIds = tinDetailsList.map { it.tinId }
        var newTempId = if (tinDetailsList.isEmpty()) 1 else tinDetailsList.maxOf { it.tempTinId } + 1
        while (existingIds.contains(newTempId)) { newTempId++ }

        val newTin = TinDetails(tempTinId = newTempId, tinLabel = TextFieldState(""))

        updateUiState(itemUiState.itemDetails.copy(tinDetailsList = tinDetailsList + newTin))
    }

    fun removeTin(index: Int) {
        val newList = itemUiState.itemDetails.tinDetailsList.toMutableList().apply { removeAt(index) }
        updateUiState(itemUiState.itemDetails.copy(tinDetailsList = newList))
    }


    /** check if Item already exists, display optional dialog if so **/
    val existState = mutableStateOf(ExistState())

    suspend fun checkItemExistsOnUpdate() {
        val currentItem = itemUiState.itemDetails
        if (itemUiState.itemDetails.brand.toCleanString() == originalItem.value.brand
            && itemUiState.itemDetails.blend.toCleanString() == originalItem.value.blend) {
            existState.value = ExistState(false, 0) }
        else { existState.value = ExistState(itemsRepository.exists(currentItem.brand.toCleanString(), currentItem.blend.toCleanString()), 0) }
    }

    fun resetExistState() { existState.value = ExistState(false, 0) }

    suspend fun updateItem() {
        val details = itemUiState.itemDetails
        if (validateInput(details, details.tinDetailsList)) {
            SyncStateManager.schedulingPaused = true

            val previousCompsSet = originalComponentList.first().map { it.componentName.lowercase() }.toSet()
            val editedComps = details.componentString.toCleanString().toComponents(autoCompleteData.components)
            val editedCompsSet = editedComps.map { it.componentName.lowercase() }.toSet()
            val compsToAdd = editedComps.filter { it.componentName.lowercase() !in previousCompsSet }
            val compsToRemove = originalComponentList.first().filter { it.componentName.lowercase() !in editedCompsSet }

            val previousFlavorsSet = originalFlavoringList.first().map { it.flavoringName.lowercase() }.toSet()
            val editedFlavoring = details.flavoringString.toCleanString().toFlavoring(autoCompleteData.flavorings)
            val editedFlavoringSet = editedFlavoring.map { it.flavoringName.lowercase() }.toSet()
            val flavorToAdd = editedFlavoring.filter { it.flavoringName.lowercase() !in previousFlavorsSet }
            val flavorToRemove = originalFlavoringList.first().filter { it.flavoringName.lowercase() !in editedFlavoringSet }

            val previousTins = originalTins.first()
            val existingTinIds = previousTins.map { it.tinId }
            val newTins = details.tinDetailsList.filter { !existingTinIds.contains(it.tinId) }
            val updatedTins = details.tinDetailsList.filter { existingTinIds.contains(it.tinId) }.filter {
                it.toOriginalTin() != previousTins.find { originalTin -> originalTin.tinId == it.tinId }
            }
            val conflictingTins = previousTins.filter { tin ->
                // check for label conflicts in the event of swapped tin labels
                details.tinDetailsList.any { it.tinId != tin.tinId && it.tinLabel.toCleanString() == tin.tinLabel }
            }
            val tinsToDelete = existingTinIds.filter { tinId -> !details.tinDetailsList.map { it.tinId }.contains(tinId) }

            val actuallyUpdated = (details.toOriginalItem() != details.originalItem) ||
                    compsToAdd.isNotEmpty() || compsToRemove.isNotEmpty() ||
                    flavorToAdd.isNotEmpty() || flavorToRemove.isNotEmpty() ||
                    newTins.isNotEmpty() || updatedTins.isNotEmpty() || tinsToDelete.isNotEmpty()

            val time = System.currentTimeMillis()

            if (actuallyUpdated) { itemsRepository.updateItem(details.copy(lastModified = time).toItem()) }

            compsToAdd.forEach {
                val componentId = itemsRepository.getComponentIdByName(it.componentName) ?: itemsRepository.insertComponent(it).toInt()
                itemsRepository.insertComponentsCrossRef(ItemsComponentsCrossRef(itemsId, componentId))
            }
            compsToRemove.forEach {
                itemsRepository.deleteComponentsCrossRef(ItemsComponentsCrossRef(itemsId, it.componentId))
            }

            flavorToAdd.forEach {
                val flavorId = itemsRepository.getFlavoringIdByName(it.flavoringName) ?: itemsRepository.insertFlavoring(it).toInt()
                itemsRepository.insertFlavoringCrossRef(ItemsFlavoringCrossRef(itemsId, flavorId))
            }
            flavorToRemove.forEach {
                itemsRepository.deleteFlavoringCrossRef(ItemsFlavoringCrossRef(itemsId, it.flavoringId))
            }

            tinsToDelete.forEach { itemsRepository.deleteTin(it) }
            delay(1.milliseconds)
            conflictingTins.forEach { blocker ->
                val tempTin = Tins(
                    tinId = blocker.tinId,
                    itemsId = blocker.itemsId,
                    tinLabel = "${blocker.tinLabel}_temp_${System.currentTimeMillis()}",
                    container = blocker.container,
                    tinQuantity = blocker.tinQuantity,
                    unit = blocker.unit,
                    manufactureDate = blocker.manufactureDate,
                    cellarDate = blocker.cellarDate,
                    openDate = blocker.openDate,
                    finished = blocker.finished,
                    lastModified = time
                )
                itemsRepository.updateTin(tempTin)
            }
            delay(1.milliseconds)
            updatedTins.forEach {
                itemsRepository.updateTin(it.copy(lastModified = time).toTin(itemsId))
            }
            delay(1.milliseconds)
            newTins.forEach {
                itemsRepository.insertTin(it.copy(lastModified = time).toTin(itemsId))
            }

            SyncStateManager.schedulingPaused = false
            if (actuallyUpdated) { itemsRepository.triggerUploadWorker() }
            EventBus.emit(ItemUpdatedEvent())
        }
    }

    suspend fun deleteItem() { itemsRepository.deleteItem(itemUiState.itemDetails.toItem()) }

}


data class ItemUpdatedEvent(val updatedEvent: Boolean = true)


fun ItemDetails.toOriginalItem(): OriginalItem {
    return OriginalItem(
        id = this.id,
        brand = this.brand.toCleanString(),
        blend = this.blend.toCleanString(),
        type = this.type,
        quantity = this.quantity,
        rating = this.rating,
        favorite = this.favorite,
        disliked = this.disliked,
        notes = this.notes.toCleanString(),
        subGenre = this.subGenre.toCleanString(),
        cut = this.cut.toCleanString(),
        inProduction = this.inProduction,
        syncTins = this.syncTins,
        lastModified = this.lastModified
    )
}

fun TinDetails.toOriginalTin(): OriginalTin {
    return OriginalTin(
        tinId = this.tinId,
        itemsId = this.itemsId,
        tinLabel = this.tinLabel.toCleanString(),
        container = this.container.toCleanString(),
        tinQuantity = this.tinQuantity,
        unit = this.unit,
        manufactureDate = this.manufactureDate,
        cellarDate = this.cellarDate,
        openDate = this.openDate,
        finished = this.finished,
        lastModified = this.lastModified
    )
}