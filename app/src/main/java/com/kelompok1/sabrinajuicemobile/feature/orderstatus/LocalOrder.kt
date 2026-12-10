package com.kelompok1.sabrinajuicemobile.feature.orderstatus

import com.kelompok1.sabrinajuicemobile.data.remote.CustomerProfileDto
import com.kelompok1.sabrinajuicemobile.data.remote.OrderDto

data class LocalOrderItem(
    val productId: String,
    val productName: String,
    val quantity: Int,
    val unitPriceRupiah: Int
)

data class LocalOrder(
    val demoReference: String,
    val customerName: String,
    val whatsappNumber: String,
    val note: String,
    val items: List<LocalOrderItem>,
    val totalRupiah: Int,
    val orderId: Int? = null,
    val queueNumber: Int? = null,
    val status: String = "demo",
    val paymentMethod: String = "",
    val paymentStatus: String = "",
    val paymentDeadline: String? = null
)

fun OrderDto.toLocalOrder(profile: CustomerProfileDto? = null): LocalOrder {
    val id = orderId ?: throw IllegalArgumentException("Respons server tidak memiliki ID pesanan")
    return LocalOrder(
        demoReference = "SJ-$id",
        customerName = profile?.nama.orEmpty(),
        whatsappNumber = profile?.whatsappNumber.orEmpty(),
        note = catatan.orEmpty(),
        items = items.orEmpty().map { item ->
            LocalOrderItem(
                productId = item.productId?.toString().orEmpty(),
                productName = item.nama.orEmpty(),
                quantity = item.jumlah ?: 0,
                unitPriceRupiah = item.unitPrice ?: 0
            )
        },
        totalRupiah = totalPrice ?: 0,
        orderId = id,
        queueNumber = queueNumber,
        status = status.orEmpty(),
        paymentMethod = paymentMethod.orEmpty(),
        paymentStatus = paymentStatus.orEmpty(),
        paymentDeadline = paymentDeadline
    )
}
