package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.Crossfade
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ui.components.UrjavrikshBottomBar
import com.example.ui.screens.AdminScreen
import com.example.ui.screens.CartCheckoutScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.ProductDetailScreen
import com.example.ui.screens.ShopScreen
import com.example.ui.screens.SupportScreen
import com.example.ui.screens.WarrantyScreen
import com.example.ui.strings.stringsFor
import com.example.ui.theme.UrjavrikshTheme
import com.example.ui.viewmodel.AppScreen
import com.example.ui.viewmodel.MainTab
import com.example.ui.viewmodel.StoreViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            UrjavrikshTheme {
                UrjavrikshApp()
            }
        }
    }
}

@Composable
private fun UrjavrikshApp(vm: StoreViewModel = viewModel()) {
    val products by vm.products.collectAsStateWithLifecycle()
    val settings by vm.settings.collectAsStateWithLifecycle()
    val warranties by vm.warranties.collectAsStateWithLifecycle()
    val cartEntries by vm.cartEntries.collectAsStateWithLifecycle()
    val cartCount by vm.cartCount.collectAsStateWithLifecycle()
    val language by vm.language.collectAsStateWithLifecycle()
    val activeTab by vm.activeTab.collectAsStateWithLifecycle()
    val screen by vm.screen.collectAsStateWithLifecycle()
    val searchQuery by vm.searchQuery.collectAsStateWithLifecycle()
    val selectedCategory by vm.selectedCategory.collectAsStateWithLifecycle()
    val warrantyState by vm.warrantyState.collectAsStateWithLifecycle()
    val sheetSyncInProgress by vm.sheetSyncInProgress.collectAsStateWithLifecycle()

    val strings = remember(language) { stringsFor(language) }
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(Unit) {
        vm.snackbarEvents.collect { msg ->
            snackbarHostState.showSnackbar(msg)
        }
    }

    when (val current = screen) {
        is AppScreen.ProductDetail -> {
            val product = products.find { it.id == current.productId }
            if (product != null) {
                ProductDetailScreen(
                    product = product,
                    settings = settings,
                    language = language,
                    strings = strings,
                    onBack = vm::navigateBack,
                    onAddToCart = { vm.addToCart(product, openCartAfter = false) },
                    onBuyNow = { vm.addToCart(product, openCartAfter = true) }
                )
            } else {
                vm.navigateBack()
            }
        }

        AppScreen.Admin -> {
            AdminScreen(
                products = products,
                settings = settings,
                warranties = warranties,
                sheetSyncInProgress = sheetSyncInProgress,
                onBack = vm::navigateBack,
                onSaveProduct = vm::saveProduct,
                onSaveSettings = vm::saveSettings,
                onSaveWarranty = vm::saveWarranty,
                onDeleteWarranty = vm::deleteWarranty,
                onSyncSheet = vm::syncGoogleSheet
            )
        }

        AppScreen.Main -> {
            Scaffold(
                modifier = Modifier.fillMaxSize(),
                contentWindowInsets = WindowInsets.statusBars,
                snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
                bottomBar = {
                    UrjavrikshBottomBar(
                        activeTab = activeTab,
                        cartCount = cartCount,
                        strings = strings,
                        onSelectTab = vm::selectTab
                    )
                }
            ) { innerPadding ->
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                ) {
                    Crossfade(targetState = activeTab, label = "main_tabs") { tab ->
                        when (tab) {
                            MainTab.HOME -> HomeScreen(
                                products = products,
                                settings = settings,
                                strings = strings,
                                language = language,
                                onToggleLanguage = vm::toggleLanguage,
                                onSearchClick = { vm.openCategoryInShop(null) },
                                onCategoryClick = { vm.openCategoryInShop(it) },
                                onOpenProduct = vm::openProduct,
                                onBuyNow = { vm.addToCart(it, openCartAfter = true) },
                                onOpenAdmin = vm::openAdmin
                            )

                            MainTab.SHOP -> ShopScreen(
                                products = products,
                                settings = settings,
                                searchQuery = searchQuery,
                                selectedCategory = selectedCategory,
                                language = language,
                                strings = strings,
                                onSearchChange = vm::updateSearchQuery,
                                onSelectCategory = vm::selectCategory,
                                onOpenProduct = vm::openProduct,
                                onAddToCart = { vm.addToCart(it, openCartAfter = false) },
                                onBuyNow = { vm.addToCart(it, openCartAfter = true) }
                            )

                            MainTab.WARRANTY -> WarrantyScreen(
                                warrantyState = warrantyState,
                                allWarranties = warranties,
                                settings = settings,
                                strings = strings,
                                onVerify = vm::verifyWarranty,
                                onReset = vm::resetWarrantyLookup
                            )

                            MainTab.CART -> CartCheckoutScreen(
                                cartEntries = cartEntries,
                                settings = settings,
                                language = language,
                                strings = strings,
                                onUpdateQty = vm::updateCartQuantity,
                                onRemoveItem = vm::removeFromCart,
                                onBrowseProducts = { vm.selectTab(MainTab.SHOP) },
                                onShowMessage = vm::showMessage
                            )

                            MainTab.SUPPORT -> SupportScreen(
                                settings = settings,
                                language = language,
                                strings = strings,
                                onOpenAdmin = vm::openAdmin
                            )
                        }
                    }
                }
            }
        }
    }
}
