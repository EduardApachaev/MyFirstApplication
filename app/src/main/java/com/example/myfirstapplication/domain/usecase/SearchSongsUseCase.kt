package com.example.myfirstapplication.domain.usecase

import com.example.myfirstapplication.domain.repository.SongRepository

class SearchSongsUseCase(private val repository: SongRepository) {
    suspend operator fun invoke(query: String) = repository.searchSongs(query)
}
