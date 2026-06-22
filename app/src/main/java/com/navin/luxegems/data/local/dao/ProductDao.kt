package com.navin.luxegems.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.RawQuery
import androidx.sqlite.db.SupportSQLiteQuery
import com.navin.luxegems.data.local.entity.ProductEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface ProductDao {

    @Query("SELECT * FROM products ORDER BY name ASC")
    fun getAllProducts(): Flow<List<ProductEntity>>

    @Query("SELECT * FROM products WHERE is_featured = 1 ORDER BY rating DESC, review_count DESC")
    fun getFeaturedProducts(): Flow<List<ProductEntity>>

    @Query("SELECT * FROM products WHERE is_new_arrival = 1 ORDER BY created_at DESC")
    fun getNewArrivals(): Flow<List<ProductEntity>>

    @Query("SELECT * FROM products WHERE is_best_seller = 1 ORDER BY review_count DESC, rating DESC")
    fun getBestSellers(): Flow<List<ProductEntity>>

    @Query("SELECT * FROM products WHERE is_wedding_collection = 1 ORDER BY created_at DESC")
    fun getWeddingCollection(): Flow<List<ProductEntity>>

    @Query("SELECT * FROM products WHERE category_id = :categoryId ORDER BY name ASC")
    fun getProductsByCategory(categoryId: String): Flow<List<ProductEntity>>

    @Query("SELECT * FROM products WHERE id = :id LIMIT 1")
    fun getProductById(id: String): Flow<ProductEntity?>

    @Query("SELECT * FROM products WHERE id = :id LIMIT 1")
    suspend fun getProductByIdOnce(id: String): ProductEntity?

    @Query(
        """
        SELECT products.* FROM products
        INNER JOIN recently_viewed ON products.id = recently_viewed.product_id
        ORDER BY recently_viewed.viewed_at DESC
        LIMIT :limit
        """,
    )
    fun getRecentlyViewedProducts(limit: Int = 20): Flow<List<ProductEntity>>

    @Query(
        """
        SELECT * FROM products
        WHERE name LIKE '%' || :query || '%'
           OR brand LIKE '%' || :query || '%'
           OR category_name LIKE '%' || :query || '%'
           OR description LIKE '%' || :query || '%'
        ORDER BY name ASC
        """,
    )
    fun searchProducts(query: String): Flow<List<ProductEntity>>

    @RawQuery(observedEntities = [ProductEntity::class])
    fun filterProducts(query: SupportSQLiteQuery): Flow<List<ProductEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(products: List<ProductEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(product: ProductEntity)

    @Query(
        """
        DELETE FROM products
        WHERE id NOT IN (SELECT product_id FROM wishlist)
        """,
    )
    suspend fun clearNonWishlist()

    @Query("SELECT COUNT(*) FROM products")
    suspend fun getProductCount(): Int
}
