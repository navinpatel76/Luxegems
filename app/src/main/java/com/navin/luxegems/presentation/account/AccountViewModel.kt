package com.navin.luxegems.presentation.account

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.navin.luxegems.BuildConfig
import com.navin.luxegems.data.local.preferences.CatalogSyncPreferences
import com.navin.luxegems.domain.usecase.products.RefreshCatalogUseCase
import com.navin.luxegems.domain.usecase.store.GetStoreInfoUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class AccountViewModel @Inject constructor(
    getStoreInfoUseCase: GetStoreInfoUseCase,
    catalogSyncPreferences: CatalogSyncPreferences,
    private val refreshCatalogUseCase: RefreshCatalogUseCase,
) : ViewModel() {

    private val isRefreshing = MutableStateFlow(false)
    private val refreshMessage = MutableStateFlow<String?>(null)

    val uiState = combine(
        getStoreInfoUseCase(),
        catalogSyncPreferences.observeLastProductSyncMillis(),
        isRefreshing,
        refreshMessage,
    ) { storeInfo, lastSync, refreshing, message ->
        AccountUiState(
            tagline = storeInfo?.tagline?.ifBlank { "Curated Fine Jewelry" } ?: "Curated Fine Jewelry",
            lastCatalogUpdateMillis = lastSync,
            isRefreshing = refreshing,
            refreshMessage = message,
            appVersion = BuildConfig.VERSION_NAME,
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), AccountUiState())

    fun refreshCatalog() {
        viewModelScope.launch {
            isRefreshing.update { true }
            refreshMessage.update { null }
            refreshCatalogUseCase()
                .onSuccess { refreshMessage.update { "Catalog updated successfully" } }
                .onFailure { refreshMessage.update { "Unable to refresh catalog" } }
            isRefreshing.update { false }
        }
    }

    fun clearRefreshMessage() {
        refreshMessage.update { null }
    }
}
