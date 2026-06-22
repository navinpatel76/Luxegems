package com.navin.luxegems.domain.usecase.products

import com.navin.luxegems.data.remote.firebase.FirebaseAppCheckGate
import com.navin.luxegems.data.sync.CatalogSampleSeeder
import com.navin.luxegems.domain.repository.CategoryRepository
import com.navin.luxegems.domain.repository.ProductRepository
import javax.inject.Inject

class RefreshCatalogUseCase @Inject constructor(
    private val productRepository: ProductRepository,
    private val categoryRepository: CategoryRepository,
    private val appCheckGate: FirebaseAppCheckGate,
    private val catalogSampleSeeder: CatalogSampleSeeder,
) {
    suspend operator fun invoke(): Result<Unit> {
        appCheckGate.awaitTokenIfNeeded()
        val productsResult = productRepository.refreshCatalog()
        if (productsResult.isFailure) {
            catalogSampleSeeder.seedIfEmpty()
            return productsResult
        }
        val categoriesResult = categoryRepository.refreshCategories()
        catalogSampleSeeder.seedIfEmpty()
        return categoriesResult
    }
}
