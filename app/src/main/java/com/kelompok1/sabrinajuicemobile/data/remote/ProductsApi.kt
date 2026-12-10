package com.kelompok1.sabrinajuicemobile.data.remote

import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.Header
import retrofit2.http.POST
import retrofit2.http.Query

/** Retrofit contract for the customer routes in api.php. */
interface ProductsApi {
    @GET("api.php")
    suspend fun getProducts(
        @Query("r") route: String = "/products"
    ): Response<ApiEnvelope<List<ProductDto>>>

    @GET("produk.php")
    suspend fun getLegacyProducts(): Response<ProductResponseDto>

    @POST("api.php")
    suspend fun register(
        @Query("r") route: String = "/auth/register",
        @Body request: AuthRequest
    ): Response<ApiEnvelope<AuthDataDto>>

    @POST("api.php")
    suspend fun login(
        @Query("r") route: String = "/auth/login",
        @Body request: AuthRequest
    ): Response<ApiEnvelope<AuthDataDto>>

    @POST("api.php")
    suspend fun logout(
        @Query("r") route: String = "/auth/logout",
        @Header("Authorization") authorization: String
    ): Response<ApiEnvelope<Map<String, String>>>

    @GET("api.php")
    suspend fun getProfile(
        @Query("r") route: String = "/me",
        @Header("Authorization") authorization: String
    ): Response<ApiEnvelope<CustomerProfileDto>>

    @POST("api.php")
    suspend fun createOrder(
        @Query("r") route: String = "/orders",
        @Header("Authorization") authorization: String,
        @Body request: CreateOrderRequest
    ): Response<ApiEnvelope<OrderDto>>

    @GET("api.php")
    suspend fun getOrderHistory(
        @Query("r") route: String = "/orders",
        @Header("Authorization") authorization: String,
        @Query("halaman") page: Int = 1,
        @Query("per_halaman") perPage: Int = 50
    ): Response<ApiEnvelope<OrderHistoryDto>>

    @GET("api.php")
    suspend fun getOrder(
        @Query("r") route: String,
        @Header("Authorization") authorization: String
    ): Response<ApiEnvelope<OrderDto>>

    @GET("api.php")
    suspend fun getPaymentInfo(
        @Query("r") route: String,
        @Header("Authorization") authorization: String
    ): Response<ApiEnvelope<PaymentInfoDto>>
}
