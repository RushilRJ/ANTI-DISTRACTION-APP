package com.antiphone.app.ui.arrival

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.antiphone.app.data.reminder.EntryReminderRepository
import com.antiphone.app.domain.model.EntryReminder
import com.antiphone.app.domain.model.VisitPrep
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

@HiltViewModel
class ArrivalViewModel @Inject constructor(
    private val repository: EntryReminderRepository,
) : ViewModel() {
    val pending: StateFlow<List<EntryReminder>> = repository.observeAll()
        .map(VisitPrep::pending)
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    fun setDone(id: Long, done: Boolean) {
        viewModelScope.launch { repository.setDone(id, done) }
    }
}
