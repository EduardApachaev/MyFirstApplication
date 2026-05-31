package com.example.myfirstapplication.domain.usecase

import com.example.myfirstapplication.data.SongSelectionStore
import com.example.myfirstapplication.domain.model.Song
import javax.inject.Inject

class SaveSelectedSongUseCase @Inject constructor(
    private val selectionStore: SongSelectionStore
) {
    operator fun invoke(song: Song) {
        selectionStore.save(song)
    }
}
