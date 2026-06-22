package com.navin.luxegems.util

import com.navin.luxegems.domain.enums.JewelryCategoryType
import com.navin.luxegems.domain.model.Enquiry
import com.navin.luxegems.domain.model.EnquiryValidationResult

object EnquiryValidator {

    const val MAX_MESSAGE_LENGTH = 1000
    const val MAX_NAME_LENGTH = 100
    const val MIN_NAME_LENGTH = 2

    private val PHONE_REGEX = Regex("^[6-9]\\d{9}$")
    private val EMAIL_REGEX = Regex("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$")
    private val NAME_REGEX = Regex("^[\\p{L}\\s'.-]+$")
    private val PRODUCT_ID_REGEX = Regex("^[a-zA-Z0-9_]+$")
    private val HTML_TAG_REGEX = Regex("<[^>]*>")
    private val DANGEROUS_CHARS_REGEX = Regex("[<>\"'%;()&+]")

    fun sanitize(input: String): String =
        input
            .replace(HTML_TAG_REGEX, "")
            .replace(DANGEROUS_CHARS_REGEX, "")
            .trim()
            .take(MAX_MESSAGE_LENGTH)

    fun sanitizeEnquiry(enquiry: Enquiry): Enquiry = enquiry.copy(
        productId = sanitizeProductId(enquiry.productId),
        productName = sanitize(enquiry.productName).take(200),
        customerName = sanitizeName(enquiry.customerName),
        customerPhone = sanitizePhone(enquiry.customerPhone),
        customerEmail = enquiry.customerEmail?.trim()?.takeIf { it.isNotBlank() }?.let(::sanitizeEmail),
        ringSize = enquiry.ringSize?.trim()?.takeIf { it.isNotBlank() }?.let { sanitize(it).take(20) },
        message = sanitize(enquiry.message),
    )

    fun validate(
        enquiry: Enquiry,
        requiresRingSize: Boolean = false,
    ): EnquiryValidationResult {
        val errors = mutableMapOf<EnquiryValidationResult.Field, String>()

        if (enquiry.productId.isBlank() || !PRODUCT_ID_REGEX.matches(enquiry.productId)) {
            return EnquiryValidationResult(
                isValid = false,
                errors = mapOf(EnquiryValidationResult.Field.MESSAGE to "Invalid product reference"),
            )
        }

        if (enquiry.customerName.isBlank()) {
            errors[EnquiryValidationResult.Field.CUSTOMER_NAME] = "Name is required"
        } else if (enquiry.customerName.length < MIN_NAME_LENGTH) {
            errors[EnquiryValidationResult.Field.CUSTOMER_NAME] = "Enter a valid name"
        } else if (enquiry.customerName.length > MAX_NAME_LENGTH) {
            errors[EnquiryValidationResult.Field.CUSTOMER_NAME] =
                "Name must be under $MAX_NAME_LENGTH characters"
        } else if (!NAME_REGEX.matches(enquiry.customerName)) {
            errors[EnquiryValidationResult.Field.CUSTOMER_NAME] = "Name contains invalid characters"
        }

        if (enquiry.customerPhone.isBlank()) {
            errors[EnquiryValidationResult.Field.CUSTOMER_PHONE] = "Phone number is required"
        } else if (!PHONE_REGEX.matches(enquiry.customerPhone)) {
            errors[EnquiryValidationResult.Field.CUSTOMER_PHONE] = "Enter a valid 10-digit phone number"
        }

        enquiry.customerEmail?.takeIf { it.isNotBlank() }?.let { email ->
            if (!EMAIL_REGEX.matches(email)) {
                errors[EnquiryValidationResult.Field.CUSTOMER_EMAIL] = "Enter a valid email address"
            }
        }

        if (enquiry.message.length > MAX_MESSAGE_LENGTH) {
            errors[EnquiryValidationResult.Field.MESSAGE] =
                "Message must be under $MAX_MESSAGE_LENGTH characters"
        }

        if (requiresRingSize && enquiry.ringSize.isNullOrBlank()) {
            errors[EnquiryValidationResult.Field.RING_SIZE] = "Please select a ring size"
        }

        return EnquiryValidationResult(
            isValid = errors.isEmpty(),
            errors = errors,
        )
    }

    fun requiresRingSize(categoryId: String): Boolean =
        categoryId.equals(JewelryCategoryType.RINGS.id, ignoreCase = true)

    private fun sanitizeName(name: String): String =
        sanitize(name).take(MAX_NAME_LENGTH)

    private fun sanitizePhone(phone: String): String =
        phone.filter { it.isDigit() }.take(10)

    private fun sanitizeEmail(email: String): String =
        sanitize(email).take(254)

    private fun sanitizeProductId(productId: String): String =
        productId.filter { it.isLetterOrDigit() || it == '_' }.take(64)
}
