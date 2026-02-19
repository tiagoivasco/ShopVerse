package com.shopverse.app.data.local.database

import androidx.room.Database
import androidx.room.RoomDatabase
import com.shopverse.app.data.local.database.dao.CartDao
import com.shopverse.app.data.local.database.dao.FavoriteDao
import com.shopverse.app.data.local.database.dao.ProductDao
import com.shopverse.app.data.local.database.entity.CartItemEntity
import com.shopverse.app.data.local.database.entity.FavoriteEntity
import com.shopverse.app.data.local.database.entity.ProductEntity

/**
 * ShopDatabase - Room Database principal
 * 
 * DECISÃO: Versão 1, exportSchema para migrations futuras
 * - 3 tabelas: products, cart_items, favorites
 * - Entities e DAOs definidos
 */
@Database(
    entities = [
        ProductEntity::class,
        CartItemEntity::class,
        FavoriteEntity::class
    ],
    version = 1,
    exportSchema = true
)
abstract class ShopDatabase : RoomDatabase() {
    abstract fun productDao(): ProductDao
    abstract fun cartDao(): CartDao
    abstract fun favoriteDao(): FavoriteDao
    
    companion object {
        const val DATABASE_NAME = "shop_database"
    }
}
