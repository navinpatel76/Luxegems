package com.navin.luxegems.domain.repository

import com.navin.luxegems.domain.model.WishlistItem
import kotlinx.coroutines.flow.Flow

interface WishlistRepository {
    fun observeWishlist(): Flow<List<WishlistItem>>
    fun observeWishlistCount(): Flow<Int>
    suspend fun addToWishlist(item: WishlistItem): Result<Unit>
    suspend fun removeFromWishlist(productId: String): Result<Unit>
    suspend fun isInWishlist(productId: String): Boolean
}
