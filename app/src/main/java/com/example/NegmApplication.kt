package com.example

import android.app.Application
import com.example.notifications.NotificationHelper

class NegmApplication : Application() {
    override fun onCreate() {
        super.onCreate()
        NotificationHelper.createChannels(this)
    }
}
