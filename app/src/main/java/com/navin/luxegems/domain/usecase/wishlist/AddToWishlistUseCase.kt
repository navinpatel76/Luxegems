package com.navin.luxegems.domain.usecase.wishlist

import com.navin.luxegems.domain.model.WishlistItem
import com.navin.luxegems.domain.repository.WishlistRepository
import javax.inject.Inject

class AddToWishlistUseCase @Inject constructor(
    private val wishlistRepository: WishlistRepository,
) {
    suspend operator fun invoke(item: WishlistItem): Result<Unit> =
        wishlistRepository.addToWishlist(item)
}
