package com.navin.luxegems.domain.repository

import com.navin.luxegems.domain.model.JewelryProduct
import kotlinx.coroutines.flow.Flow

interface ProductRepository {
    fun observeFeaturedProducts(): Flow<List<JewelryProduct>>
    fun observeNewArrivals(): Flow<List<JewelryProduct>>
    fun observeBestSellers(): Flow<List<JewelryProduct>>
    fun observeWeddingCollection(): Flow<List<JewelryProduct>>
    fun observeProductsByCategory(categoryId: String): Flow<List<JewelryProduct>>
    fun observeAllProducts(): Flow<List<JewelryProduct>>
    suspend fun getProductById(productId: String): Result<JewelryProduct>
    suspend fun searchProducts(query: String): Result<List<JewelryProduct>>
    suspend fun refreshCatalog(): Result<Unit>
}
