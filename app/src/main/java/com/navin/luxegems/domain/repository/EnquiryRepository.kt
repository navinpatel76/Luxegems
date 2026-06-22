package com.navin.luxegems.domain.repository

import com.navin.luxegems.domain.model.Enquiry
import kotlinx.coroutines.flow.Flow

interface EnquiryRepository {
    suspend fun submitEnquiry(enquiry: Enquiry): Result<Unit>
    fun observeEnquiryHistory(): Flow<List<Enquiry>>
}
