package com.antiphone.app.data.prefs

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.antiphone.app.domain.model.SessionState
import com.antiphone.app.domain.session.SessionSnapshot
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map

private val Context.dataStore by preferencesDataStore(name = "antiphone_prefs")

data class UserSettings(
    val emergencyCountdownSeconds: Int = 60,
    val tempUnlockMinutes: Int = 15,
    val disconnectGraceSeconds: Int = 25,
    val onboardingComplete: Boolean = false,
)

@Singleton
class PrefsRepository @Inject constructor(
    @ApplicationContext context: Context,
) {
    private val store = context.dataStore

    val settings: Flow<UserSettings> = store.data.map { p ->
        UserSettings(
            emergencyCountdownSeconds = p[EMERGENCY] ?: 60,
            tempUnlockMinutes = p[TEMP_UNLOCK] ?: 15,
            disconnectGraceSeconds = p[GRACE] ?: 25,
            onboardingComplete = p[ONBOARDING] ?: false,
        )
    }

    suspend fun settingsOnce(): UserSettings = settings.first()

    suspend fun setEmergencyCountdown(seconds: Int) {
        store.edit { it[EMERGENCY] = seconds.coerceIn(15, 180) }
    }

    suspend fun setTempUnlockMinutes(minutes: Int) {
        store.edit { it[TEMP_UNLOCK] = minutes.coerceIn(5, 60) }
    }

    suspend fun setDisconnectGrace(seconds: Int) {
        store.edit { it[GRACE] = seconds.coerceIn(5, 60) }
    }

    suspend fun setOnboardingComplete() {
        store.edit { it[ONBOARDING] = true }
    }

    suspend fun saveSnapshot(snapshot: SessionSnapshot) {
        store.edit {
            it[ARMED] = snapshot.armed
            it[STATE] = snapshot.state.name
            it[PRESENT] = snapshot.triggerPresent
            it[SETUP] = snapshot.setupComplete
            if (snapshot.graceUntilEpochMs == null) it.remove(GRACE_UNTIL) else {
                it[GRACE_UNTIL] = snapshot.graceUntilEpochMs
            }
            if (snapshot.tempUnlockUntilEpochMs == null) it.remove(TEMP_UNTIL) else {
                it[TEMP_UNTIL] = snapshot.tempUnlockUntilEpochMs
            }
        }
    }

    suspend fun loadSnapshot(): SessionSnapshot {
        val p = store.data.first()
        val state = runCatching { SessionState.valueOf(p[STATE] ?: SessionState.NeedsSetup.name) }
            .getOrDefault(SessionState.NeedsSetup)
        return SessionSnapshot(
            state = state,
            armed = p[ARMED] ?: false,
            triggerPresent = p[PRESENT] ?: false,
            setupComplete = p[SETUP] ?: false,
            graceUntilEpochMs = p[GRACE_UNTIL],
            tempUnlockUntilEpochMs = p[TEMP_UNTIL],
        )
    }

    private companion object {
        val EMERGENCY = intPreferencesKey("emergency_seconds")
        val TEMP_UNLOCK = intPreferencesKey("temp_unlock_minutes")
        val GRACE = intPreferencesKey("grace_seconds")
        val ONBOARDING = booleanPreferencesKey("onboarding_complete")
        val ARMED = booleanPreferencesKey("armed")
        val STATE = stringPreferencesKey("session_state")
        val PRESENT = booleanPreferencesKey("trigger_present")
        val SETUP = booleanPreferencesKey("setup_complete")
        val GRACE_UNTIL = longPreferencesKey("grace_until")
        val TEMP_UNTIL = longPreferencesKey("temp_until")
    }
}
