package com.shopverse.app.domain.usecase.cart

import com.shopverse.app.domain.model.CartItem
import com.shopverse.app.domain.model.Product
import com.shopverse.app.domain.repository.CartRepository

class GetCartUseCase(private val repository: CartRepository) {
    suspend operator fun invoke(): Result<List<CartItem>> = repository.getCartItems()
}

class AddToCartUseCase(private val repository: CartRepository) {
    suspend operator fun invoke(product: Product, quantity: Int = 1): Result<Unit> {
        require(quantity > 0) { "Quantity must be positive" }
        return repository.addToCart(product, quantity)
    }
}

class UpdateCartItemUseCase(private val repository: CartRepository) {
    suspend operator fun invoke(cartItemId: Long, quantity: Int): Result<Unit> {
        require(quantity >= 0) { "Quantity cannot be negative" }
        return if (quantity == 0) {
            repository.removeFromCart(cartItemId)
        } else {
            repository.updateQuantity(cartItemId, quantity)
        }
    }
}

class RemoveFromCartUseCase(private val repository: CartRepository) {
    suspend operator fun invoke(cartItemId: Long): Result<Unit> {
        return repository.removeFromCart(cartItemId)
    }
}

class ClearCartUseCase(private val repository: CartRepository) {
    suspend operator fun invoke(): Result<Unit> = repository.clearCart()
}

class GetCartItemCountUseCase(private val repository: CartRepository) {
    suspend operator fun invoke(): Result<Int> = repository.getCartItemCount()
}
