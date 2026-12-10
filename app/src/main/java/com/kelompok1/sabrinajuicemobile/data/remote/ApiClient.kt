package com.kelompok1.sabrinajuicemobile.data.remote

import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

object ApiClient {
    const val BASE_URL = "https://skywee.infinityfree.io/api/"

    val customerApi: ProductsApi by lazy {
        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(ProductsApi::class.java)
    }

    // Kept as an alias so existing menu-only code can migrate without changing its client type.
    val productsApi: ProductsApi
        get() = customerApi
}
