package com.kelompok1.sabrinajuicemobile.data.remote

import com.google.gson.annotations.SerializedName
import com.google.gson.JsonElement
import com.kelompok1.sabrinajuicemobile.domain.model.MenuProduct
import java.util.Locale

data class ProductResponseDto(
    val success: Boolean? = null,
    val data: List<ProductDto>? = null,
    val error: String? = null
)

data class ProductDto(
    val id: Int? = null,
    val nama: String? = null,
    val kategori: String? = null,
    val harga: Int? = null,
    val deskripsi: String? = null,
    @SerializedName("gambar_url") val gambarUrl: String? = null,
    // api.php emits a JSON boolean; produk.php legacy emits 0/1.
    val tersedia: JsonElement? = null,
    val gambar: String? = null,
    val stok: Int? = null
)

fun ProductDto.toMenuProduct(): MenuProduct {
    val productId = id ?: throw IllegalArgumentException("Produk dari API tidak memiliki id")
    val productName = nama?.trim()?.takeIf { it.isNotEmpty() }
        ?: throw IllegalArgumentException("Produk dari API tidak memiliki nama")
    val productPrice = harga ?: throw IllegalArgumentException("Produk dari API tidak memiliki harga")

    return MenuProduct(
        id = productId.toString(),
        name = productName,
        description = deskripsi.orEmpty(),
        priceRupiah = productPrice,
        category = kategori.toDisplayCategory(),
        // api.php emits a boolean while the legacy endpoint emits the integer 0/1.
        isAvailable = tersedia.asAvailability(),
        imageUrl = gambarUrl?.takeIf { it.isNotBlank() }
            ?: gambar?.takeIf { it.isNotBlank() }
    )
}

private fun JsonElement?.asAvailability(): Boolean {
    if (this == null || isJsonNull || !isJsonPrimitive) return false
    val value = asJsonPrimitive
    return when {
        value.isBoolean -> value.asBoolean
        value.isNumber -> value.asInt == 1
        value.isString -> value.asString.equals("true", ignoreCase = true) || value.asString == "1"
        else -> false
    }
}

private fun String?.toDisplayCategory(): String {
    val normalized = this?.trim()?.lowercase(Locale.ROOT).orEmpty()
    return when (normalized) {
        "teh" -> "Teh"
        "jeruk" -> "Jeruk"
        "jus_buah" -> "Jus Buah"
        "susu" -> "Susu"
        "spesial" -> "Spesial"
        else -> normalized
            .replace('_', ' ')
            .split(' ')
            .filter { it.isNotBlank() }
            .joinToString(" ") { word ->
                word.replaceFirstChar { character -> character.titlecase(Locale.ROOT) }
            }
            .ifBlank { "Lainnya" }
    }
}
