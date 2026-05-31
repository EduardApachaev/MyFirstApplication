package com.example.myfirstapplication.di

import com.example.myfirstapplication.presentation.DaggerViewModelFactory
import dagger.BindsInstance
import dagger.Subcomponent
import javax.inject.Qualifier

@Subcomponent(
    modules = [SongDetailViewModelModule::class]
)
interface SongDetailComponent {
    fun viewModelFactory(): DaggerViewModelFactory

    @Subcomponent.Factory
    interface Factory {
        fun create(
            @BindsInstance @SongId songId: Long
        ): SongDetailComponent
    }
}

@Qualifier
@Retention(AnnotationRetention.BINARY)
annotation class SongId
