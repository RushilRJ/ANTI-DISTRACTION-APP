package com.antiphone.app.ui.navigation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.antiphone.app.data.prefs.PrefsRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn

data class AppBootstrap(
    val loaded: Boolean = false,
    val onboarded: Boolean = false,
)

@HiltViewModel
class AppViewModel @Inject constructor(
    prefs: PrefsRepository,
) : ViewModel() {
    val bootstrap: StateFlow<AppBootstrap> = prefs.settings
        .map { AppBootstrap(loaded = true, onboarded = it.onboardingComplete) }
        .stateIn(viewModelScope, SharingStarted.Eagerly, AppBootstrap())
}
