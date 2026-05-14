package com.sahyadri.forestsentinel

import android.app.Application
import com.sahyadri.forestsentinel.di.AppContainer

class ForestSentinelApp : Application() {
    /** Single global container — access from any Activity via (application as ForestSentinelApp).container */
    lateinit var container: AppContainer

    override fun onCreate() {
        super.onCreate()
        container = AppContainer(this)
    }
}
