package com.example.myfirstapplication.di

import androidx.lifecycle.ViewModel
import com.example.myfirstapplication.presentation.SongSearchViewModel
import dagger.Binds
import dagger.Module
import dagger.multibindings.IntoMap

@Module
interface ViewModelModule {

    @Binds
    @IntoMap
    @ViewModelKey(SongSearchViewModel::class)
    fun bindSongSearchViewModel(viewModel: SongSearchViewModel): ViewModel
}
