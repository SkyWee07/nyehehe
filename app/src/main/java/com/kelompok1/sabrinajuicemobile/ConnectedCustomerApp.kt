package com.kelompok1.sabrinajuicemobile

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import com.kelompok1.sabrinajuicemobile.data.local.SecureTokenStore
import com.kelompok1.sabrinajuicemobile.data.remote.CustomerProfileDto
import com.kelompok1.sabrinajuicemobile.data.remote.OrderDto
import com.kelompok1.sabrinajuicemobile.data.remote.PaymentInfoDto
import com.kelompok1.sabrinajuicemobile.data.repository.CustomerRepository
import com.kelompok1.sabrinajuicemobile.data.repository.MenuRepository
import com.kelompok1.sabrinajuicemobile.domain.model.MenuProduct
import com.kelompok1.sabrinajuicemobile.feature.auth.AuthScreen
import com.kelompok1.sabrinajuicemobile.feature.cart.CartScreen
import com.kelompok1.sabrinajuicemobile.feature.checkout.ConnectedCheckoutScreen
import com.kelompok1.sabrinajuicemobile.feature.checkout.ConnectedOrderConfirmationScreen
import com.kelompok1.sabrinajuicemobile.feature.checkout.ConnectedOrderStatusScreen
import com.kelompok1.sabrinajuicemobile.feature.menu.MenuScreen
import com.kelompok1.sabrinajuicemobile.feature.menu.mockMenuProducts
import com.kelompok1.sabrinajuicemobile.feature.orderstatus.LocalOrder
import com.kelompok1.sabrinajuicemobile.feature.orderstatus.OrderHistoryScreen
import com.kelompok1.sabrinajuicemobile.feature.orderstatus.toLocalOrder
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch
import java.util.UUID

