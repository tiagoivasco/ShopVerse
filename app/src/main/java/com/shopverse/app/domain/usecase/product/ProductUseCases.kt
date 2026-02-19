package com.shopverse.app.domain.usecase.product

import com.shopverse.app.domain.model.Product
import com.shopverse.app.domain.repository.ProductRepository

/**
 * GetProductsUseCase - Busca lista de produtos
 * 
 * DECISÃO: Um use case por operação
 * - SOLID: Single Responsibility
 * - Facilita testes
 * - Pode adicionar lógica de negócio específica
 */
class GetProductsUseCase(
    private val repository: ProductRepository
) {
    suspend operator fun invoke(limit: Int = 10, offset: Int = 0): Result<List<Product>> {
        return repository.getProducts(limit, offset)
    }
}

class GetProductByIdUseCase(
    private val repository: ProductRepository
) {
    suspend operator fun invoke(id: Int): Result<Product> {
        return repository.getProductById(id)
    }
}

class GetProductsByCategoryUseCase(
    private val repository: ProductRepository
) {
    suspend operator fun invoke(category: String): Result<List<Product>> {
        return repository.getProductsByCategory(category)
    }
}

class GetCategoriesUseCase(
    private val repository: ProductRepository
) {
    suspend operator fun invoke(): Result<List<String>> {
        return repository.getCategories()
    }
}

class SearchProductsUseCase(
    private val repository: ProductRepository
) {
    suspend operator fun invoke(query: String): Result<List<Product>> {
        // DECISÃO: Validação no use case
        if (query.isBlank()) {
            return Result.success(emptyList())
        }
        return repository.searchProducts(query)
    }
}
