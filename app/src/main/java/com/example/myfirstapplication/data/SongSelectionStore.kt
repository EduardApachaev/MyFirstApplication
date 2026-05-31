package com.example.myfirstapplication.data

import com.example.myfirstapplication.domain.model.Song
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class SongSelectionStore @Inject constructor() {
    private val selectedSongs = mutableMapOf<Long, Song>()

    fun save(song: Song) {
        selectedSongs[song.id] = song
    }

    fun get(songId: Long): Song? = selectedSongs[songId]
}
