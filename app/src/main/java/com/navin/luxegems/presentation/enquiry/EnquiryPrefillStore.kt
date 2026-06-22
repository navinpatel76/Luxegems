package com.navin.luxegems.presentation.enquiry

import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class EnquiryPrefillStore @Inject constructor() {
    var prefilledMessage: String? = null

    fun consumePrefill(): String? {
        val message = prefilledMessage
        prefilledMessage = null
        return message
    }
}
