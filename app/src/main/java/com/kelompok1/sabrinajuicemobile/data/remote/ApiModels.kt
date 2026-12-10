package com.kelompok1.sabrinajuicemobile.data.remote

import com.google.gson.JsonElement
import com.google.gson.annotations.SerializedName

data class ApiEnvelope<T>(
    val success: Boolean? = null,
    val data: T? = null,
    val error: String? = null,
    val errors: JsonElement? = null
)

data class AuthRequest(
    val username: String,
    val password: String,
    val nama: String? = null,
    @SerializedName("no_whatsapp") val whatsappNumber: String? = null
)

data class AuthDataDto(
    val token: String? = null,
    val pelanggan: CustomerProfileDto? = null
)

data class CustomerProfileDto(
    val id: Int? = null,
    val username: String? = null,
    val nama: String? = null,
    @SerializedName("no_whatsapp") val whatsappNumber: String? = null
)

data class CreateOrderRequest(
    val items: List<CreateOrderItemDto>,
    @SerializedName("metode_bayar") val paymentMethod: String,
    val catatan: String,
    @SerializedName("idempotency_key") val idempotencyKey: String
)

data class CreateOrderItemDto(
    @SerializedName("produk_id") val productId: Int,
    val jumlah: Int
)

data class OrderDto(
    @SerializedName("pesanan_id") val orderId: Int? = null,
    @SerializedName("nomor_antrian") val queueNumber: Int? = null,
    val status: String? = null,
    @SerializedName("metode_bayar") val paymentMethod: String? = null,
    @SerializedName("status_bayar") val paymentStatus: String? = null,
    @SerializedName("batas_bayar") val paymentDeadline: String? = null,
    @SerializedName("sisa_detik") val paymentSecondsRemaining: Int? = null,
    @SerializedName("total_harga") val totalPrice: Int? = null,
    val catatan: String? = null,
    @SerializedName("dibuat_pada") val createdAt: String? = null,
    val items: List<OrderItemDto>? = null
)

data class OrderItemDto(
    @SerializedName("produk_id") val productId: Int? = null,
    val nama: String? = null,
    val jumlah: Int? = null,
    @SerializedName("harga_satuan") val unitPrice: Int? = null,
    val subtotal: Int? = null
)

data class OrderHistoryDto(
    val pesanan: List<OrderDto>? = null,
    val halaman: Int? = null,
    @SerializedName("per_halaman") val itemsPerPage: Int? = null,
    val total: Int? = null
)

data class PaymentInfoDto(
    @SerializedName("pesanan_id") val orderId: Int? = null,
    @SerializedName("metode_bayar") val paymentMethod: String? = null,
    @SerializedName("status_bayar") val paymentStatus: String? = null,
    @SerializedName("total_harga") val totalPrice: Int? = null,
    @SerializedName("batas_bayar") val paymentDeadline: String? = null,
    @SerializedName("sisa_detik") val secondsRemaining: Int? = null,
    @SerializedName("qris_gambar_url") val qrisImageUrl: String? = null,
    val petunjuk: String? = null
)
