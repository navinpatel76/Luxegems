package com.navin.luxegems.domain.usecase.category

import com.navin.luxegems.domain.model.JewelryCategory
import com.navin.luxegems.domain.repository.CategoryRepository
import javax.inject.Inject

class GetCategoryByIdUseCase @Inject constructor(
    private val categoryRepository: CategoryRepository,
) {
    suspend operator fun invoke(categoryId: String): Result<JewelryCategory> =
        categoryRepository.getCategoryById(categoryId)
}
