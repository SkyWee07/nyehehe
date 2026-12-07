package com.kelompok1.sabrinajuicemobile.feature.orderstatus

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
    val totalRupiah: Int
)