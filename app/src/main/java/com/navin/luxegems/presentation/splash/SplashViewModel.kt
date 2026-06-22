package com.navin.luxegems.presentation.splash

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.navin.luxegems.data.local.preferences.UserPreferences
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

sealed class SplashDestination {
    data object Onboarding : SplashDestination()
    data object Home : SplashDestination()
}

@HiltViewModel
class SplashViewModel @Inject constructor(
    private val userPreferences: UserPreferences,
) : ViewModel() {

    private val _destination = MutableSharedFlow<SplashDestination>(extraBufferCapacity = 1)
    val destination = _destination.asSharedFlow()

    init {
        startSplashSequence()
    }

    private fun startSplashSequence() {
        viewModelScope.launch {
            delay(SPLASH_DURATION_MILLIS)
            val destination = if (userPreferences.isOnboardingCompleted()) {
                SplashDestination.Home
            } else {
                SplashDestination.Onboarding
            }
            _destination.emit(destination)
        }
    }

    companion object {
        const val SPLASH_DURATION_MILLIS = 2_500L
    }
}
