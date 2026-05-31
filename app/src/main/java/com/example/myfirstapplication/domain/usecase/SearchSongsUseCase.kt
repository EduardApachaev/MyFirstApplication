package com.example.myfirstapplication.domain.usecase

import com.example.myfirstapplication.domain.repository.SongRepository
import com.example.myfirstapplication.domain.repository.SongSearchResult
import com.example.myfirstapplication.domain.repository.ResultSource
import javax.inject.Inject

class SearchSongsUseCase @Inject constructor(
    private val repository: SongRepository
) {

    suspend operator fun invoke(query: String): SongSearchResult {
        val normalizedQuery = query.trim()
        if (normalizedQuery.isBlank()) {
            return SongSearchResult(emptyList(), ResultSource.Cache)
        }
        return repository.searchSongs(normalizedQuery)
    }
}
