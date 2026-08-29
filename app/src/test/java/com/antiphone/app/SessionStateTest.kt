package com.antiphone.app

import com.antiphone.app.domain.model.SessionState
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class SessionStateTest {
    @Test
    fun blockingIsActiveOnlyWhileLockedOrEmergency() {
        assertTrue(SessionState.Locked.isBlockingActive)
        assertTrue(SessionState.EmergencyWait.isBlockingActive)
        assertFalse(SessionState.TemporaryUnlock.isBlockingActive)
        assertFalse(SessionState.ArmedIdle.isBlockingActive)
        assertFalse(SessionState.Disarmed.isBlockingActive)
        assertFalse(SessionState.NeedsSetup.isBlockingActive)
    }
}
