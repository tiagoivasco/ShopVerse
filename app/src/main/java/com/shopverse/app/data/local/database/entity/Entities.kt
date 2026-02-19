package com.shopverse.app.data.local.database.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * Room Entities - Tabelas do banco local
 * 
 * DECISÃO: Cache de produtos + Carrinho local
 * - Offline-first: funciona sem internet
 * - Performance: não precisa buscar sempre da API
 * - UX: carrinho não se perde ao fechar app
 */

@Entity(tableName = "products")
data class ProductEntity(
    @PrimaryKey val id: Int,
    val title: String,
    val price: Double,
    val description: String,
    val category: String,
    val imageUrl: String,
    val ratingRate: Double,
    val ratingCount: Int,
    val cachedAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "cart_items")
data class CartItemEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val productId: Int,
    val productTitle: String,
    val productPrice: Double,
    val productImageUrl: String,
    val productCategory: String,
    val quantity: Int,
    val addedAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "favorites")
data class FavoriteEntity(
    @PrimaryKey val productId: Int,
    val addedAt: Long = System.currentTimeMillis()
)
