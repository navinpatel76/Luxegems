package com.navin.luxegems.data.repository

import com.navin.luxegems.data.local.dao.WishlistDao
import com.navin.luxegems.data.mapper.WishlistMapper
import com.navin.luxegems.domain.model.WishlistItem
import com.navin.luxegems.domain.repository.WishlistRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class WishlistRepositoryImpl @Inject constructor(
    private val wishlistDao: WishlistDao,
) : WishlistRepository {

    override fun observeWishlist(): Flow<List<WishlistItem>> =
        wishlistDao.getWishlist().map { entities ->
            entities.map(WishlistMapper::entityToDomain)
        }

    override fun observeWishlistCount(): Flow<Int> =
        wishlistDao.getWishlistCount()

    override suspend fun addToWishlist(item: WishlistItem): Result<Unit> = runCatching {
        wishlistDao.addToWishlist(WishlistMapper.domainToEntity(item))
    }

    override suspend fun removeFromWishlist(productId: String): Result<Unit> = runCatching {
        wishlistDao.removeFromWishlist(productId)
    }

    override suspend fun isInWishlist(productId: String): Boolean =
        wishlistDao.isInWishlistOnce(productId)
}
