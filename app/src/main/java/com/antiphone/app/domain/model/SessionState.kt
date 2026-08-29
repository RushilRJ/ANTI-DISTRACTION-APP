package com.antiphone.app.domain.model

/**
 * Source of truth for whether apps should be blocked.
 * Sensors emit presence; the session engine (later PRs) owns transitions.
 */
enum class SessionState {
    NeedsSetup,
    Disarmed,
    ArmedIdle,
    Locked,
    UnlockGrace,
    EmergencyWait,
    TemporaryUnlock,
    ;

    val isBlockingActive: Boolean
        get() = this == Locked || this == EmergencyWait

    val label: String
        get() = when (this) {
            NeedsSetup -> "Needs setup"
            Disarmed -> "Disarmed"
            ArmedIdle -> "Armed — waiting for device"
            Locked -> "Locked"
            UnlockGrace -> "Device dropped — holding lock"
            EmergencyWait -> "Emergency countdown"
            TemporaryUnlock -> "Temporary unlock"
        }
}
