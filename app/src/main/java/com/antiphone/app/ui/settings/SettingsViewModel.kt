package com.antiphone.app.ui.settings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.antiphone.app.data.prefs.PrefsRepository
import com.antiphone.app.data.prefs.UserSettings
import com.antiphone.app.domain.reminder.RoomEntryCoordinator
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

@HiltViewModel
class SettingsViewModel @Inject constructor(
    private val prefs: PrefsRepository,
    private val roomEntry: RoomEntryCoordinator,
) : ViewModel() {
    val settings: StateFlow<UserSettings> = prefs.settings
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), UserSettings())

    fun setEmergency(seconds: Int) {
        viewModelScope.launch { prefs.setEmergencyCountdown(seconds) }
    }

    fun setUnlockMinutes(minutes: Int) {
        viewModelScope.launch { prefs.setTempUnlockMinutes(minutes) }
    }

    fun setGrace(seconds: Int) {
        viewModelScope.launch { prefs.setDisconnectGrace(seconds) }
    }

    fun previewArrival() {
        viewModelScope.launch { roomEntry.onEnteredRoom(forceShow = true) }
    }
}
