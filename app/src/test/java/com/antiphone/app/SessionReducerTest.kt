package com.antiphone.app

import com.antiphone.app.domain.model.SessionState
import com.antiphone.app.domain.session.SessionEvent
import com.antiphone.app.domain.session.SessionReducer
import com.antiphone.app.domain.session.SessionSnapshot
import com.antiphone.app.domain.session.isWalkIn
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class SessionReducerTest {
    private val now = 1_000_000L
    private val grace = 25_000L

    private fun reduce(current: SessionSnapshot, event: SessionEvent) =
        SessionReducer.reduce(current, event, now, grace)

    @Test
    fun armingWithDevicePresentLocksImmediately() {
        val ready = SessionSnapshot(setupComplete = true, triggerPresent = true)
        val next = reduce(ready, SessionEvent.SetArmed(true))
        assertEquals(SessionState.Locked, next.state)
        assertTrue(next.armed)
    }

    @Test
    fun walkInFromArmedIdle() {
        val idle = SessionSnapshot(
            state = SessionState.ArmedIdle,
            armed = true,
            setupComplete = true,
        )
        val locked = reduce(idle, SessionEvent.TriggerPresent)
        assertEquals(SessionState.Locked, locked.state)
        assertTrue(locked.isWalkIn(idle))
    }

    @Test
    fun reconnectAfterGraceIsNotWalkIn() {
        val graceState = SessionSnapshot(
            state = SessionState.UnlockGrace,
            armed = true,
            setupComplete = true,
            triggerPresent = false,
            graceUntilEpochMs = now + grace,
        )
        val locked = reduce(graceState, SessionEvent.TriggerPresent)
        assertEquals(SessionState.Locked, locked.state)
        assertFalse(locked.isWalkIn(graceState))
    }

    @Test
    fun cannotDisarmWhileLocked() {
        val locked = SessionSnapshot(
            state = SessionState.Locked,
            armed = true,
            setupComplete = true,
            triggerPresent = true,
        )
        val next = reduce(locked, SessionEvent.SetArmed(false))
        assertEquals(SessionState.Locked, next.state)
        assertTrue(next.armed)
    }

    @Test
    fun absentStartsGraceThenTickUnlocks() {
        val locked = SessionSnapshot(
            state = SessionState.Locked,
            armed = true,
            setupComplete = true,
            triggerPresent = true,
        )
        val holding = reduce(locked, SessionEvent.TriggerAbsent)
        assertEquals(SessionState.UnlockGrace, holding.state)
        val later = SessionReducer.reduce(holding, SessionEvent.Tick, now + grace + 1, grace)
        assertEquals(SessionState.ArmedIdle, later.state)
    }

    @Test
    fun emergencyConfirmGoesToTemporaryUnlock() {
        val locked = SessionSnapshot(
            state = SessionState.Locked,
            armed = true,
            setupComplete = true,
            triggerPresent = true,
        )
        val waiting = reduce(locked, SessionEvent.EmergencyStarted)
        val unlocked = reduce(waiting, SessionEvent.EmergencyConfirmed(15 * 60_000L))
        assertEquals(SessionState.TemporaryUnlock, unlocked.state)
    }

    @Test
    fun incompleteSetupCannotArm() {
        val next = reduce(SessionSnapshot(), SessionEvent.SetArmed(true))
        assertEquals(SessionState.NeedsSetup, next.state)
        assertFalse(next.armed)
    }
}
