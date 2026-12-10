package com.kelompok1.sabrinajuicemobile.feature.menu

import com.kelompok1.sabrinajuicemobile.domain.model.MenuProduct

// Data ini hanya untuk prototipe UI.
// Ganti dengan data backend setelah kontraknya tersedia.
val mockMenuProducts = listOf(
    MenuProduct(
        id = "jeruk",
        name = "Jus Jeruk Segar",
        description = "Contoh produk untuk prototipe menu.",
        priceRupiah = 18000,
        category = "Jeruk"
    ),
    MenuProduct(
        id = "teh-lemon",
        name = "Teh Lemon",
        description = "Contoh produk untuk prototipe menu.",
        priceRupiah = 15000,
        category = "Teh"
    ),
    MenuProduct(
        id = "mangga",
        name = "Jus Mangga",
        description = "Contoh produk untuk prototipe menu.",
        priceRupiah = 22000,
        category = "Jus Buah"
    ),
    MenuProduct(
        id = "alpukat",
        name = "Susu Alpukat",
        description = "Contoh produk untuk prototipe menu.",
        priceRupiah = 20000,
        category = "Susu"
    ),
    MenuProduct(
        id = "jambu",
        name = "Jus Jambu",
        description = "Contoh produk yang sedang ditandai habis.",
        priceRupiah = 18000,
        category = "Jus Buah",
        isAvailable = false
    ),
    MenuProduct(
        id = "spesial",
        name = "Spesial Tropis",
        description = "Contoh produk untuk kategori spesial.",
        priceRupiah = 24000,
        category = "Spesial"
    )
)
