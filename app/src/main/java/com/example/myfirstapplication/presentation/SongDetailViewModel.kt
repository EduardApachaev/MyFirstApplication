package com.example.myfirstapplication.presentation

import androidx.lifecycle.ViewModel
import com.example.myfirstapplication.data.SongSelectionStore
import com.example.myfirstapplication.di.SongId
import com.example.myfirstapplication.domain.model.Song
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

class SongDetailViewModel @Inject constructor(
    @SongId songId: Long,
    selectionStore: SongSelectionStore
) : ViewModel() {
    private val _uiState = MutableStateFlow(
        SongDetailUiState(
            songId = songId,
            song = selectionStore.get(songId)
        )
    )
    val uiState: StateFlow<SongDetailUiState> = _uiState.asStateFlow()
}

data class SongDetailUiState(
    val songId: Long,
    val song: Song?
)
