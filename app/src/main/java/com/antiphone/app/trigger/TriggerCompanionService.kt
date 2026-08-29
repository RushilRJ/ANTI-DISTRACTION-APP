package com.antiphone.app.trigger

import android.companion.CompanionDeviceService
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject

@AndroidEntryPoint
class TriggerCompanionService : CompanionDeviceService() {
    @Inject lateinit var hub: TriggerPresenceHub

    @Deprecated("Deprecated in Java")
    override fun onDeviceAppeared(address: String) {
        hub.appeared(address)
    }

    @Deprecated("Deprecated in Java")
    override fun onDeviceDisappeared(address: String) {
        hub.disappeared(address)
    }
}
