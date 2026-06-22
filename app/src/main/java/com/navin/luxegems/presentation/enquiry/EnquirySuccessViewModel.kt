package com.navin.luxegems.presentation.enquiry

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.navin.luxegems.data.local.dao.EnquiryDao
import com.navin.luxegems.data.local.dao.ProductDao
import com.navin.luxegems.data.mapper.EnquiryMapper
import com.navin.luxegems.data.mapper.ProductMapper
import com.navin.luxegems.domain.model.Enquiry
import com.navin.luxegems.domain.model.JewelryProduct
import com.navin.luxegems.navigation.Screen
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class EnquirySuccessUiState(
    val enquiryId: String = "",
    val enquiry: Enquiry? = null,
    val product: JewelryProduct? = null,
    val submittedAt: Long? = null,
    val isLoading: Boolean = true,
) {
    fun toEnquiryUiState(): EnquiryUiState = EnquiryUiState(
        currentStep = EnquiryStep.SUCCESS,
        product = product,
        isLoading = false,
        submittedEnquiryId = enquiryId,
        submittedAt = submittedAt ?: enquiry?.createdAt,
        customerName = enquiry?.customerName.orEmpty(),
        customerPhone = enquiry?.customerPhone.orEmpty(),
        customerEmail = enquiry?.customerEmail.orEmpty(),
    )
}

@HiltViewModel
class EnquirySuccessViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val enquiryDao: EnquiryDao,
    private val productDao: ProductDao,
) : ViewModel() {

    private val enquiryId: String =
        savedStateHandle.get<String>(Screen.EnquirySuccess.ENQUIRY_ID).orEmpty()

    private val _uiState = MutableStateFlow(EnquirySuccessUiState(enquiryId = enquiryId))
    val uiState = _uiState.asStateFlow()

    fun loadEnquiry() {
        if (enquiryId.isBlank()) {
            _uiState.update { it.copy(isLoading = false) }
            return
        }
        viewModelScope.launch {
            val entity = enquiryDao.getEnquiryById(enquiryId)
            val enquiry = entity?.let(EnquiryMapper::entityToDomain)
            val product = enquiry?.productId?.let { id ->
                productDao.getProductByIdOnce(id)?.let(ProductMapper::entityToDomain)
            }
            _uiState.update {
                it.copy(
                    enquiry = enquiry,
                    product = product,
                    submittedAt = enquiry?.createdAt,
                    isLoading = false,
                )
            }
        }
    }

    fun formatEnquiryId(rawId: String?): String {
        if (rawId.isNullOrBlank()) return "#LG--------"
        val compact = rawId.replace("-", "").uppercase().take(8)
        return "#LG$compact"
    }
}
