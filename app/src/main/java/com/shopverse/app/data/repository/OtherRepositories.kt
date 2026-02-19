package com.shopverse.app.data.repository

import com.shopverse.app.data.local.database.dao.CartDao
import com.shopverse.app.data.local.database.entity.CartItemEntity
import com.shopverse.app.data.local.datastore.PreferencesManager
import com.shopverse.app.data.remote.api.FakeStoreApi
import com.shopverse.app.data.remote.dto.LoginRequestDto
import com.shopverse.app.data.remote.mapper.toDomain
import com.shopverse.app.domain.model.AuthToken
import com.shopverse.app.domain.model.CartItem
import com.shopverse.app.domain.model.Product
import com.shopverse.app.domain.model.User
import com.shopverse.app.domain.repository.AuthRepository
import com.shopverse.app.domain.repository.CartRepository
import com.shopverse.app.domain.repository.UserRepository

/**
 * CartRepositoryImpl - Carrinho 100% local
 * 
 * DECISÃO: Carrinho salvo localmente (Room)
 * - Não perde ao fechar app
 * - Funciona offline
 * - Sincronização futura: salvar na API ao fazer checkout
 */
class CartRepositoryImpl(
    private val cartDao: CartDao
) : CartRepository {
    
    override suspend fun getCartItems(): Result<List<CartItem>> {
        return try {
            val items = cartDao.getCartItemsList()
            Result.success(items.map { it.toCartItem() })
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    
    override suspend fun addToCart(product: Product, quantity: Int): Result<Unit> {
        return try {
            // Verifica se produto já está no carrinho
            val existing = cartDao.getCartItemByProductId(product.id)
            
            if (existing != null) {
                // Atualiza quantidade
                val updated = existing.copy(quantity = existing.quantity + quantity)
                cartDao.updateCartItem(updated)
            } else {
                // Adiciona novo
                val entity = CartItemEntity(
                    productId = product.id,
                    productTitle = product.title,
                    productPrice = product.price,
                    productImageUrl = product.imageUrl,
                    productCategory = product.category,
                    quantity = quantity
                )
                cartDao.insertCartItem(entity)
            }
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    
    override suspend fun updateQuantity(cartItemId: Long, quantity: Int): Result<Unit> {
        return try {
            val items = cartDao.getCartItemsList()
            val item = items.find { it.id == cartItemId }
            if (item != null) {
                cartDao.updateCartItem(item.copy(quantity = quantity))
                Result.success(Unit)
            } else {
                Result.failure(Exception("Cart item not found"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    
    override suspend fun removeFromCart(cartItemId: Long): Result<Unit> {
        return try {
            cartDao.deleteCartItem(cartItemId)
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    
    override suspend fun clearCart(): Result<Unit> {
        return try {
            cartDao.clearCart()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    
    override suspend fun getCartItemCount(): Result<Int> {
        return try {
            val count = cartDao.getCartItemCount() ?: 0
            Result.success(count)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    
    private fun CartItemEntity.toCartItem(): CartItem {
        // Cria Product mínimo a partir dos dados do cart
        val product = Product(
            id = productId,
            title = productTitle,
            price = productPrice,
            description = "",
            category = productCategory,
            imageUrl = productImageUrl,
            rating = Product.Rating(0.0, 0)
        )
        return CartItem(
            id = id,
            product = product,
            quantity = quantity,
            addedAt = addedAt
        )
    }
}

/**
 * AuthRepositoryImpl - Autenticação com FakeStore API
 * 
 * DECISÃO: Token salvo criptografado no DataStore
 * - Em produção: usar EncryptedDataStore
 * - Por enquanto: DataStore normal (demo)
 */
class AuthRepositoryImpl(
    private val api: FakeStoreApi,
    private val preferencesManager: PreferencesManager
) : AuthRepository {
    
    override suspend fun login(username: String, password: String): Result<AuthToken> {
        return try {
            val request = LoginRequestDto(username, password)
            val response = api.login(request)
            val token = response.token

            preferencesManager.saveAuthToken(token)
            
            // FakeStore não retorna userId no login, então usamos 1 como padrão
            // Em produção real, a API retornaria o userId
            val userId = getUserIdFromToken(username)
            preferencesManager.saveUserId(userId)
            
            Result.success(AuthToken(token, userId))
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    
    override suspend fun logout(): Result<Unit> {
        return try {
            preferencesManager.clearAuthToken()
            preferencesManager.clearUserId()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    
    override suspend fun isLoggedIn(): Boolean {
        val token = preferencesManager.getAuthToken()
        return !token.isNullOrBlank()
    }
    
    override suspend fun getAuthToken(): String? {
        return preferencesManager.getAuthToken()
    }
    
    // Helper: FakeStore API usa usernames específicos
    private fun getUserIdFromToken(username: String): Int {
        return when (username) {
            "mor_2314" -> 1
            "johnd" -> 2
            "derek" -> 3
            else -> 1
        }
    }
}

/**
 * UserRepositoryImpl - Dados do usuário
 */
class UserRepositoryImpl(
    private val api: FakeStoreApi,
    private val preferencesManager: PreferencesManager
) : UserRepository {
    
    override suspend fun getUserProfile(userId: Int): Result<User> {
        return try {
            val userDto = api.getUserById(userId)
            Result.success(userDto.toDomain())
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    
    override suspend fun getCurrentUserId(): Int? {
        return preferencesManager.getUserId()
    }
}
