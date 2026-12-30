package com.lemefamilia.mercado.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.lemefamilia.mercado.data.FavoriteEntity
import com.lemefamilia.mercado.data.ItemEntity
import com.lemefamilia.mercado.data.MarketEntity
import com.lemefamilia.mercado.data.MercadoDao
import com.lemefamilia.mercado.data.PurchaseEntity
import com.lemefamilia.mercado.data.PurchaseItemEntity
import com.lemefamilia.mercado.data.ShoppingSessionEntity
import com.lemefamilia.mercado.domain.AisleOrder
import com.lemefamilia.mercado.domain.CartItemCalc
import com.lemefamilia.mercado.domain.ItemStatus
import com.lemefamilia.mercado.domain.MercadoCalculo
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class DuplicatePrompt(
    val existing: ItemEntity,
    val addedQty: Double
)

data class MercadoUiState(
    val items: List<ItemEntity> = emptyList(),
    val markets: List<MarketEntity> = emptyList(),
    val favorites: List<FavoriteEntity> = emptyList(),
    val activeSession: ShoppingSessionEntity? = null,
    val purchases: List<PurchaseEntity> = emptyList(),
    val purchaseItems: List<PurchaseItemEntity> = emptyList(),
    val activeUser: String = "André", // André or Francielly
    val searchQuery: String = "",
    val selectedPriorityFilter: String? = null
)

class MercadoViewModel(private val dao: MercadoDao) : ViewModel() {

    private val _activeUser = MutableStateFlow("André")
    private val _searchQuery = MutableStateFlow("")
    private val _priorityFilter = MutableStateFlow<String?>(null)
    val duplicatePrompt = MutableStateFlow<DuplicatePrompt?>(null)

    val uiState: StateFlow<MercadoUiState> = combine(
        dao.observeActiveItems(),
        dao.observeMarkets(),
        dao.observeFavorites(),
        dao.observeActiveSession(),
        dao.observePurchases(),
        dao.observeAllPurchaseItems(),
        _activeUser,
        _searchQuery,
        _priorityFilter
    ) { arr ->
        @Suppress("UNCHECKED_CAST")
        MercadoUiState(
            items = arr[0] as List<ItemEntity>,
            markets = arr[1] as List<MarketEntity>,
            favorites = arr[2] as List<FavoriteEntity>,
            activeSession = arr[3] as ShoppingSessionEntity?,
            purchases = arr[4] as List<PurchaseEntity>,
            purchaseItems = arr[5] as List<PurchaseItemEntity>,
            activeUser = arr[6] as String,
            searchQuery = arr[7] as String,
            selectedPriorityFilter = arr[8] as String?
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), MercadoUiState())

    fun setSearch(q: String) {
        _searchQuery.value = q
    }

    fun setPriorityFilter(p: String?) {
        _priorityFilter.value = if (_priorityFilter.value == p) null else p
    }

    fun switchUser() {
        _activeUser.value = if (_activeUser.value == "André") "Francielly" else "André"
    }

    fun addItem(
        name: String,
        quantity: Double,
        unit: String,
        brand: String?,
        sizeText: String?,
        priority: String,
        category: String,
        toWeigh: Boolean
    ) {
        val cleanName = name.trim()
        if (cleanName.isEmpty()) return
        val key = MercadoCalculo.normalizeKey(cleanName)
        viewModelScope.launch {
            val existing = dao.findPendingByNameKey(key)
            if (existing != null) {
                duplicatePrompt.value = DuplicatePrompt(existing, quantity)
                return@launch
            }
            val (sVal, sUnit) = parseSizeText(sizeText)
            val resolvedCategory = category.ifBlank { AisleOrder.suggestAisle(cleanName) }
            val hasSession = uiState.value.activeSession != null
            dao.upsertItem(
                ItemEntity(
                    name = cleanName,
                    nameKey = key,
                    brand = brand?.trim()?.ifEmpty { null },
                    sizeText = sizeText?.trim()?.ifEmpty { null },
                    sizeValue = sVal,
                    sizeUnit = sUnit,
                    quantity = quantity.coerceAtLeast(0.5),
                    unit = unit.ifBlank { "un" },
                    priority = priority,
                    category = resolvedCategory,
                    toWeigh = toWeigh,
                    status = "pending",
                    addedBy = _activeUser.value,
                    addedDuringSession = hasSession
                )
            )
        }
    }

