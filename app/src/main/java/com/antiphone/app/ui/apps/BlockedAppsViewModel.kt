package com.antiphone.app.ui.apps

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.antiphone.app.data.apps.BlockedAppRepository
import com.antiphone.app.data.apps.InstalledAppsRepository
import com.antiphone.app.domain.model.BlockedApp
import com.antiphone.app.domain.model.LaunchableApp
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class AppRow(
    val app: LaunchableApp,
    val blocked: Boolean,
)

@HiltViewModel
class BlockedAppsViewModel @Inject constructor(
    private val blocked: BlockedAppRepository,
    installed: InstalledAppsRepository,
) : ViewModel() {
    private val query = MutableStateFlow("")
    private val catalog = installed.launchableApps()

    val rows: StateFlow<List<AppRow>> = combine(
        blocked.observeAll(),
        query,
    ) { selected, q ->
        val blockedPkgs = selected.filter { it.enabled }.map { it.packageName }.toSet()
        catalog
            .filter { app ->
                q.isBlank() ||
                    app.label.contains(q, ignoreCase = true) ||
                    app.packageName.contains(q, ignoreCase = true)
            }
            .map { AppRow(it, it.packageName in blockedPkgs) }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    val search: StateFlow<String> = query

    fun onSearch(value: String) {
        query.value = value
    }

    fun toggle(row: AppRow) {
        viewModelScope.launch {
            blocked.setBlocked(
                BlockedApp(row.app.packageName, row.app.label),
                !row.blocked,
            )
        }
    }
}
