package com.navin.luxegems.presentation.categories

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.navin.luxegems.domain.model.JewelryCategory
import com.navin.luxegems.data.sync.CatalogSampleSeeder
import com.navin.luxegems.domain.usecase.category.GetCategoriesUseCase
import com.navin.luxegems.domain.usecase.products.RefreshCatalogUseCase
import com.navin.luxegems.domain.util.DefaultCatalogCategories
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.onStart
import kotlinx.coroutines.launch
import javax.inject.Inject

data class CategoriesUiState(
    val categories: List<JewelryCategory> = emptyList(),
    val isLoading: Boolean = true,
    val isRefreshing: Boolean = false,
    val error: String? = null,
    val usingFallbackCategories: Boolean = false,
)

@HiltViewModel
class CategoriesViewModel @Inject constructor(
    private val getCategoriesUseCase: GetCategoriesUseCase,
    private val refreshCatalogUseCase: RefreshCatalogUseCase,
    private val catalogSampleSeeder: CatalogSampleSeeder,
) : ViewModel() {

    private val _uiState = MutableStateFlow(CategoriesUiState())
    val uiState = _uiState.asStateFlow()

    private var hasAttemptedAutoRefresh = false

    init {
        observeCategories()
        refreshIfNeeded()
    }

    private fun observeCategories() {
        viewModelScope.launch {
            getCategoriesUseCase()
                .onStart { _uiState.value = _uiState.value.copy(isLoading = true) }
                .catch { error ->
                    _uiState.value = _uiState.value.copy(
                        categories = DefaultCatalogCategories.all(),
                        isLoading = false,
                        usingFallbackCategories = true,
                        error = error.message,
                    )
                }
                .collect { categories ->
                    val display = categories.ifEmpty { DefaultCatalogCategories.all() }
                    _uiState.value = CategoriesUiState(
                        categories = display,
                        isLoading = false,
                        isRefreshing = _uiState.value.isRefreshing,
                        usingFallbackCategories = categories.isEmpty(),
                    )
                }
        }
    }

    private fun refreshIfNeeded() {
        if (hasAttemptedAutoRefresh) return
        hasAttemptedAutoRefresh = true
        refresh(silent = true)
    }

    fun refresh(silent: Boolean = false) {
        if (_uiState.value.isRefreshing) return
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(
                isRefreshing = !silent,
                error = null,
            )
            val result = refreshCatalogUseCase()
            catalogSampleSeeder.seedIfEmpty()
            _uiState.value = _uiState.value.copy(isRefreshing = false)
            result.exceptionOrNull()?.let {
                if (!silent) {
                    _uiState.value = _uiState.value.copy(
                        error = "Unable to refresh. Showing saved categories.",
                    )
                }
            }
        }
    }

    fun clearError() {
        _uiState.value = _uiState.value.copy(error = null)
    }
}
