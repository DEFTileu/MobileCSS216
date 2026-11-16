package com.excuselab.app

import android.app.Application
import com.excuselab.app.di.AppContainer

class ExcuseLabApplication : Application() {
    lateinit var container: AppContainer
        private set

    override fun onCreate() {
        super.onCreate()
        container = AppContainer(this)
    }
}
