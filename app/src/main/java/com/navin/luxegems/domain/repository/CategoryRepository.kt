package com.navin.luxegems.domain.repository

import com.navin.luxegems.domain.model.JewelryCategory
import kotlinx.coroutines.flow.Flow

interface CategoryRepository {
    fun observeCategories(): Flow<List<JewelryCategory>>
    suspend fun getCategoryById(categoryId: String): Result<JewelryCategory>
    suspend fun refreshCategories(): Result<Unit>
}
