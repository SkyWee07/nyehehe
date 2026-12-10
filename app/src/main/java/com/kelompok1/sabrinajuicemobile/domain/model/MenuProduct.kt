package com.kelompok1.sabrinajuicemobile.domain.model

data class MenuProduct(
    val id: String,
    val name: String,
    val description: String,
    val priceRupiah: Int,
    val category: String,
    val isAvailable: Boolean = true,
    val imageUrl: String? = null
)
