package com.kelompok1.sabrinajuicemobile

import android.util.Log
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import com.kelompok1.sabrinajuicemobile.data.repository.MenuRepository
import com.kelompok1.sabrinajuicemobile.domain.model.MenuProduct
import com.kelompok1.sabrinajuicemobile.feature.cart.CartScreen
import com.kelompok1.sabrinajuicemobile.feature.checkout.CheckoutScreen
import com.kelompok1.sabrinajuicemobile.feature.checkout.OrderConfirmationScreen
import com.kelompok1.sabrinajuicemobile.feature.menu.MenuScreen
import com.kelompok1.sabrinajuicemobile.feature.menu.mockMenuProducts
import com.kelompok1.sabrinajuicemobile.feature.orderstatus.LocalOrder
import com.kelompok1.sabrinajuicemobile.feature.orderstatus.LocalOrderItem
import com.kelompok1.sabrinajuicemobile.feature.orderstatus.OrderStatusScreen

@Composable
fun CustomerApp() {
    val menuRepository = remember { MenuRepository() }
    var menuLoadState by remember {
        mutableStateOf<MenuLoadState>(MenuLoadState.Loading)
    }
    var usingDemoProducts by rememberSaveable { mutableStateOf(false) }
    var retryCount by remember { mutableIntStateOf(0) }

    LaunchedEffect(menuRepository, retryCount) {
        menuLoadState = MenuLoadState.Loading
        menuLoadState = loadMenuState(menuRepository)
    }

    val activeProducts = when (val state = menuLoadState) {
        is MenuLoadState.Loaded -> state.products
        is MenuLoadState.Failed -> if (usingDemoProducts) mockMenuProducts else emptyList()
        MenuLoadState.Loading -> emptyList()
    }
    val menuErrorMessage = (menuLoadState as? MenuLoadState.Failed)?.message
    val menuIsLoading = menuLoadState is MenuLoadState.Loading
    val menuDataSourceLabel = when {
        usingDemoProducts -> "DEMO LOKAL"
        menuLoadState is MenuLoadState.Loaded -> "DATA API"
        else -> null
    }
    val retryMenu: () -> Unit = {
        usingDemoProducts = false
        retryCount += 1
    }

    val quantities = remember { mutableStateMapOf<String, Int>() }

    var currentPage by rememberSaveable {
        mutableStateOf("menu")
    }

    var localOrder by remember {
        mutableStateOf<LocalOrder?>(null)
    }

    val quantitySnapshot = quantities.toMap()

    val cartProducts = activeProducts.filter { product ->
        (quantitySnapshot[product.id] ?: 0) > 0
    }

    val addProduct: (String) -> Unit = { productId ->
        val current = quantities[productId] ?: 0
        quantities[productId] = current + 1
    }

    val removeProduct: (String) -> Unit = { productId ->
        val current = quantities[productId] ?: 0

        if (current <= 1) {
            quantities.remove(productId)
        } else {
            quantities[productId] = current - 1
        }
    }

    when (currentPage) {
        "cart" -> {
            CartScreen(
                products = cartProducts,
                quantities = quantitySnapshot,
                onBack = { currentPage = "menu" },
                onAdd = addProduct,
                onRemove = removeProduct,
                onCheckout = { currentPage = "checkout" }
            )
        }

        "checkout" -> {
            CheckoutScreen(
                products = cartProducts,
                quantities = quantitySnapshot,
                onBack = { currentPage = "cart" },
                onSubmit = { customerName, whatsappNumber, note ->
                    val orderItems = cartProducts.map { product ->
                        LocalOrderItem(
                            productId = product.id,
                            productName = product.name,
                            quantity = quantitySnapshot[product.id] ?: 0,
                            unitPriceRupiah = product.priceRupiah
                        )
                    }

                    val totalRupiah = orderItems.sumOf { item ->
                        item.quantity * item.unitPriceRupiah
                    }

                    localOrder = LocalOrder(
                        demoReference = "SIMULASI-001",
                        customerName = customerName,
                        whatsappNumber = whatsappNumber,
                        note = note,
                        items = orderItems,
                        totalRupiah = totalRupiah
                    )

                    // Keranjang dikosongkan setelah pratinjau konfirmasi lokal dibuat.
                    quantities.clear()
                    currentPage = "confirmation"
                }
            )
        }

        "confirmation" -> {
            val order = localOrder

            if (order == null) {
                CustomerMenuRoute(
                    products = activeProducts,
                    quantities = quantitySnapshot,
                    isLoading = menuIsLoading,
                    errorMessage = menuErrorMessage,
                    dataSourceLabel = menuDataSourceLabel,
                    onRetry = retryMenu,
                    onUseDemoData = { usingDemoProducts = true },
                    onAdd = addProduct,
                    onRemove = removeProduct,
                    onOpenCart = { currentPage = "cart" }
                )
            } else {
                OrderConfirmationScreen(
                    order = order,
                    onViewStatus = { currentPage = "status" },
                    onBackToMenu = { currentPage = "menu" }
                )
            }
        }

        "status" -> {
            val order = localOrder

            if (order == null) {
                CustomerMenuRoute(
                    products = activeProducts,
                    quantities = quantitySnapshot,
                    isLoading = menuIsLoading,
                    errorMessage = menuErrorMessage,
                    dataSourceLabel = menuDataSourceLabel,
                    onRetry = retryMenu,
                    onUseDemoData = { usingDemoProducts = true },
                    onAdd = addProduct,
                    onRemove = removeProduct,
                    onOpenCart = { currentPage = "cart" }
                )
            } else {
                OrderStatusScreen(
                    order = order,
                    onBackToConfirmation = {
                        currentPage = "confirmation"
                    },
                    onBackToMenu = {
                        currentPage = "menu"
                    }
                )
            }
        }

        else -> {
            CustomerMenuRoute(
                products = activeProducts,
                quantities = quantitySnapshot,
                isLoading = menuIsLoading,
                errorMessage = menuErrorMessage,
                dataSourceLabel = menuDataSourceLabel,
                onRetry = retryMenu,
                onUseDemoData = { usingDemoProducts = true },
                onAdd = addProduct,
                onRemove = removeProduct,
                onOpenCart = { currentPage = "cart" }
            )
        }
    }
}

