package com.example.myfirstapplication.di

import android.content.Context
import com.example.myfirstapplication.MusicFinderApplication
import com.example.myfirstapplication.analytics.AppEventLogger
import com.example.myfirstapplication.data.AppPreferences
import com.example.myfirstapplication.messaging.MusicMessagingService
import com.example.myfirstapplication.presentation.DaggerViewModelFactory
import dagger.BindsInstance
import dagger.Component
import javax.inject.Singleton

@Singleton
@Component(
    modules = [
        AppModule::class,
        NetworkModule::class
    ]
)
interface AppComponent {
    fun inject(application: MusicFinderApplication)
    fun inject(service: MusicMessagingService)

    fun appPreferences(): AppPreferences
    fun eventLogger(): AppEventLogger
    fun viewModelFactory(): DaggerViewModelFactory
    fun songDetailComponentFactory(): SongDetailComponent.Factory

    @Component.Builder
    interface Builder {
        @BindsInstance
        fun addContext(@ApplicationContext context: Context): Builder

        fun build(): AppComponent
    }
}
