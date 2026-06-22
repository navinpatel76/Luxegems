package com.navin.luxegems.domain.usecase.enquiry

import com.navin.luxegems.domain.model.Enquiry
import com.navin.luxegems.domain.repository.EnquiryRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class GetEnquiryHistoryUseCase @Inject constructor(
    private val enquiryRepository: EnquiryRepository,
) {
    operator fun invoke(): Flow<List<Enquiry>> =
        enquiryRepository.observeEnquiryHistory()
}