@Composable
fun ConnectedCustomerApp() {
    val context = LocalContext.current.applicationContext
    val tokenStore = remember { SecureTokenStore(context) }
    val menuRepository = remember { MenuRepository() }
    val customerRepository = remember { CustomerRepository(tokenStore) }
    val coroutineScope = rememberCoroutineScope()

    var menuState by remember { mutableStateOf<ConnectedMenuState>(ConnectedMenuState.Loading) }
    var retryCount by remember { mutableIntStateOf(0) }
    var usingDemoProducts by rememberSaveable { mutableStateOf(false) }
    var hasSession by remember { mutableStateOf(tokenStore.readToken() != null) }
    var profile by remember { mutableStateOf<CustomerProfileDto?>(null) }
    var currentPage by rememberSaveable { mutableStateOf("menu") }
    var authReturnPage by rememberSaveable { mutableStateOf("menu") }
    var authLoading by remember { mutableStateOf(false) }
    var authError by remember { mutableStateOf<String?>(null) }
    var logoutLoading by remember { mutableStateOf(false) }
    var orderSubmitting by remember { mutableStateOf(false) }
    var orderSubmitError by remember { mutableStateOf<String?>(null) }
    var pendingIdempotencyKey by remember { mutableStateOf<String?>(null) }
    var paymentMethod by rememberSaveable { mutableStateOf("cash") }
    var historyOrders by remember { mutableStateOf<List<OrderDto>>(emptyList()) }
    var historyLoading by remember { mutableStateOf(false) }
    var historyError by remember { mutableStateOf<String?>(null) }
    var historyRefresh by remember { mutableIntStateOf(0) }
    var currentOrder by remember { mutableStateOf<LocalOrder?>(null) }
    var paymentInfo by remember { mutableStateOf<PaymentInfoDto?>(null) }
    var paymentLoading by remember { mutableStateOf(false) }
    var paymentError by remember { mutableStateOf<String?>(null) }
    var statusRefresh by remember { mutableIntStateOf(0) }
    var statusLoading by remember { mutableStateOf(false) }
    var statusError by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(menuRepository, retryCount) {
        menuState = ConnectedMenuState.Loading
        menuState = try {
            ConnectedMenuState.Loaded(menuRepository.getProducts())
        } catch (cancelled: CancellationException) {
            throw cancelled
        } catch (_: Exception) {
            ConnectedMenuState.Failed("Tidak dapat memuat katalog dari server. Periksa koneksi lalu coba lagi.")
        }
    }

    LaunchedEffect(currentPage, hasSession, historyRefresh) {
        if (currentPage == "history" && hasSession) {
            historyLoading = true
            historyError = null
            try {
                profile = customerRepository.getProfile()
                val response = customerRepository.getOrderHistory()
                historyOrders = response.pesanan.orEmpty()
            } catch (cancelled: CancellationException) {
                throw cancelled
            } catch (error: Exception) {
                historyError = error.message ?: "Riwayat pesanan tidak dapat dimuat."
            } finally {
                historyLoading = false
            }
        }
    }

    LaunchedEffect(currentPage, currentOrder?.orderId) {
        val orderId = currentOrder?.orderId ?: return@LaunchedEffect
        if (currentPage == "confirmation" && currentOrder?.paymentMethod == "qris") {
            paymentLoading = true
            paymentError = null
            try {
                paymentInfo = customerRepository.getPaymentInfo(orderId)
            } catch (cancelled: CancellationException) {
                throw cancelled
            } catch (error: Exception) {
                paymentError = error.message ?: "Informasi pembayaran QRIS tidak dapat dimuat."
            } finally {
                paymentLoading = false
            }
        }
    }

    LaunchedEffect(currentPage, currentOrder?.orderId, statusRefresh) {
        val orderId = currentOrder?.orderId ?: return@LaunchedEffect
        if (currentPage == "status") {
            statusLoading = true
            statusError = null
            try {
                val refreshed = customerRepository.getOrder(orderId)
                currentOrder = refreshed.toLocalOrder(profile)
                if (refreshed.paymentMethod == "qris") {
                    paymentInfo = customerRepository.getPaymentInfo(orderId)
                }
            } catch (cancelled: CancellationException) {
                throw cancelled
            } catch (error: Exception) {
                statusError = error.message ?: "Status pesanan tidak dapat dimuat."
            } finally {
                statusLoading = false
            }
        }
    }

    val quantities = remember { mutableStateMapOf<String, Int>() }
    val quantitySnapshot = quantities.toMap()
    val activeProducts = when (val state = menuState) {
        is ConnectedMenuState.Loaded -> state.products
        is ConnectedMenuState.Failed -> if (usingDemoProducts) mockMenuProducts else emptyList()
        ConnectedMenuState.Loading -> emptyList()
    }
    val menuError = (menuState as? ConnectedMenuState.Failed)?.message
    val menuLoading = menuState is ConnectedMenuState.Loading
    val dataSourceLabel = when {
        usingDemoProducts -> "DEMO LOKAL"
        menuState is ConnectedMenuState.Loaded -> "DATA API"
        else -> null
    }
    val cartProducts = activeProducts.filter { product -> (quantitySnapshot[product.id] ?: 0) > 0 }

    val addProduct: (String) -> Unit = { id -> quantities[id] = (quantities[id] ?: 0) + 1 }
    val removeProduct: (String) -> Unit = { id ->
        val quantity = quantities[id] ?: 0
        if (quantity <= 1) quantities.remove(id) else quantities[id] = quantity - 1
    }
    val openAuthFor: (String) -> Unit = { destination ->
        authReturnPage = destination
        authError = null
        currentPage = "auth"
    }

    when (currentPage) {
        "auth" -> AuthScreen(
            isLoading = authLoading,
            errorMessage = authError,
            onBack = { currentPage = if (authReturnPage == "checkout") "cart" else "menu" },
            onSubmit = { registering, username, password, name, whatsapp ->
                authLoading = true
                authError = null
                coroutineScope.launch {
                    try {
                        profile = if (registering) {
                            customerRepository.register(username, password, name, whatsapp)
                        } else {
                            customerRepository.login(username, password)
                        }
                        hasSession = true
                        currentPage = authReturnPage
                    } catch (cancelled: CancellationException) {
                        throw cancelled
                    } catch (error: Exception) {
                        authError = error.message ?: "Akun tidak dapat diproses."
                    } finally {
                        authLoading = false
                    }
                }
            }
        )

        "cart" -> CartScreen(
            products = cartProducts,
            quantities = quantitySnapshot,
            onBack = { currentPage = "menu" },
            onAdd = addProduct,
            onRemove = removeProduct,
            onCheckout = {
                if (hasSession && tokenStore.readToken() != null) {
                    orderSubmitError = null
                    currentPage = "checkout"
                } else {
                    hasSession = false
                    openAuthFor("checkout")
                }
            }
        )

        "checkout" -> ConnectedCheckoutScreen(
            products = cartProducts,
            quantities = quantitySnapshot,
            customerName = profile?.nama.orEmpty(),
            whatsappNumber = profile?.whatsappNumber.orEmpty(),
            paymentMethod = paymentMethod,
            onPaymentMethodChange = { paymentMethod = it },
            isSubmitting = orderSubmitting,
            submitError = orderSubmitError,
            onBack = { currentPage = "cart" },
            onSubmit = { note, selectedMethod ->
                if (!hasSession || tokenStore.readToken() == null) {
                    hasSession = false
                    openAuthFor("checkout")
                } else {
                    orderSubmitting = true
                    orderSubmitError = null
                    coroutineScope.launch {
                        try {
                            val key = pendingIdempotencyKey
                                ?: UUID.randomUUID().toString().replace("-", "").also { pendingIdempotencyKey = it }
                            val created = customerRepository.createOrder(
                                products = cartProducts,
                                quantities = quantitySnapshot,
                                paymentMethod = selectedMethod,
                                note = note,
                                idempotencyKey = key
                            )
                            currentOrder = created.toLocalOrder(profile)
                            pendingIdempotencyKey = null
                            paymentInfo = null
                            quantities.clear()
                            currentPage = "confirmation"
                        } catch (cancelled: CancellationException) {
                            throw cancelled
                        } catch (error: Exception) {
                            orderSubmitError = error.message ?: "Pesanan tidak dapat dikirim."
                        } finally {
                            orderSubmitting = false
                        }
                    }
                }
            }
        )

        "confirmation" -> currentOrder?.let { order ->
            ConnectedOrderConfirmationScreen(
                order = order,
                paymentInfo = paymentInfo,
                paymentLoading = paymentLoading,
                paymentError = paymentError,
                onViewStatus = { currentPage = "status" },
                onBackToMenu = { currentPage = "menu" },
                onViewHistory = { currentPage = "history" }
            )
        } ?: run { currentPage = "menu" }

        "status" -> currentOrder?.let { order ->
            ConnectedOrderStatusScreen(
                order = order,
                isRefreshing = statusLoading,
                errorMessage = statusError,
                onRefresh = { statusRefresh += 1 },
                onBackToConfirmation = { currentPage = "confirmation" },
                onBackToMenu = { currentPage = "menu" }
            )
        } ?: run { currentPage = "menu" }

        "history" -> OrderHistoryScreen(
            profile = profile,
            orders = historyOrders,
            isLoading = historyLoading,
            errorMessage = historyError,
            onBack = { currentPage = "menu" },
            onRefresh = { historyRefresh += 1 },
            onSelectOrder = { orderId ->
                historyOrders.firstOrNull { it.orderId == orderId }?.let { selected ->
                    currentOrder = selected.toLocalOrder(profile)
                    statusError = null
                    currentPage = "status"
                }
            },
            onLogout = {
                logoutLoading = true
                coroutineScope.launch {
                    try {
                        customerRepository.logout()
                    } catch (_: Exception) {
                        tokenStore.clearToken()
                    } finally {
                        hasSession = false
                        profile = null
                        historyOrders = emptyList()
                        currentOrder = null
                        currentPage = "menu"
                        logoutLoading = false
                    }
                }
            },
            isLoggingOut = logoutLoading
        )

        else -> {
            MenuScreen(
                products = activeProducts,
                quantities = quantitySnapshot,
                onAdd = addProduct,
                onRemove = removeProduct,
                onOpenCart = { currentPage = "cart" },
                isLoading = menuLoading,
                errorMessage = menuError,
                dataSourceLabel = dataSourceLabel,
                onRetry = {
                    usingDemoProducts = false
                    retryCount += 1
                },
                onUseDemoData = { usingDemoProducts = true },
                accountActionLabel = if (hasSession) "Akun & pesanan" else "Masuk / daftar",
                onAccountAction = {
                    if (hasSession && tokenStore.readToken() != null) {
                        currentPage = "history"
                    } else {
                        hasSession = false
                        openAuthFor("history")
                    }
                }
            )
        }
    }
}

private sealed interface ConnectedMenuState {
    data object Loading : ConnectedMenuState
    data class Loaded(val products: List<MenuProduct>) : ConnectedMenuState
    data class Failed(val message: String) : ConnectedMenuState
}
