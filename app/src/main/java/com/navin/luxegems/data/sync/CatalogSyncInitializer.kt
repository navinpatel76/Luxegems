package com.navin.luxegems.data.sync

import com.navin.luxegems.data.remote.firebase.FirebaseAppCheckGate
import com.navin.luxegems.data.repository.CategoryRepositoryImpl
import com.navin.luxegems.data.repository.ProductRepositoryImpl
import com.navin.luxegems.di.ApplicationScope
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class CatalogSyncInitializer @Inject constructor(
    private val productRepository: ProductRepositoryImpl,
    private val categoryRepository: CategoryRepositoryImpl,
    private val catalogSampleSeeder: CatalogSampleSeeder,
    private val appCheckGate: FirebaseAppCheckGate,
    @ApplicationScope private val applicationScope: CoroutineScope,
) {

    fun initialize() {
        applicationScope.launch {
            appCheckGate.awaitTokenIfNeeded()
            productRepository.syncIfStale()
            categoryRepository.syncIfStale()
            catalogSampleSeeder.seedIfEmpty()
        }
    }
}
