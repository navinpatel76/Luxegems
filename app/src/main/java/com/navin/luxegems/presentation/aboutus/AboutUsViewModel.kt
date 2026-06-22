package com.navin.luxegems.presentation.aboutus

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.navin.luxegems.domain.usecase.store.GetStoreInfoUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import javax.inject.Inject

@HiltViewModel
class AboutUsViewModel @Inject constructor(
    getStoreInfoUseCase: GetStoreInfoUseCase,
) : ViewModel() {

    val uiState = getStoreInfoUseCase()
        .map { storeInfo -> storeInfo?.toAboutUiState() ?: AboutUsUiState() }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), AboutUsUiState())
}
