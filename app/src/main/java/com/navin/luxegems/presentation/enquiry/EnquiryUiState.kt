package com.navin.luxegems.presentation.enquiry

import com.navin.luxegems.domain.model.JewelryProduct

enum class DeliveryPreference(val label: String, val description: String, val emoji: String) {
    VISIT_STORE("Visit Store", "Come see the jewelry in person", "🏪"),
    HOME_DELIVERY("Home Delivery", "We'll arrange delivery", "🚚"),
    CALL_BACK("Call Back", "Our expert will call you", "📞"),
}

enum class EnquiryStep(val label: String, val emoji: String) {
    DETAILS("Details", "💬"),
    PREFERENCE("Pickup/Delivery", "📍"),
    REVIEW("Review", "📋"),
    SUCCESS("Done", "✅"),
}

data class EnquiryUiState(
    val currentStep: EnquiryStep = EnquiryStep.DETAILS,
    val product: JewelryProduct? = null,
    val isLoading: Boolean = true,
    val isSubmitting: Boolean = false,
    val customerName: String = "",
    val customerPhone: String = "",
    val customerEmail: String = "",
    val specialRequest: String = "",
    val deliveryPreference: DeliveryPreference = DeliveryPreference.VISIT_STORE,
    val fieldErrors: Map<String, String> = emptyMap(),
    val submitError: String? = null,
    val submittedEnquiryId: String? = null,
    val submittedAt: Long? = null,
)
