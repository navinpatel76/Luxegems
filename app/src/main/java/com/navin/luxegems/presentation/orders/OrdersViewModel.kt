package com.navin.luxegems.presentation.orders

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.navin.luxegems.data.local.dao.ProductDao
import com.navin.luxegems.domain.model.EnquiryStatus
import com.navin.luxegems.domain.usecase.enquiry.GetEnquiryHistoryUseCase
import com.navin.luxegems.domain.usecase.store.GetStoreInfoUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.onStart
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class OrdersViewModel @Inject constructor(
    private val getEnquiryHistoryUseCase: GetEnquiryHistoryUseCase,
    private val getStoreInfoUseCase: GetStoreInfoUseCase,
    private val productDao: ProductDao,
) : ViewModel() {

    private val _uiState = MutableStateFlow(OrdersUiState())
    val uiState = _uiState.asStateFlow()

    init {
        loadStorePhone()
        observeEnquiries()
    }

    private fun loadStorePhone() {
        viewModelScope.launch {
            val phone = runCatching {
                getStoreInfoUseCase().first().phoneNumber
            }.getOrDefault("")
            _uiState.update { it.copy(storePhone = phone) }
        }
    }

    private fun observeEnquiries() {
        viewModelScope.launch {
            getEnquiryHistoryUseCase()
                .onStart { _uiState.update { it.copy(isLoading = true) } }
                .catch { _uiState.update { it.copy(isLoading = false) } }
                .collect { enquiries ->
                    val items = enquiries.map { enquiry ->
                        val thumbnail = productDao.getProductByIdOnce(enquiry.productId)
                            ?.thumbnail_url
                            .orEmpty()
                        EnquiryHistoryItem(
                            enquiry = enquiry,
                            thumbnailUrl = thumbnail,
                        )
                    }
                    _uiState.update {
                        it.copy(items = items, isLoading = false)
                    }
                }
        }
    }

    fun formatEnquiryId(rawId: String): String {
        val compact = rawId.replace("-", "").uppercase().take(8)
        return "#LG$compact"
    }

    fun statusLabel(status: String): String = when (status.lowercase()) {
        EnquiryStatus.CONTACTED -> "🟢 Contacted"
        EnquiryStatus.CLOSED -> "✅ Completed"
        else -> "🟡 Pending"
    }
}
