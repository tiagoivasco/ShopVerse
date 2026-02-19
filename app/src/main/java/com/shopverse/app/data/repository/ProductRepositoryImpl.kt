package com.shopverse.app.data.repository

import com.shopverse.app.data.local.database.dao.ProductDao
import com.shopverse.app.data.local.database.entity.ProductEntity
import com.shopverse.app.data.remote.api.FakeStoreApi
import com.shopverse.app.data.remote.mapper.toDomain
import com.shopverse.app.domain.model.Product
import com.shopverse.app.domain.repository.ProductRepository

/**
 * ProductRepositoryImpl - Implementação do repositório
 * 
 * DECISÃO: Cache-first strategy
 * 1. Tenta buscar do cache local (Room)
 * 2. Se não tiver ou estiver velho, busca da API
 * 3. Salva no cache para próxima vez
 * 
 * OFFLINE-FIRST: Funciona sem internet se tiver cache
 */
class ProductRepositoryImpl(
    private val api: FakeStoreApi,
    private val productDao: ProductDao
) : ProductRepository {
    
    companion object {
        private const val CACHE_DURATION_MS = 30 * 60 * 1000L // 30 minutos
    }
    
    override suspend fun getProducts(limit: Int, offset: Int): Result<List<Product>> {
        return try {
            // Tenta API primeiro para dados mais recentes
            val productsDto = api.getProducts(limit, offset)
            val products = productsDto.map { it.toDomain() }
            
            // Salva no cache
            cacheProducts(products)
            
            Result.success(products)
        } catch (e: Exception) {
            // Falhou API? Tenta cache
            try {
                val cachedProducts = productDao.getProducts(limit, offset)
                if (cachedProducts.isNotEmpty()) {
                    Result.success(cachedProducts.map { it.toDomain() })
                } else {
                    Result.failure(e)
                }
            } catch (cacheError: Exception) {
                Result.failure(e)
            }
        }
    }
    
    override suspend fun getProductById(id: Int): Result<Product> {
        return try {
            // Tenta cache primeiro (mais rápido)
            val cached = productDao.getProductById(id)
            if (cached != null && !isCacheExpired(cached.cachedAt)) {
                return Result.success(cached.toDomain())
            }
            
            // Cache expirado ou não existe, busca da API
            val productDto = api.getProductById(id)
            val product = productDto.toDomain()
            
            // Atualiza cache
            cacheProducts(listOf(product))
            
            Result.success(product)
        } catch (e: Exception) {
            // Falhou API? Tenta cache mesmo expirado
            try {
                val cached = productDao.getProductById(id)
                if (cached != null) {
                    Result.success(cached.toDomain())
                } else {
                    Result.failure(e)
                }
            } catch (cacheError: Exception) {
                Result.failure(e)
            }
        }
    }
    
    override suspend fun getProductsByCategory(category: String): Result<List<Product>> {
        return try {
            val productsDto = api.getProductsByCategory(category)
            val products = productsDto.map { it.toDomain() }
            cacheProducts(products)
            Result.success(products)
        } catch (e: Exception) {
            try {
                val cachedProducts = productDao.getProductsByCategory(category)
                if (cachedProducts.isNotEmpty()) {
                    Result.success(cachedProducts.map { it.toDomain() })
                } else {
                    Result.failure(e)
                }
            } catch (cacheError: Exception) {
                Result.failure(e)
            }
        }
    }
    
    override suspend fun getCategories(): Result<List<String>> {
        return try {
            val categories = api.getCategories()
            Result.success(categories)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    
    override suspend fun searchProducts(query: String): Result<List<Product>> {
        return try {
            // Busca no cache (mais rápido)
            val cachedProducts = productDao.searchProducts(query)
            if (cachedProducts.isNotEmpty()) {
                return Result.success(cachedProducts.map { it.toDomain() })
            }
            
            // Se não achar no cache, busca todos da API e filtra
            val allProducts = api.getProducts(100, 0)
            val filtered = allProducts.filter { 
                it.title.contains(query, ignoreCase = true) ||
                it.description.contains(query, ignoreCase = true)
            }
            Result.success(filtered.map { it.toDomain() })
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    
    private suspend fun cacheProducts(products: List<Product>) {
        try {
            val entities = products.map { it.toEntity() }
            productDao.insertProducts(entities)
            
            // Limpa cache antigo
            val cutoffTime = System.currentTimeMillis() - CACHE_DURATION_MS
            productDao.deleteOldProducts(cutoffTime)
        } catch (e: Exception) {
            // Falha ao cachear não é crítico
        }
    }
    
    private fun isCacheExpired(cachedAt: Long): Boolean {
        return System.currentTimeMillis() - cachedAt > CACHE_DURATION_MS
    }
    
    private fun Product.toEntity(): ProductEntity {
        return ProductEntity(
            id = id,
            title = title,
            price = price,
            description = description,
            category = category,
            imageUrl = imageUrl,
            ratingRate = rating.rate,
            ratingCount = rating.count
        )
    }
    
    private fun ProductEntity.toDomain(): Product {
        return Product(
            id = id,
            title = title,
            price = price,
            description = description,
            category = category,
            imageUrl = imageUrl,
            rating = Product.Rating(
                rate = ratingRate,
                count = ratingCount
            )
        )
    }
}
