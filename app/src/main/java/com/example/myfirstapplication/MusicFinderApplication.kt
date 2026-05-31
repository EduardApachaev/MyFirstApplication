package com.example.myfirstapplication

import android.app.Application
import android.content.Context
import com.example.myfirstapplication.analytics.AppEventLogger
import com.example.myfirstapplication.di.AppComponent
import com.example.myfirstapplication.di.DaggerAppComponent
import javax.inject.Inject

class MusicFinderApplication : Application() {
    lateinit var appComponent: AppComponent
        private set

    @Inject
    lateinit var eventLogger: AppEventLogger

    override fun onCreate() {
        super.onCreate()
        appComponent = DaggerAppComponent.builder()
            .addContext(applicationContext)
            .build()
        appComponent.inject(this)
        eventLogger.initialize()
    }
}

fun Context.appComponent(): AppComponent {
    return when (this) {
        is MusicFinderApplication -> appComponent
        else -> applicationContext.appComponent()
    }
}
