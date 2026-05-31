package com.example.myfirstapplication.domain.usecase

import com.example.myfirstapplication.domain.repository.SongRepository
import com.example.myfirstapplication.domain.repository.SongSearchResult
import javax.inject.Inject

class SearchSongsUseCase @Inject constructor(
    private val repository: SongRepository
) {

    suspend operator fun invoke(query: String): SongSearchResult {
        return repository.searchSongs(query)
    }
}
