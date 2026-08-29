package com.antiphone.app.ui.home

import androidx.lifecycle.ViewModel
import com.antiphone.app.domain.model.SessionState
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

data class HomeUiState(
    val session: SessionState = SessionState.NeedsSetup,
    val triggerName: String? = null,
    val blockedAppCount: Int = 0,
)

@HiltViewModel
class HomeViewModel @Inject constructor() : ViewModel() {
    private val _state = MutableStateFlow(HomeUiState())
    val state: StateFlow<HomeUiState> = _state.asStateFlow()

    fun onArmToggled(armed: Boolean) {
        val current = _state.value
        if (current.session == SessionState.NeedsSetup || current.session == SessionState.Locked) {
            return
        }
        _state.update {
            it.copy(
                session = if (armed) SessionState.ArmedIdle else SessionState.Disarmed,
            )
        }
    }
}
