package com.navin.luxegems.domain.usecase.wishlist

import com.navin.luxegems.domain.repository.WishlistRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class GetWishlistCountUseCase @Inject constructor(
    private val wishlistRepository: WishlistRepository,
) {
    operator fun invoke(): Flow<Int> = wishlistRepository.observeWishlistCount()
}
