package com.momentbox.app

import android.app.Application
import com.momentbox.app.di.ServiceLocator

class MomentBoxApp : Application() {

    lateinit var locator: ServiceLocator
        private set

    override fun onCreate() {
        super.onCreate()
        locator = ServiceLocator(this)
        locator.warmUp()
    }
}
