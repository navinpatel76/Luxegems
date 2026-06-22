package com.navin.luxegems.domain.usecase.enquiry

import com.navin.luxegems.domain.model.Enquiry
import com.navin.luxegems.domain.repository.EnquiryRepository
import com.navin.luxegems.util.EnquiryRateLimiter
import com.navin.luxegems.util.EnquiryValidator
import javax.inject.Inject

class SubmitEnquiryUseCase @Inject constructor(
    private val enquiryRepository: EnquiryRepository,
    private val validateEnquiryUseCase: ValidateEnquiryUseCase,
    private val enquiryRateLimiter: EnquiryRateLimiter,
) {
    suspend operator fun invoke(enquiry: Enquiry): Result<Unit> {
        enquiryRateLimiter.ensureCanSubmit().onFailure { return Result.failure(it) }

        val sanitized = EnquiryValidator.sanitizeEnquiry(enquiry)
        val validation = validateEnquiryUseCase(sanitized)
        if (!validation.isValid) {
            val message = validation.errors.values.firstOrNull() ?: "Invalid enquiry"
            return Result.failure(IllegalArgumentException(message))
        }

        return enquiryRepository.submitEnquiry(sanitized).onSuccess {
            enquiryRateLimiter.recordSubmission()
        }
    }
}
