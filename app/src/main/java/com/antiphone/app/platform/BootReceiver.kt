package com.antiphone.app.platform

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.antiphone.app.domain.session.SessionEngine
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject

@AndroidEntryPoint
class BootReceiver : BroadcastReceiver() {
    @Inject lateinit var engine: SessionEngine

    override fun onReceive(context: Context, intent: Intent?) {
        engine.start()
        engine.refreshSetup()
    }
}
