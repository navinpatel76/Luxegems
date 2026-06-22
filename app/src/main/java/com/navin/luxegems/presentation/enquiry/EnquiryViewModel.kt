package com.navin.luxegems.presentation.enquiry

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.navin.luxegems.domain.model.Enquiry
import com.navin.luxegems.domain.model.EnquiryValidationResult
import com.navin.luxegems.domain.usecase.enquiry.SubmitEnquiryUseCase
import com.navin.luxegems.domain.usecase.enquiry.ValidateEnquiryUseCase
import com.navin.luxegems.domain.usecase.products.GetProductByIdUseCase
import com.navin.luxegems.navigation.Screen
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.util.UUID
import javax.inject.Inject

@HiltViewModel
class EnquiryViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val getProductByIdUseCase: GetProductByIdUseCase,
    private val submitEnquiryUseCase: SubmitEnquiryUseCase,
    private val validateEnquiryUseCase: ValidateEnquiryUseCase,
    private val prefillStore: EnquiryPrefillStore,
) : ViewModel() {

    private val productId: String =
        savedStateHandle.get<String>(Screen.Enquiry.PRODUCT_ID).orEmpty()

    private val _uiState = MutableStateFlow(EnquiryUiState())
    val uiState = _uiState.asStateFlow()

    init {
        loadProduct()
    }

    private fun loadProduct() {
        if (productId.isBlank()) {
            _uiState.update { it.copy(isLoading = false) }
            return
        }
        viewModelScope.launch {
            val prefill = prefillStore.consumePrefill().orEmpty()
            getProductByIdUseCase(productId)
                .onSuccess { product ->
                    _uiState.update {
                        it.copy(
                            product = product,
                            isLoading = false,
                            specialRequest = prefill,
                        )
                    }
                }
                .onFailure {
                    _uiState.update { it.copy(isLoading = false) }
                }
        }
    }

    fun updateCustomerName(value: String) {
        _uiState.update { it.copy(customerName = value, fieldErrors = it.fieldErrors - "name") }
    }

    fun updateCustomerPhone(value: String) {
        val digits = value.filter { it.isDigit() }.take(10)
        _uiState.update { it.copy(customerPhone = digits, fieldErrors = it.fieldErrors - "phone") }
    }

    fun updateCustomerEmail(value: String) {
        _uiState.update { it.copy(customerEmail = value, fieldErrors = it.fieldErrors - "email") }
    }

    fun updateSpecialRequest(value: String) {
        _uiState.update { it.copy(specialRequest = value) }
    }

    fun selectDeliveryPreference(preference: DeliveryPreference) {
        _uiState.update { it.copy(deliveryPreference = preference) }
    }

    fun goToNextStep() {
        val state = _uiState.value
        when (state.currentStep) {
            EnquiryStep.DETAILS -> {
                val errors = validateStepOne(state)
                if (errors.isNotEmpty()) {
                    _uiState.update { it.copy(fieldErrors = errors) }
                    return
                }
                _uiState.update { it.copy(currentStep = EnquiryStep.PREFERENCE, fieldErrors = emptyMap()) }
            }
            EnquiryStep.PREFERENCE -> {
                _uiState.update { it.copy(currentStep = EnquiryStep.REVIEW) }
            }
            EnquiryStep.REVIEW -> submitEnquiry()
            EnquiryStep.SUCCESS -> Unit
        }
    }

    fun goToPreviousStep() {
        val previous = when (_uiState.value.currentStep) {
            EnquiryStep.DETAILS -> return
            EnquiryStep.PREFERENCE -> EnquiryStep.DETAILS
            EnquiryStep.REVIEW -> EnquiryStep.PREFERENCE
            EnquiryStep.SUCCESS -> return
        }
        _uiState.update { it.copy(currentStep = previous, submitError = null) }
    }

    private fun validateStepOne(state: EnquiryUiState): Map<String, String> {
        val enquiry = buildEnquiry(state, id = "temp")
        val result = validateEnquiryUseCase(enquiry, requiresRingSize = false)
        return result.errors.mapKeys { (field, _) ->
            when (field) {
                EnquiryValidationResult.Field.CUSTOMER_NAME -> "name"
                EnquiryValidationResult.Field.CUSTOMER_PHONE -> "phone"
                EnquiryValidationResult.Field.CUSTOMER_EMAIL -> "email"
                EnquiryValidationResult.Field.MESSAGE -> "message"
                EnquiryValidationResult.Field.RING_SIZE -> "ringSize"
            }
        }
    }

    private fun submitEnquiry() {
        val state = _uiState.value
        val product = state.product ?: return

        val enquiryId = UUID.randomUUID().toString()
        val enquiry = buildEnquiry(state, id = enquiryId)

        viewModelScope.launch {
            _uiState.update { it.copy(isSubmitting = true, submitError = null) }
            val result = submitEnquiryUseCase(enquiry)
            result.fold(
                onSuccess = {
                    _uiState.update {
                        it.copy(
                            isSubmitting = false,
                            currentStep = EnquiryStep.SUCCESS,
                            submittedEnquiryId = enquiryId,
                            submittedAt = System.currentTimeMillis(),
                        )
                    }
                },
                onFailure = { error ->
                    _uiState.update {
                        it.copy(
                            isSubmitting = false,
                            submitError = error.message ?: "Unable to submit enquiry",
                        )
                    }
                },
            )
        }
    }

    private fun buildEnquiry(state: EnquiryUiState, id: String): Enquiry {
        val product = state.product ?: error("Product required")
        val message = buildString {
            appendLine("Delivery preference: ${state.deliveryPreference.label}")
            if (state.specialRequest.isNotBlank()) {
                appendLine()
                append("Special request: ${state.specialRequest.trim()}")
            }
        }.trim()

        return Enquiry(
            id = id,
            productId = product.id,
            productName = product.name,
            productPrice = product.price,
            customerName = state.customerName.trim(),
            customerPhone = state.customerPhone.trim(),
            customerEmail = state.customerEmail.trim().ifBlank { null },
            message = message,
        )
    }

    fun formatEnquiryId(rawId: String?): String {
        if (rawId.isNullOrBlank()) return "#LG--------"
        val compact = rawId.replace("-", "").uppercase().take(8)
        return "#LG$compact"
    }
}
