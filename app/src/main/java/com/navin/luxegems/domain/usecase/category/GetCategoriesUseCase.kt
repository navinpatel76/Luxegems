package com.navin.luxegems.domain.usecase.category

import com.navin.luxegems.domain.model.JewelryCategory
import com.navin.luxegems.domain.repository.CategoryRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class GetCategoriesUseCase @Inject constructor(
    private val categoryRepository: CategoryRepository,
) {
    operator fun invoke(): Flow<List<JewelryCategory>> =
        categoryRepository.observeCategories()
}
