package com.navin.luxegems.data.remote.firebase

import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import com.navin.luxegems.data.remote.dto.BannerDto
import com.navin.luxegems.data.remote.dto.CategoryDto
import com.navin.luxegems.data.remote.dto.EnquiryDto
import com.navin.luxegems.data.remote.dto.ProductDto
import com.navin.luxegems.util.LuxeLog
import kotlinx.coroutines.tasks.await
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class FirestoreProductSource @Inject constructor(
    private val firestore: FirebaseFirestore,
) {

    suspend fun getAllProducts(): Result<List<ProductDto>> = runCatching {
        firestore.collection(COLLECTION_PRODUCTS)
            .get()
            .await()
            .documents
            .mapNotNull(FirestoreDocumentMapper::toProductDto)
    }.onFailure { error ->
        LuxeLog.w(TAG, "getAllProducts failed", error)
    }

    suspend fun getProductsUpdatedSince(timestamp: Long): Result<List<ProductDto>> = runCatching {
        firestore.collection(COLLECTION_PRODUCTS)
            .whereGreaterThan(FIELD_UPDATED_AT, timestamp)
            .get()
            .await()
            .documents
            .mapNotNull(FirestoreDocumentMapper::toProductDto)
    }.onFailure { error ->
        LuxeLog.w(TAG, "getProductsUpdatedSince failed", error)
    }

    suspend fun getCategories(): Result<List<CategoryDto>> = runCatching {
        firestore.collection(COLLECTION_CATEGORIES)
            .orderBy(FIELD_DISPLAY_ORDER, Query.Direction.ASCENDING)
            .get()
            .await()
            .documents
            .mapNotNull(FirestoreDocumentMapper::toCategoryDto)
    }.onFailure { error ->
        LuxeLog.w(TAG, "getCategories failed", error)
    }

    suspend fun getBanners(): Result<List<BannerDto>> = runCatching {
        firestore.collection(COLLECTION_BANNERS)
            .orderBy(FIELD_DISPLAY_ORDER, Query.Direction.ASCENDING)
            .get()
            .await()
            .documents
            .mapNotNull(FirestoreDocumentMapper::toBannerDto)
    }.onFailure { error ->
        LuxeLog.w(TAG, "getBanners failed", error)
    }

    suspend fun submitEnquiry(enquiry: EnquiryDto): Result<String> = runCatching {
        val documentRef = if (enquiry.id.isNotBlank()) {
            firestore.collection(COLLECTION_ENQUIRIES).document(enquiry.id)
        } else {
            firestore.collection(COLLECTION_ENQUIRIES).document()
        }
        documentRef.set(FirestoreDocumentMapper.enquiryToMap(enquiry)).await()
        documentRef.id
    }.onFailure { error ->
        LuxeLog.w(TAG, "submitEnquiry failed", error)
    }

    companion object {
        private const val TAG = "FirestoreProductSource"

        const val COLLECTION_PRODUCTS = "products"
        const val COLLECTION_CATEGORIES = "categories"
        const val COLLECTION_BANNERS = "banners"
        const val COLLECTION_ENQUIRIES = "enquiries"

        private const val FIELD_UPDATED_AT = "updatedAt"
        private const val FIELD_DISPLAY_ORDER = "displayOrder"
    }
}
