package com.shopverse.app.domain.model

/**
 * CartItem - Item do carrinho
 * 
 * DECISÃO: Composição ao invés de herança
 * - Contém Product completo (facilita exibição)
 * - Quantidade separada
 */
data class CartItem(
    val id: Long = 0,
    val product: Product,
    val quantity: Int,
    val addedAt: Long = System.currentTimeMillis()
) {
    val totalPrice: Double
        get() = product.price * quantity
}

/**
 * User - Usuário do sistema
 */
data class User(
    val id: Int,
    val email: String,
    val username: String,
    val firstName: String,
    val lastName: String,
    val phone: String,
    val address: Address
) {
    data class Address(
        val city: String,
        val street: String,
        val number: Int,
        val zipcode: String
    )
    
    val fullName: String
        get() = "$firstName $lastName"
}

/**
 * PagingState - Estado genérico de paginação
 * 
 * DECISÃO: Reutilizável para qualquer lista paginada
 * - Imutável com funções auxiliares
 * - SOLID: Single Responsibility
 */
data class PagingState<T>(
    val items: List<T> = emptyList(),
    val page: Int = 0,
    val isLoading: Boolean = false,
    val isLastPage: Boolean = false,
    val error: String? = null
) {
    fun appendItems(newItems: List<T>): PagingState<T> {
        return copy(
            items = items + newItems,
            page = page + 1,
            isLoading = false,
            isLastPage = newItems.isEmpty()
        )
    }
    
    fun setLoading(): PagingState<T> {
        return copy(isLoading = true, error = null)
    }
    
    fun setError(message: String): PagingState<T> {
        return copy(isLoading = false, error = message)
    }
}

/**
 * AuthToken - Token de autenticação
 */
data class AuthToken(
    val token: String,
    val userId: Int
)
