package com.kelompok1.sabrinajuicemobile

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import com.kelompok1.sabrinajuicemobile.feature.cart.CartScreen
import com.kelompok1.sabrinajuicemobile.feature.checkout.CheckoutNotSentScreen
import com.kelompok1.sabrinajuicemobile.feature.checkout.CheckoutScreen
import com.kelompok1.sabrinajuicemobile.feature.menu.MenuScreen
import com.kelompok1.sabrinajuicemobile.feature.menu.mockMenuProducts

@Composable
fun CustomerApp() {
    val quantities = remember { mutableStateMapOf<String, Int>() }
    var currentPage by rememberSaveable { mutableStateOf("menu") }

    val quantitySnapshot = quantities.toMap()

    val cartProducts = mockMenuProducts.filter { product ->
        (quantitySnapshot[product.id] ?: 0) > 0
    }

    when (currentPage) {
        "cart" -> {
            CartScreen(
                products = cartProducts,
                quantities = quantitySnapshot,
                onBack = { currentPage = "menu" },
                onAdd = { productId ->
                    val current = quantities[productId] ?: 0
                    quantities[productId] = current + 1
                },
                onRemove = { productId ->
                    val current = quantities[productId] ?: 0

                    if (current <= 1) {
                        quantities.remove(productId)
                    } else {
                        quantities[productId] = current - 1
                    }
                },
                onCheckout = { currentPage = "checkout" }
            )
        }

        "checkout" -> {
            CheckoutScreen(
                products = cartProducts,
                quantities = quantitySnapshot,
                onBack = { currentPage = "cart" },
                onContinue = {
                    // Hanya menampilkan pemberitahuan lokal.
                    // Tidak mengirim data ke backend atau membuat pesanan.
                    currentPage = "not-sent"
                }
            )
        }

        "not-sent" -> {
            CheckoutNotSentScreen(
                onBackToCart = { currentPage = "cart" },
                onBackToMenu = { currentPage = "menu" }
            )
        }

        else -> {
            MenuScreen(
                quantities = quantitySnapshot,
                onAdd = { productId ->
                    val current = quantities[productId] ?: 0
                    quantities[productId] = current + 1
                },
                onRemove = { productId ->
                    val current = quantities[productId] ?: 0

                    if (current <= 1) {
                        quantities.remove(productId)
                    } else {
                        quantities[productId] = current - 1
                    }
                },
                onOpenCart = { currentPage = "cart" }
            )
        }
    }
}