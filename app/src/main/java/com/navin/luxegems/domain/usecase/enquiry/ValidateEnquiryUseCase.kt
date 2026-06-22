package com.navin.luxegems.domain.usecase.enquiry

import com.navin.luxegems.domain.model.Enquiry
import com.navin.luxegems.domain.model.EnquiryValidationResult
import com.navin.luxegems.util.EnquiryValidator
import javax.inject.Inject

class ValidateEnquiryUseCase @Inject constructor() {

    operator fun invoke(
        enquiry: Enquiry,
        requiresRingSize: Boolean = false,
    ): EnquiryValidationResult = EnquiryValidator.validate(enquiry, requiresRingSize)

    fun requiresRingSize(categoryId: String): Boolean =
        EnquiryValidator.requiresRingSize(categoryId)
}
