package com.example.myfirstapplication.di

import androidx.lifecycle.ViewModel
import com.example.myfirstapplication.presentation.SongDetailViewModel
import dagger.Binds
import dagger.Module
import dagger.multibindings.IntoMap

@Module
interface SongDetailViewModelModule {

    @Binds
    @IntoMap
    @ViewModelKey(SongDetailViewModel::class)
    fun bindSongDetailViewModel(viewModel: SongDetailViewModel): ViewModel
}
