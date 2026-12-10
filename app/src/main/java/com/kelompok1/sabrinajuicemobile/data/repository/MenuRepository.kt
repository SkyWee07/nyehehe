package com.kelompok1.sabrinajuicemobile.data.repository

import com.kelompok1.sabrinajuicemobile.data.remote.ApiClient
import com.kelompok1.sabrinajuicemobile.data.remote.ProductsApi
import com.kelompok1.sabrinajuicemobile.data.remote.toMenuProduct
import com.kelompok1.sabrinajuicemobile.domain.model.MenuProduct
import java.io.IOException
import kotlinx.coroutines.CancellationException

class MenuRepository(
    private val productsApi: ProductsApi = ApiClient.productsApi
) {
    suspend fun getProducts(): List<MenuProduct> {
        return try {
            val response = productsApi.getProducts()
            if (!response.isSuccessful) throw IOException("Router mengembalikan HTTP ${response.code()}")
            val body = response.body() ?: throw IOException("Respons router kosong")
            if (body.success != true) throw IOException(body.error ?: "Router menolak permintaan katalog")
            val products = body.data ?: throw IOException("Router tidak mengirim daftar produk")
            products.map { it.toMenuProduct() }
        } catch (cancelled: CancellationException) {
            throw cancelled
        } catch (routerError: Exception) {
            try {
                val response = productsApi.getLegacyProducts()
                if (!response.isSuccessful) throw IOException("Endpoint produk mengembalikan HTTP ${response.code()}")
                val body = response.body() ?: throw IOException("Respons endpoint produk kosong")
                if (body.success != true) throw IOException(body.error ?: "Endpoint produk menolak permintaan")
                val products = body.data ?: throw IOException("Endpoint produk tidak mengirim daftar produk")
                products.map { it.toMenuProduct() }
            } catch (cancelled: CancellationException) {
                throw cancelled
            } catch (legacyError: Exception) {
                throw IOException("Katalog API dan fallback produk gagal dimuat", legacyError).also {
                    it.addSuppressed(routerError)
                }
            }
        }
    }
}
