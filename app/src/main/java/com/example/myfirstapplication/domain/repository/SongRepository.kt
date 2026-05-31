package com.example.myfirstapplication.domain.repository

import com.example.myfirstapplication.domain.model.Song

interface SongRepository {
    suspend fun searchSongs(query: String): SongSearchResult
}

data class SongSearchResult(
    val songs: List<Song>,
    val source: ResultSource
)

enum class ResultSource {
    Network,
    Cache
}
