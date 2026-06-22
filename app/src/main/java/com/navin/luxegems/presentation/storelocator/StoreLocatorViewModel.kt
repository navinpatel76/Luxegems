package com.navin.luxegems.presentation.storelocator

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.navin.luxegems.domain.model.StoreInfo
import com.navin.luxegems.domain.usecase.store.GetStoreInfoUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.stateIn
import javax.inject.Inject

@HiltViewModel
class StoreLocatorViewModel @Inject constructor(
    getStoreInfoUseCase: GetStoreInfoUseCase,
) : ViewModel() {

    val storeInfo = getStoreInfoUseCase()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), null as StoreInfo?)
}
