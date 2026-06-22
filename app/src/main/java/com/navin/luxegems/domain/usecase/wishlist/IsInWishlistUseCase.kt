package com.navin.luxegems.domain.usecase.wishlist

import com.navin.luxegems.domain.repository.WishlistRepository
import javax.inject.Inject

class IsInWishlistUseCase @Inject constructor(
    private val wishlistRepository: WishlistRepository,
) {
    suspend operator fun invoke(productId: String): Boolean =
        wishlistRepository.isInWishlist(productId)
}
