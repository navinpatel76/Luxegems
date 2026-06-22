package com.navin.luxegems.data.repository

import com.navin.luxegems.data.local.dao.EnquiryDao
import com.navin.luxegems.data.mapper.EnquiryMapper
import com.navin.luxegems.data.remote.firebase.FirestoreProductSource
import com.navin.luxegems.domain.model.Enquiry
import com.navin.luxegems.domain.repository.EnquiryRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.util.UUID
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class EnquiryRepositoryImpl @Inject constructor(
    private val enquiryDao: EnquiryDao,
    private val firestoreSource: FirestoreProductSource,
) : EnquiryRepository {

    override suspend fun submitEnquiry(enquiry: Enquiry): Result<Unit> {
        val enquiryWithId = if (enquiry.id.isBlank()) {
            enquiry.copy(id = UUID.randomUUID().toString())
        } else {
            enquiry
        }

        val remoteResult = firestoreSource.submitEnquiry(
            EnquiryMapper.domainToDto(enquiryWithId),
        )

        return remoteResult.fold(
            onSuccess = { remoteId ->
                val saved = enquiryWithId.copy(id = remoteId)
                enquiryDao.insertEnquiry(EnquiryMapper.domainToEntity(saved))
                Result.success(Unit)
            },
            onFailure = { error ->
                // Persist locally even when remote write fails (offline enquiry queue).
                enquiryDao.insertEnquiry(EnquiryMapper.domainToEntity(enquiryWithId))
                Result.failure(error)
            },
        )
    }

    override fun observeEnquiryHistory(): Flow<List<Enquiry>> =
        enquiryDao.getEnquiryHistory().map { entities ->
            entities.map(EnquiryMapper::entityToDomain)
        }
}
