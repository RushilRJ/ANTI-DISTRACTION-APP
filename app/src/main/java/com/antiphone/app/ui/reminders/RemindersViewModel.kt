package com.antiphone.app.ui.reminders

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.antiphone.app.data.reminder.EntryReminderRepository
import com.antiphone.app.domain.model.EntryReminder
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

@HiltViewModel
class RemindersViewModel @Inject constructor(
    private val repository: EntryReminderRepository,
) : ViewModel() {
    val reminders: StateFlow<List<EntryReminder>> = repository.observeAll()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    fun save(reminder: EntryReminder) {
        viewModelScope.launch { repository.save(reminder) }
    }

    fun delete(id: Long) {
        viewModelScope.launch { repository.delete(id) }
    }

    fun setEnabled(reminder: EntryReminder, enabled: Boolean) {
        viewModelScope.launch { repository.save(reminder.copy(enabled = enabled)) }
    }
}
