package com.example.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.local.CartItemEntity
import com.example.data.local.ProductCategory
import com.example.data.local.ProductEntity
import com.example.data.local.StoreSettingsEntity
import com.example.data.local.UrjavrikshDatabase
import com.example.data.local.WarrantyRecordEntity
import com.example.data.repository.StoreRepository
import com.example.ui.strings.AppLanguage
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

enum class MainTab { HOME, SHOP, WARRANTY, CART, SUPPORT }

sealed interface AppScreen {
    data object Main : AppScreen
    data class ProductDetail(val productId: String) : AppScreen
    data object Admin : AppScreen
}

sealed interface WarrantyLookupState {
    data object Idle : WarrantyLookupState
    data object Loading : WarrantyLookupState
    data class Found(val record: WarrantyRecordEntity) : WarrantyLookupState
    data class NotFound(val serial: String) : WarrantyLookupState
}

data class CartEntry(
    val product: ProductEntity,
    val quantity: Int
) {
    val lineTotalInr: Int get() = product.priceInr * quantity
}

class StoreViewModel(application: Application) : AndroidViewModel(application) {
    private val db = UrjavrikshDatabase.getInstance(application)
    private val repository = StoreRepository(
        productDao = db.productDao(),
        cartDao = db.cartDao(),
        warrantyDao = db.warrantyDao(),
        settingsDao = db.storeSettingsDao()
    )

    val products: StateFlow<List<ProductEntity>> = repository.products.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    val settings: StateFlow<StoreSettingsEntity> = repository.settings.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = StoreSettingsEntity()
    )

    val warranties: StateFlow<List<WarrantyRecordEntity>> = repository.warranties.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    val cartEntries: StateFlow<List<CartEntry>> = combine(
        repository.cartItems,
        repository.products
    ) { items: List<CartItemEntity>, prods: List<ProductEntity> ->
        val prodMap = prods.associateBy { it.id }
        items.mapNotNull { item ->
            prodMap[item.productId]?.let { CartEntry(it, item.quantity) }
        }
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    val cartCount: StateFlow<Int> = cartEntries.combine(MutableStateFlow(0)) { entries, _ ->
        entries.sumOf { it.quantity }
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = 0
    )

    private val _language = MutableStateFlow(AppLanguage.EN)
    val language: StateFlow<AppLanguage> = _language.asStateFlow()

    private val _activeTab = MutableStateFlow(MainTab.HOME)
    val activeTab: StateFlow<MainTab> = _activeTab.asStateFlow()

    private val _screen = MutableStateFlow<AppScreen>(AppScreen.Main)
    val screen: StateFlow<AppScreen> = _screen.asStateFlow()

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    private val _selectedCategory = MutableStateFlow<ProductCategory?>(null)
    val selectedCategory: StateFlow<ProductCategory?> = _selectedCategory.asStateFlow()

    private val _warrantyState = MutableStateFlow<WarrantyLookupState>(WarrantyLookupState.Idle)
    val warrantyState: StateFlow<WarrantyLookupState> = _warrantyState.asStateFlow()

    private val _sheetSyncInProgress = MutableStateFlow(false)
    val sheetSyncInProgress: StateFlow<Boolean> = _sheetSyncInProgress.asStateFlow()

    private val _snackbarEvents = MutableSharedFlow<String>(extraBufferCapacity = 4)
    val snackbarEvents = _snackbarEvents.asSharedFlow()

    init {
        viewModelScope.launch {
            repository.ensureSeeded()
        }
    }

    fun toggleLanguage() {
        _language.value = if (_language.value == AppLanguage.EN) AppLanguage.HI else AppLanguage.EN
    }

    fun selectTab(tab: MainTab) {
        _activeTab.value = tab
        _screen.value = AppScreen.Main
    }

    fun openProduct(productId: String) {
        _screen.value = AppScreen.ProductDetail(productId)
    }

    fun openCategoryInShop(category: ProductCategory?) {
        _selectedCategory.value = category
        _activeTab.value = MainTab.SHOP
        _screen.value = AppScreen.Main
    }

    fun openAdmin() {
        _screen.value = AppScreen.Admin
    }

    fun navigateBack() {
        _screen.value = AppScreen.Main
    }

    fun updateSearchQuery(query: String) {
        _searchQuery.value = query
    }

    fun selectCategory(category: ProductCategory?) {
        _selectedCategory.value = category
    }

    fun addToCart(product: ProductEntity, openCartAfter: Boolean = false) {
        viewModelScope.launch {
            repository.addToCart(product.id, 1)
            if (openCartAfter) {
                _activeTab.value = MainTab.CART
                _screen.value = AppScreen.Main
            } else {
                val msg = if (_language.value == AppLanguage.EN) {
                    "Added ${product.name.take(28)}... to Cart"
                } else {
                    "कार्ट में जोड़ दिया गया"
                }
                _snackbarEvents.emit(msg)
            }
        }
    }

    fun updateCartQuantity(productId: String, newQty: Int) {
        viewModelScope.launch {
            repository.setCartQuantity(productId, newQty)
        }
    }

    fun removeFromCart(productId: String) {
        viewModelScope.launch {
            repository.removeFromCart(productId)
        }
    }

    fun clearCart() {
        viewModelScope.launch {
            repository.clearCart()
        }
    }

    fun verifyWarranty(serial: String) {
        val clean = serial.trim().uppercase()
        if (clean.isEmpty()) return
        viewModelScope.launch {
            _warrantyState.value = WarrantyLookupState.Loading
            val match = repository.lookupWarranty(clean)
            _warrantyState.value = if (match != null) {
                WarrantyLookupState.Found(match)
            } else {
                WarrantyLookupState.NotFound(clean)
            }
        }
    }

    fun resetWarrantyLookup() {
        _warrantyState.value = WarrantyLookupState.Idle
    }

    // Admin actions
    fun saveProduct(product: ProductEntity) {
        viewModelScope.launch {
            repository.saveProduct(product)
            _snackbarEvents.emit("Product updated: ₹${product.priceInr}")
        }
    }

    fun saveSettings(updated: StoreSettingsEntity) {
        viewModelScope.launch {
            repository.saveSettings(updated)
            _snackbarEvents.emit("Store settings saved")
        }
    }

    fun saveWarranty(record: WarrantyRecordEntity) {
        viewModelScope.launch {
            repository.saveWarranty(record)
            _snackbarEvents.emit("Warranty saved: ${record.serialNumber.uppercase()}")
        }
    }

    fun deleteWarranty(serial: String) {
        viewModelScope.launch {
            repository.deleteWarranty(serial)
            _snackbarEvents.emit("Removed $serial")
        }
    }

    fun syncGoogleSheet(url: String) {
        viewModelScope.launch {
            _sheetSyncInProgress.value = true
            val res = repository.syncWarrantiesFromGoogleSheetCsv(url)
            _sheetSyncInProgress.value = false
            res.onSuccess { count ->
                _snackbarEvents.emit("Synced $count warranty records from Sheet")
            }.onFailure { err ->
                _snackbarEvents.emit(err.message ?: "Sheet sync failed")
            }
        }
    }

    fun showMessage(msg: String) {
        viewModelScope.launch {
            _snackbarEvents.emit(msg)
        }
    }
}
