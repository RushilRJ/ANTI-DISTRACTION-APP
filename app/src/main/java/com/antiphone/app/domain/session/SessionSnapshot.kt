package com.antiphone.app.domain.session

import com.antiphone.app.domain.model.SessionState

data class SessionSnapshot(
    val state: SessionState = SessionState.NeedsSetup,
    val armed: Boolean = false,
    val triggerPresent: Boolean = false,
    val setupComplete: Boolean = false,
    val graceUntilEpochMs: Long? = null,
    val tempUnlockUntilEpochMs: Long? = null,
)

sealed interface SessionEvent {
    data class SetupChanged(val complete: Boolean) : SessionEvent
    data class SetArmed(val armed: Boolean) : SessionEvent
    data object TriggerPresent : SessionEvent
    data object TriggerAbsent : SessionEvent
    data object EmergencyStarted : SessionEvent
    data object EmergencyCancelled : SessionEvent
    data class EmergencyConfirmed(val unlockDurationMs: Long) : SessionEvent
    data object Tick : SessionEvent
}

object SessionReducer {
    fun reduce(
        current: SessionSnapshot,
        event: SessionEvent,
        nowEpochMs: Long,
        graceMs: Long,
    ): SessionSnapshot {
        val next = when (event) {
            is SessionEvent.SetupChanged -> applySetup(current, event.complete)
            is SessionEvent.SetArmed -> applyArmed(current, event.armed)
            SessionEvent.TriggerPresent -> applyPresent(current)
            SessionEvent.TriggerAbsent -> applyAbsent(current, nowEpochMs, graceMs)
            SessionEvent.EmergencyStarted ->
                if (current.state == SessionState.Locked) {
                    current.copy(state = SessionState.EmergencyWait)
                } else {
                    current
                }
            SessionEvent.EmergencyCancelled ->
                if (current.state == SessionState.EmergencyWait) {
                    current.copy(state = SessionState.Locked)
                } else {
                    current
                }
            is SessionEvent.EmergencyConfirmed ->
                if (current.state == SessionState.EmergencyWait) {
                    current.copy(
                        state = SessionState.TemporaryUnlock,
                        tempUnlockUntilEpochMs = nowEpochMs + event.unlockDurationMs,
                    )
                } else {
                    current
                }
            SessionEvent.Tick -> applyTick(current, nowEpochMs)
        }
        return coerceSetup(next)
    }

    private fun coerceSetup(snapshot: SessionSnapshot): SessionSnapshot {
        if (snapshot.setupComplete) {
            return if (snapshot.state == SessionState.NeedsSetup) {
                snapshot.copy(
                    state = if (snapshot.armed) {
                        if (snapshot.triggerPresent) SessionState.Locked else SessionState.ArmedIdle
                    } else {
                        SessionState.Disarmed
                    },
                )
            } else {
                snapshot
            }
        }
        return snapshot.copy(
            state = SessionState.NeedsSetup,
            armed = false,
            graceUntilEpochMs = null,
            tempUnlockUntilEpochMs = null,
        )
    }

    private fun applySetup(current: SessionSnapshot, complete: Boolean): SessionSnapshot {
        if (complete == current.setupComplete) return current
        return coerceSetup(current.copy(setupComplete = complete))
    }

    private fun applyArmed(current: SessionSnapshot, armed: Boolean): SessionSnapshot {
        if (!current.setupComplete) return current
        if (armed) {
            if (current.state == SessionState.Locked || current.state == SessionState.EmergencyWait) {
                return current.copy(armed = true)
            }
            val state = if (current.triggerPresent) SessionState.Locked else SessionState.ArmedIdle
            return current.copy(
                armed = true,
                state = state,
                graceUntilEpochMs = null,
            )
        }
        if (current.state == SessionState.Locked || current.state == SessionState.EmergencyWait) {
            return current
        }
        return current.copy(
            armed = false,
            state = SessionState.Disarmed,
            graceUntilEpochMs = null,
            tempUnlockUntilEpochMs = null,
        )
    }

    private fun applyPresent(current: SessionSnapshot): SessionSnapshot {
        val withFlag = current.copy(triggerPresent = true, graceUntilEpochMs = null)
        if (!withFlag.armed || !withFlag.setupComplete) return withFlag
        return when (withFlag.state) {
            SessionState.ArmedIdle, SessionState.UnlockGrace ->
                withFlag.copy(state = SessionState.Locked)
            else -> withFlag
        }
    }

    private fun applyAbsent(
        current: SessionSnapshot,
        nowEpochMs: Long,
        graceMs: Long,
    ): SessionSnapshot {
        val withFlag = current.copy(triggerPresent = false)
        if (!withFlag.armed || !withFlag.setupComplete) return withFlag
        return when (withFlag.state) {
            SessionState.Locked, SessionState.EmergencyWait ->
                withFlag.copy(
                    state = SessionState.UnlockGrace,
                    graceUntilEpochMs = nowEpochMs + graceMs,
                )
            SessionState.TemporaryUnlock -> withFlag
            else -> withFlag
        }
    }

    private fun applyTick(current: SessionSnapshot, nowEpochMs: Long): SessionSnapshot {
        return when (current.state) {
            SessionState.UnlockGrace -> {
                val until = current.graceUntilEpochMs ?: return current.copy(state = SessionState.ArmedIdle)
                if (nowEpochMs >= until) {
                    current.copy(state = SessionState.ArmedIdle, graceUntilEpochMs = null)
                } else {
                    current
                }
            }
            SessionState.TemporaryUnlock -> {
                val until = current.tempUnlockUntilEpochMs ?: return if (current.triggerPresent) {
                    current.copy(state = SessionState.Locked, tempUnlockUntilEpochMs = null)
                } else {
                    current.copy(state = SessionState.ArmedIdle, tempUnlockUntilEpochMs = null)
                }
                if (nowEpochMs >= until) {
                    if (current.triggerPresent) {
                        current.copy(state = SessionState.Locked, tempUnlockUntilEpochMs = null)
                    } else {
                        current.copy(state = SessionState.ArmedIdle, tempUnlockUntilEpochMs = null)
                    }
                } else {
                    current
                }
            }
            else -> current
        }
    }
}

fun SessionSnapshot.isWalkIn(previous: SessionSnapshot): Boolean {
    if (state != SessionState.Locked) return false
    if (previous.state == SessionState.Locked) return false
    if (previous.state == SessionState.UnlockGrace) return false
    if (previous.state == SessionState.EmergencyWait) return false
    if (previous.state == SessionState.TemporaryUnlock) return false
    return true
}
