package com.example.myfirstapplication.di

import com.example.myfirstapplication.data.SongRepositoryImpl
import com.example.myfirstapplication.domain.repository.SongRepository
import dagger.Binds
import dagger.Module

@Module(
    includes = [ViewModelModule::class],
    subcomponents = [SongDetailComponent::class]
)
interface AppModule {
    @Binds
    fun bindSongRepository(impl: SongRepositoryImpl): SongRepository
}
