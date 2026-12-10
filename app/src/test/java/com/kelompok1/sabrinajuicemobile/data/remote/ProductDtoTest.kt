package com.kelompok1.sabrinajuicemobile.data.remote

import com.google.gson.Gson
import com.google.gson.JsonPrimitive
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ProductDtoTest {
    @Test
    fun parsesBackendProductResponseAndMapsFields() {
        val json = """
            {
              "success": true,
              "data": [
                {
                  "id": 4,
                  "nama": "Es Jeruk Peras",
                  "kategori": "jeruk",
                  "harga": 5000,
                  "deskripsi": "Jeruk peras segar",
                  "gambar_url": "https://example.com/jeruk.jpg",
                  "tersedia": 1,
                  "gambar": null,
                  "stok": 0
                }
              ]
            }
        """.trimIndent()

        val response = Gson().fromJson(json, ProductResponseDto::class.java)
        val product = response.data!!.single().toMenuProduct()

        assertTrue(response.success == true)
        assertEquals("4", product.id)
        assertEquals("Es Jeruk Peras", product.name)
        assertEquals("Jeruk", product.category)
        assertEquals(5000, product.priceRupiah)
        assertEquals("https://example.com/jeruk.jpg", product.imageUrl)
        assertTrue(product.isAvailable)
    }

    @Test
    fun missingAvailabilityIsNotTreatedAsAvailable() {
        val product = ProductDto(
            id = 1,
            nama = "Es Teh",
            kategori = "teh",
            harga = 4000,
            tersedia = null
        ).toMenuProduct()

        assertFalse(product.isAvailable)
    }

    @Test
    fun mapsJuiceFruitCategoryAndUnavailableFlag() {
        val product = ProductDto(
            id = 10,
            nama = "Jus Apel",
            kategori = "jus_buah",
            harga = 8000,
            tersedia = JsonPrimitive(0),
            stok = 0
        ).toMenuProduct()

        assertEquals("Jus Buah", product.category)
        assertFalse(product.isAvailable)
    }

    @Test
    fun mapsBooleanAvailabilityFromCustomerRouter() {
        val product = ProductDto(
            id = 2,
            nama = "Es Teh",
            kategori = "teh",
            harga = 4000,
            tersedia = JsonPrimitive(true)
        ).toMenuProduct()

        assertTrue(product.isAvailable)
    }
}
