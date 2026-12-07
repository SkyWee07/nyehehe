package com.kelompok1.sabrinajuicemobile

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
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
    val quantities = remember { mutableStateMapOf<String, Int>() }

    var currentPage by rememberSaveable {
        mutableStateOf("menu")
    }

    var localOrder by remember {
        mutableStateOf<LocalOrder?>(null)
    }

    val quantitySnapshot = quantities.toMap()

    val cartProducts = mockMenuProducts.filter { product ->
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
                    quantities = quantitySnapshot,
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
                    quantities = quantitySnapshot,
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
                quantities = quantitySnapshot,
                onAdd = addProduct,
                onRemove = removeProduct,
                onOpenCart = { currentPage = "cart" }
            )
        }
    }
}

@Composable
private fun CustomerMenuRoute(
    quantities: Map<String, Int>,
    onAdd: (String) -> Unit,
    onRemove: (String) -> Unit,
    onOpenCart: () -> Unit
) {
    MenuScreen(
        quantities = quantities,
        onAdd = onAdd,
        onRemove = onRemove,
        onOpenCart = onOpenCart
    )
}