    fun confirmSumDuplicate() {
        val prompt = duplicatePrompt.value ?: return
        duplicatePrompt.value = null
        viewModelScope.launch {
            dao.updateItem(
                prompt.existing.copy(
                    quantity = prompt.existing.quantity + prompt.addedQty,
                    updatedAt = System.currentTimeMillis()
                )
            )
        }
    }

    fun dismissDuplicate() {
        duplicatePrompt.value = null
    }

    fun updateItem(item: ItemEntity) {
        viewModelScope.launch {
            val (sVal, sUnit) = parseSizeText(item.sizeText)
            dao.upsertItem(
                item.copy(
                    nameKey = MercadoCalculo.normalizeKey(item.name),
                    sizeValue = sVal,
                    sizeUnit = sUnit,
                    updatedAt = System.currentTimeMillis()
                )
            )
        }
    }

    fun changeQuantity(item: ItemEntity, delta: Double) {
        val newQty = (item.quantity + delta).coerceAtLeast(1.0)
        viewModelScope.launch {
            dao.updateItem(item.copy(quantity = newQty, updatedAt = System.currentTimeMillis()))
        }
    }

    fun deleteItem(item: ItemEntity) {
        viewModelScope.launch {
            dao.softDeleteItem(item.id)
        }
    }

    fun toggleFavorite(item: ItemEntity) {
        viewModelScope.launch {
            val existing = dao.findFavoriteByKey(item.nameKey)
            if (existing != null) {
                dao.deleteFavoriteByKey(item.nameKey)
            } else {
                dao.upsertFavorite(
                    FavoriteEntity(
                        nameKey = item.nameKey,
                        name = item.name,
                        brand = item.brand,
                        sizeText = item.sizeText,
                        category = item.category,
                        defaultQuantity = item.quantity,
                        unit = item.unit,
                        toWeigh = item.toWeigh
                    )
                )
            }
        }
    }

    fun markAddedDuringSessionSeen(item: ItemEntity) {
        viewModelScope.launch {
            dao.updateItem(item.copy(addedDuringSession = false, updatedAt = System.currentTimeMillis()))
        }
    }

    fun startSession(marketName: String) {
        viewModelScope.launch {
            dao.upsertSession(
                ShoppingSessionEntity(
                    startedBy = _activeUser.value,
                    marketName = marketName.ifBlank { "Supermercado Sampaio" }
                )
            )
        }
    }

    fun pickItem(item: ItemEntity, unitPriceCents: Int?, weightKg: Double?) {
        viewModelScope.launch {
            dao.updateItem(
                item.copy(
                    status = "picked",
                    unitPriceCents = unitPriceCents,
                    weightKg = weightKg,
                    notFoundDate = null,
                    updatedAt = System.currentTimeMillis()
                )
            )
        }
    }

    fun markNotFound(item: ItemEntity) {
        viewModelScope.launch {
            dao.updateItem(
                item.copy(
                    status = "not_found",
                    unitPriceCents = null,
                    weightKg = null,
                    notFoundDate = System.currentTimeMillis(),
                    updatedAt = System.currentTimeMillis()
                )
            )
        }
    }

    fun unpickItem(item: ItemEntity) {
        viewModelScope.launch {
            dao.updateItem(
                item.copy(
                    status = "pending",
                    unitPriceCents = null,
                    weightKg = null,
                    updatedAt = System.currentTimeMillis()
                )
            )
        }
    }

