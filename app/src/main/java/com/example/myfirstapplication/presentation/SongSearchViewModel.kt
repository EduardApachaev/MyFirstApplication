package com.example.myfirstapplication.presentation

import android.app.Application
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.createSavedStateHandle
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.myfirstapplication.data.ServiceLocator
import com.example.myfirstapplication.data.toFriendlyMessage
import com.example.myfirstapplication.domain.model.Song
import com.example.myfirstapplication.domain.repository.ResultSource
import com.example.myfirstapplication.domain.usecase.SearchSongsUseCase
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class SongSearchViewModel(
    private val savedStateHandle: SavedStateHandle,
    private val searchSongsUseCase: SearchSongsUseCase
) : ViewModel() {
    private var searchJob: Job? = null
    private val _uiState = MutableStateFlow(
        SongSearchUiState(query = savedStateHandle[QUERY_KEY] ?: "")
    )
    val uiState: StateFlow<SongSearchUiState> = _uiState.asStateFlow()

    init {
        if (_uiState.value.query.isNotBlank()) {
            search()
        }
    }

    fun onQueryChange(query: String) {
        savedStateHandle[QUERY_KEY] = query
        _uiState.update { it.copy(query = query, errorMessage = null) }
    }

    fun search() {
        val query = _uiState.value.query.trim()
        if (query.isBlank()) {
            _uiState.update { it.copy(errorMessage = "Введите название песни или артиста") }
            return
        }

        searchJob?.cancel()
        searchJob = viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            runCatching { searchSongsUseCase(query) }
                .onSuccess { result ->
                    val snackbar = when (result.source) {
                        ResultSource.Network -> "Данные загружены с сервера"
                        ResultSource.Cache -> "Данные взяты из локального кэша"
                    }
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            songs = result.songs,
                            errorMessage = if (result.songs.isEmpty()) "Ничего не найдено" else null,
                            snackbarMessage = snackbar
                        )
                    }
                }
                .onFailure { throwable ->
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            songs = emptyList(),
                            errorMessage = throwable.toFriendlyMessage()
                        )
                    }
                }
        }
    }

    fun clearSnackbar() {
        _uiState.update { it.copy(snackbarMessage = null) }
    }

    companion object {
        private const val QUERY_KEY = "query"

        val Factory: ViewModelProvider.Factory = viewModelFactory {
            initializer {
                val application = this[APPLICATION_KEY] as Application
                val repository = ServiceLocator.provideSongRepository(application)
                SongSearchViewModel(
                    savedStateHandle = createSavedStateHandle(),
                    searchSongsUseCase = SearchSongsUseCase(repository)
                )
            }
        }
    }
}

data class SongSearchUiState(
    val query: String = "",
    val songs: List<Song> = emptyList(),
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
    val snackbarMessage: String? = null
)
