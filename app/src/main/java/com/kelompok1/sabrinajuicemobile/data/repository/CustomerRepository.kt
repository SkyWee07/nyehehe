package com.kelompok1.sabrinajuicemobile.data.repository

import com.google.gson.JsonParser
import com.kelompok1.sabrinajuicemobile.data.local.SecureTokenStore
import com.kelompok1.sabrinajuicemobile.data.remote.ApiClient
import com.kelompok1.sabrinajuicemobile.data.remote.AuthDataDto
import com.kelompok1.sabrinajuicemobile.data.remote.AuthRequest
import com.kelompok1.sabrinajuicemobile.data.remote.CreateOrderItemDto
import com.kelompok1.sabrinajuicemobile.data.remote.CreateOrderRequest
import com.kelompok1.sabrinajuicemobile.data.remote.CustomerProfileDto
import com.kelompok1.sabrinajuicemobile.data.remote.OrderDto
import com.kelompok1.sabrinajuicemobile.data.remote.OrderHistoryDto
import com.kelompok1.sabrinajuicemobile.data.remote.PaymentInfoDto
import com.kelompok1.sabrinajuicemobile.data.remote.ProductsApi
import com.kelompok1.sabrinajuicemobile.domain.model.MenuProduct
import java.io.IOException
import retrofit2.Response

class CustomerRepository(
    private val tokenStore: SecureTokenStore,
    private val api: ProductsApi = ApiClient.customerApi
) {
    suspend fun login(username: String, password: String): CustomerProfileDto =
        authenticate(api.login(request = AuthRequest(username = username, password = password)))

    suspend fun register(
        username: String,
        password: String,
        name: String,
        whatsappNumber: String
    ): CustomerProfileDto = authenticate(
        api.register(
            request = AuthRequest(
                username = username,
                password = password,
                nama = name,
                whatsappNumber = whatsappNumber
            )
        )
    )

    suspend fun getProfile(): CustomerProfileDto {
        val response = api.getProfile(authorization = bearerToken())
        return unwrap(response)
    }

    suspend fun logout() {
        try {
            unwrap(api.logout(authorization = bearerToken()))
        } finally {
            tokenStore.clearToken()
        }
    }

    suspend fun createOrder(
        products: List<MenuProduct>,
        quantities: Map<String, Int>,
        paymentMethod: String,
        note: String,
        idempotencyKey: String
    ): OrderDto {
        val items = products.mapNotNull { product ->
            val quantity = quantities[product.id] ?: 0
            if (quantity <= 0) return@mapNotNull null
            val productId = product.id.toIntOrNull()
                ?: throw IOException("ID produk tidak valid dari server")
            if (quantity > 99) throw IOException("Jumlah tiap produk maksimal 99")
            CreateOrderItemDto(productId = productId, jumlah = quantity)
        }
        if (items.isEmpty()) throw IOException("Keranjang masih kosong")
        if (paymentMethod !in setOf("cash", "qris")) {
            throw IOException("Pilih pembayaran tunai atau QRIS")
        }
        if (note.length > 255) throw IOException("Catatan maksimal 255 karakter")

        val request = CreateOrderRequest(
            items = items,
            paymentMethod = paymentMethod,
            catatan = note,
            idempotencyKey = idempotencyKey
        )
        return unwrap(api.createOrder(authorization = bearerToken(), request = request))
    }

    suspend fun getOrderHistory(): OrderHistoryDto =
        unwrap(api.getOrderHistory(authorization = bearerToken()))

    suspend fun getOrder(orderId: Int): OrderDto =
        unwrap(api.getOrder(route = "/orders/$orderId", authorization = bearerToken()))

    suspend fun getPaymentInfo(orderId: Int): PaymentInfoDto {
        val info = unwrap(
            api.getPaymentInfo(
                route = "/orders/$orderId/payment",
                authorization = bearerToken()
            )
        )
        val oldHostUrl = "https://sabrina-juice.atwebpages.com/sabrina-juice/api/qris.php"
        return if (info.qrisImageUrl == oldHostUrl) {
            info.copy(qrisImageUrl = "${ApiClient.BASE_URL}qris.php")
        } else {
            info
        }
    }

    private suspend fun authenticate(response: Response<com.kelompok1.sabrinajuicemobile.data.remote.ApiEnvelope<AuthDataDto>>): CustomerProfileDto {
        val authData = unwrap(response)
        val token = authData.token?.takeIf { it.isNotBlank() }
            ?: throw IOException("Server tidak mengirim token sesi")
        val profile = authData.pelanggan
            ?: throw IOException("Server tidak mengirim profil pelanggan")
        tokenStore.saveToken(token)
        return profile
    }

    private fun bearerToken(): String {
        val token = tokenStore.readToken()?.takeIf { it.isNotBlank() }
            ?: throw IOException("Sesi berakhir. Silakan masuk kembali.")
        return "Bearer $token"
    }

    private fun <T> unwrap(response: Response<com.kelompok1.sabrinajuicemobile.data.remote.ApiEnvelope<T>>): T {
        if (!response.isSuccessful) {
            val body = response.errorBody()?.string()
            throw IOException(extractError(body) ?: "Permintaan gagal (HTTP ${response.code()})")
        }
        val envelope = response.body() ?: throw IOException("Respons server kosong")
        if (envelope.success != true) {
            val fieldError = envelope.errors
                ?.takeIf { it.isJsonObject }
                ?.asJsonObject
                ?.entrySet()
                ?.firstOrNull()
                ?.value
                ?.let { if (it.isJsonPrimitive) it.asString else null }
            throw IOException(envelope.error ?: fieldError ?: "Server menolak permintaan")
        }
        return envelope.data ?: throw IOException("Respons server tidak memiliki data")
    }

    private fun extractError(body: String?): String? = runCatching {
        body?.let { JsonParser.parseString(it).asJsonObject.get("error")?.asString }
    }.getOrNull()
}
