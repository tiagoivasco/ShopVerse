package com.shopverse.app.domain.repository

import com.shopverse.app.domain.model.Product
import com.shopverse.app.domain.model.CartItem
import com.shopverse.app.domain.model.User
import com.shopverse.app.domain.model.AuthToken

/**
 * ProductRepository - Gerencia produtos
 * 
 * DECISÃO: Result<T> para tratamento de erro explícito
 * - Success: operação ok
 * - Failure: contém exception
 */
interface ProductRepository {
    suspend fun getProducts(limit: Int, offset: Int): Result<List<Product>>
    suspend fun getProductById(id: Int): Result<Product>
    suspend fun getProductsByCategory(category: String): Result<List<Product>>
    suspend fun getCategories(): Result<List<String>>
    suspend fun searchProducts(query: String): Result<List<Product>>
}

/**
 * CartRepository - Gerencia carrinho
 */
interface CartRepository {
    suspend fun getCartItems(): Result<List<CartItem>>
    suspend fun addToCart(product: Product, quantity: Int): Result<Unit>
    suspend fun updateQuantity(cartItemId: Long, quantity: Int): Result<Unit>
    suspend fun removeFromCart(cartItemId: Long): Result<Unit>
    suspend fun clearCart(): Result<Unit>
    suspend fun getCartItemCount(): Result<Int>
}

/**
 * AuthRepository - Gerencia autenticação
 */
interface AuthRepository {
    suspend fun login(username: String, password: String): Result<AuthToken>
    suspend fun logout(): Result<Unit>
    suspend fun isLoggedIn(): Boolean
    suspend fun getAuthToken(): String?
}

/**
 * UserRepository - Gerencia dados do usuário
 */
interface UserRepository {
    suspend fun getUserProfile(userId: Int): Result<User>
    suspend fun getCurrentUserId(): Int?
}
