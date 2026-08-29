package com.antiphone.app

import android.app.Application
import com.antiphone.app.domain.session.SessionEngine
import com.antiphone.app.platform.ArrivalNotifications
import com.antiphone.app.platform.LockNotifications
import dagger.hilt.android.HiltAndroidApp
import javax.inject.Inject

@HiltAndroidApp
class AntiPhoneApp : Application() {
    @Inject lateinit var sessionEngine: SessionEngine

    override fun onCreate() {
        super.onCreate()
        ArrivalNotifications.ensureChannel(this)
        LockNotifications.ensureChannel(this)
        sessionEngine.start()
    }
}