private sealed interface MenuLoadState {
    data object Loading : MenuLoadState
    data class Loaded(val products: List<MenuProduct>) : MenuLoadState
    data class Failed(val message: String) : MenuLoadState
}

private suspend fun loadMenuState(repository: MenuRepository): MenuLoadState {
    return try {
        MenuLoadState.Loaded(repository.getProducts())
    } catch (cancellation: kotlinx.coroutines.CancellationException) {
        throw cancellation
    } catch (error: Exception) {
        Log.e("MenuLoad", "Katalog gagal dimuat", error)
        MenuLoadState.Failed("Periksa koneksi internet, lalu coba muat ulang menu.")
    }
}

@Composable
private fun CustomerMenuRoute(
    products: List<MenuProduct>,
    quantities: Map<String, Int>,
    isLoading: Boolean,
    errorMessage: String?,
    dataSourceLabel: String?,
    onRetry: () -> Unit,
    onUseDemoData: () -> Unit,
    onAdd: (String) -> Unit,
    onRemove: (String) -> Unit,
    onOpenCart: () -> Unit
) {
    MenuScreen(
        products = products,
        quantities = quantities,
        isLoading = isLoading,
        errorMessage = errorMessage,
        dataSourceLabel = dataSourceLabel,
        onRetry = onRetry,
        onUseDemoData = onUseDemoData,
        onAdd = onAdd,
        onRemove = onRemove,
        onOpenCart = onOpenCart
    )
}
