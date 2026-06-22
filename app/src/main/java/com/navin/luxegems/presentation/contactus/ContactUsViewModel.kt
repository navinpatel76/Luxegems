package com.navin.luxegems.presentation.contactus

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.navin.luxegems.domain.model.Enquiry
import com.navin.luxegems.domain.model.EnquiryValidationResult
import com.navin.luxegems.domain.usecase.enquiry.SubmitEnquiryUseCase
import com.navin.luxegems.domain.usecase.enquiry.ValidateEnquiryUseCase
import com.navin.luxegems.domain.usecase.store.GetStoreInfoUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.util.UUID
import javax.inject.Inject

@HiltViewModel
class ContactUsViewModel @Inject constructor(
    getStoreInfoUseCase: GetStoreInfoUseCase,
    private val submitEnquiryUseCase: SubmitEnquiryUseCase,
    private val validateEnquiryUseCase: ValidateEnquiryUseCase,
) : ViewModel() {

    private val formState = MutableStateFlow(ContactFormState())
    private val submitState = MutableStateFlow(SubmitState())

    val uiState = combine(
        getStoreInfoUseCase(),
        formState,
        submitState,
    ) { storeInfo, form, submit ->
        ContactUsUiState(
            storeName = storeInfo?.storeName ?: "LuxeGems",
            phoneNumber = storeInfo?.phoneNumber.orEmpty(),
            whatsappNumber = storeInfo?.whatsappNumber.orEmpty(),
            email = storeInfo?.email.orEmpty(),
            address = storeInfo?.address.orEmpty(),
            mapLat = storeInfo?.mapLat ?: 19.0760,
            mapLng = storeInfo?.mapLng ?: 72.8777,
            customerName = form.customerName,
            customerPhone = form.customerPhone,
            message = form.message,
            fieldErrors = form.fieldErrors,
            isSubmitting = submit.isSubmitting,
            submitSuccess = submit.submitSuccess,
            submitError = submit.submitError,
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), ContactUsUiState())

    fun updateName(value: String) {
        formState.update { it.copy(customerName = value, fieldErrors = it.fieldErrors - "name") }
    }

    fun updatePhone(value: String) {
        val digits = value.filter { it.isDigit() }.take(10)
        formState.update { it.copy(customerPhone = digits, fieldErrors = it.fieldErrors - "phone") }
    }

    fun updateMessage(value: String) {
        formState.update { it.copy(message = value, fieldErrors = it.fieldErrors - "message") }
    }

    fun submitEnquiry() {
        val form = formState.value
        val enquiry = Enquiry(
            id = UUID.randomUUID().toString(),
            productId = "general_contact",
            productName = "General Contact Enquiry",
            productPrice = 0.0,
            customerName = form.customerName.trim(),
            customerPhone = form.customerPhone.trim(),
            message = form.message.trim(),
        )

        val validation = validateEnquiryUseCase(enquiry)
        if (!validation.isValid) {
            formState.update {
                it.copy(fieldErrors = validation.errors.mapKeys { (field, _) ->
                    when (field) {
                        EnquiryValidationResult.Field.CUSTOMER_NAME -> "name"
                        EnquiryValidationResult.Field.CUSTOMER_PHONE -> "phone"
                        EnquiryValidationResult.Field.MESSAGE -> "message"
                        else -> field.name.lowercase()
                    }
                })
            }
            return
        }

        viewModelScope.launch {
            submitState.update { it.copy(isSubmitting = true, submitError = null, submitSuccess = false) }
            submitEnquiryUseCase(enquiry)
                .onSuccess {
                    submitState.update { SubmitState(submitSuccess = true) }
                    formState.value = ContactFormState()
                }
                .onFailure { error ->
                    submitState.update {
                        SubmitState(submitError = error.message ?: "Unable to submit enquiry")
                    }
                }
        }
    }

    fun resetSubmitState() {
        submitState.value = SubmitState()
    }

    private data class ContactFormState(
        val customerName: String = "",
        val customerPhone: String = "",
        val message: String = "",
        val fieldErrors: Map<String, String> = emptyMap(),
    )

    private data class SubmitState(
        val isSubmitting: Boolean = false,
        val submitSuccess: Boolean = false,
        val submitError: String? = null,
    )
}
