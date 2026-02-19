package com.shopverse.app.data.remote.api

import com.shopverse.app.data.remote.dto.LoginRequestDto
import com.shopverse.app.data.remote.dto.LoginResponseDto
import com.shopverse.app.data.remote.dto.ProductDto
import com.shopverse.app.data.remote.dto.UserDto
import retrofit2.http.*

/**
 * FakeStoreApi - Interface Retrofit
 * 
 * DECISÃO: Suspending functions com Result?
 * - Não! Deixamos o repositório fazer try/catch
 * - Retrofit lança exceptions automáticas
 *
 * BASE_URL: https://fakestoreapi.com
 */
interface FakeStoreApi {
    
    @GET("products")
    suspend fun getProducts(
        @Query("limit") limit: Int = 10,
        @Query("offset") offset: Int = 0
    ): List<ProductDto>
    
    @GET("products/{id}")
    suspend fun getProductById(
        @Path("id") id: Int
    ): ProductDto
    
    @GET("products/category/{category}")
    suspend fun getProductsByCategory(
        @Path("category") category: String
    ): List<ProductDto>
    
    @GET("products/categories")
    suspend fun getCategories(): List<String>
    
    @POST("auth/login")
    suspend fun login(
        @Body request: LoginRequestDto
    ): LoginResponseDto
    
    @GET("users/{id}")
    suspend fun getUserById(
        @Path("id") id: Int
    ): UserDto
    
    companion object {
        const val BASE_URL = "https://fakestoreapi.com/"
    }
}
