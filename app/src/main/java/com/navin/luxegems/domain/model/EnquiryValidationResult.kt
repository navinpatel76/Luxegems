package com.navin.luxegems.domain.model

data class EnquiryValidationResult(
    val isValid: Boolean,
    val errors: Map<Field, String> = emptyMap(),
) {
    enum class Field {
        CUSTOMER_NAME,
        CUSTOMER_PHONE,
        CUSTOMER_EMAIL,
        MESSAGE,
        RING_SIZE,
    }
}