    fun closePurchase(
        marketName: String,
        receiptTotalCents: Int,
        receiptPhotoUri: String? = null,
        receiptStatus: String = "none"
    ) {
        viewModelScope.launch {
            val activeItems = uiState.value.items
            val pickedItems = activeItems.filter { it.status == "picked" }
            val calcSummary = MercadoCalculo.calculateCart(
                activeItems.map {
                    CartItemCalc(
                        id = it.id,
                        quantity = it.quantity,
                        toWeigh = it.toWeigh,
                        status = ItemStatus.fromKey(it.status),
                        unitPriceCents = it.unitPriceCents,
                        weightKg = it.weightKg
                    )
                }
            )
            val purchase = PurchaseEntity(
                marketName = marketName.ifBlank { "Mercado" },
                purchasedAt = System.currentTimeMillis(),
                receiptTotalCents = receiptTotalCents,
                cartTotalCents = calcSummary.totalCents,
                receiptPhotoUri = receiptPhotoUri,
                receiptStatus = receiptStatus
            )
            dao.upsertPurchase(purchase)

            // Only record price history for items with an explicit user-confirmed price.
            val pItems = pickedItems.mapNotNull { item ->
                val priceCents = item.unitPriceCents ?: return@mapNotNull null
                val totalCents = if (item.toWeigh) {
                    val w = item.weightKg ?: return@mapNotNull null
                    (w * priceCents).toInt()
                } else {
                    (item.quantity * priceCents).toInt()
                }
                val norm = MercadoCalculo.normalizedPrice(
                    unitPriceCents = priceCents,
                    sizeValue = item.sizeValue,
                    sizeUnit = item.sizeUnit,
                    weightKg = item.weightKg
                )
                PurchaseItemEntity(
                    purchaseId = purchase.id,
                    name = item.name,
                    nameKey = item.nameKey,
                    brand = item.brand,
                    sizeText = item.sizeText,
                    sizeValue = item.sizeValue,
                    sizeUnit = item.sizeUnit,
                    quantity = item.quantity,
                    unit = item.unit,
                    unitPriceCents = priceCents,
                    weightKg = item.weightKg,
                    totalCents = totalCents,
                    normalizedPriceCents = norm.priceCents,
                    normalizedUnit = norm.unit
                )
            }
            if (pItems.isNotEmpty()) {
                dao.insertPurchaseItems(pItems)
            }

            // Picked items leave the list; pending & not_found stay!
            val now = System.currentTimeMillis()
            pickedItems.forEach { dao.softDeleteItem(it.id, now) }

            // Finish active session
            uiState.value.activeSession?.let { s ->
                dao.upsertSession(s.copy(finishedAt = now))
            }
        }
    }

    fun deletePurchase(purchaseId: String) {
        viewModelScope.launch {
            dao.deletePurchaseItemsByPurchase(purchaseId)
            dao.deletePurchase(purchaseId)
        }
    }

    fun repeatLastPurchase() {
        viewModelScope.launch {
            val last = dao.getLatestPurchase() ?: return@launch
            val items = dao.getItemsForPurchase(last.id)
            items.forEach { p ->
                val existing = dao.findPendingByNameKey(p.nameKey)
                if (existing == null) {
                    dao.upsertItem(
                        ItemEntity(
                            name = p.name,
                            nameKey = p.nameKey,
                            brand = p.brand,
                            sizeText = p.sizeText,
                            sizeValue = p.sizeValue,
                            sizeUnit = p.sizeUnit,
                            quantity = p.quantity,
                            unit = p.unit,
                            priority = "comprar",
                            category = AisleOrder.suggestAisle(p.name),
                            toWeigh = p.weightKg != null,
                            status = "pending",
                            addedBy = _activeUser.value
                        )
                    )
                }
            }
        }
    }

    fun addFromFavorite(fav: FavoriteEntity) {
        addItem(
            name = fav.name,
            quantity = fav.defaultQuantity,
            unit = fav.unit,
            brand = fav.brand,
            sizeText = fav.sizeText,
            priority = "comprar",
            category = fav.category,
            toWeigh = fav.toWeigh
        )
    }

    private fun parseSizeText(sizeText: String?): Pair<Double?, String?> {
        if (sizeText.isNullOrBlank()) return null to null
        val match = Regex("([0-9]+(?:[.,][0-9]+)?)\\s*(kg|g|l|ml|un)", RegexOption.IGNORE_CASE)
            .find(sizeText) ?: return null to null
        val value = match.groupValues[1].replace(",", ".").toDoubleOrNull()
        val unit = match.groupValues[2].lowercase()
        return value to unit
    }

    class Factory(private val dao: MercadoDao) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return MercadoViewModel(dao) as T
        }
    }
}
