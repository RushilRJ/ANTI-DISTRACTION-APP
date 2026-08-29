package com.antiphone.app.domain.model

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

    val holdsFocusService: Boolean
        get() = this == ArmedIdle ||
            this == Locked ||
            this == UnlockGrace ||
            this == EmergencyWait ||
            this == TemporaryUnlock

    val label: String
        get() = when (this) {
            NeedsSetup -> "Needs setup"
            Disarmed -> "Off"
            ArmedIdle -> "Watching"
            Locked -> "Locked"
            UnlockGrace -> "Holding lock"
            EmergencyWait -> "Emergency"
            TemporaryUnlock -> "Unlocked"
        }

    val headline: String
        get() = when (this) {
            NeedsSetup -> "Finish setup"
            Disarmed -> "Watcher is off"
            ArmedIdle -> "Waiting for you"
            Locked -> "Focus is on"
            UnlockGrace -> "Device dropped"
            EmergencyWait -> "Stay on this screen"
            TemporaryUnlock -> "Temporary unlock"
        }
}
