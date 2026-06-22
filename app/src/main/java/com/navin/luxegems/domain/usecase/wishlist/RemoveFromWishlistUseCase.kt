package com.navin.luxegems.domain.usecase.wishlist

import com.navin.luxegems.domain.repository.WishlistRepository
import javax.inject.Inject

class RemoveFromWishlistUseCase @Inject constructor(
    private val wishlistRepository: WishlistRepository,
) {
    suspend operator fun invoke(productId: String): Result<Unit> =
        wishlistRepository.removeFromWishlist(productId)
}
