package com.example.myfirstapplication.presentation

import android.app.Application
import androidx.annotation.StringRes
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.createSavedStateHandle
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.myfirstapplication.R
import com.example.myfirstapplication.data.ServerException
import com.example.myfirstapplication.data.ServiceLocator
import com.example.myfirstapplication.domain.model.Song
import com.example.myfirstapplication.domain.repository.ResultSource
import com.example.myfirstapplication.domain.usecase.SearchSongsUseCase
import java.io.IOException
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import retrofit2.HttpException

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
        _uiState.update { it.copy(query = query, errorMessageResId = null, errorCode = null) }
    }

    fun search() {
        val query = _uiState.value.query.trim()
        if (query.isBlank()) {
            _uiState.update {
                it.copy(errorMessageResId = R.string.error_empty_query, errorCode = null)
            }
            return
        }

        searchJob?.cancel()
        searchJob = viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessageResId = null, errorCode = null) }
            runCatching { searchSongsUseCase(query) }
                .onSuccess { result ->
                    val snackbar = when (result.source) {
                        ResultSource.Network -> R.string.snackbar_loaded_from_server
                        ResultSource.Cache -> R.string.snackbar_loaded_from_cache
                    }
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            songs = result.songs,
                            errorMessageResId = if (result.songs.isEmpty()) {
                                R.string.error_nothing_found
                            } else {
                                null
                            },
                            snackbarMessageResId = snackbar
                        )
                    }
                }
                .onFailure { throwable ->
                    val serverCode = throwable.serverCodeOrNull()
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            songs = emptyList(),
                            errorMessageResId = throwable.toMessageResId(),
                            errorCode = serverCode
                        )
                    }
                }
        }
    }

    fun clearSnackbar() {
        _uiState.update { it.copy(snackbarMessageResId = null) }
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
    @StringRes val errorMessageResId: Int? = null,
    val errorCode: Int? = null,
    @StringRes val snackbarMessageResId: Int? = null
)

@StringRes
private fun Throwable.toMessageResId(): Int {
    return when (this) {
        is ServerException -> R.string.error_server_code_try_another
        is HttpException -> R.string.error_server_code_try_later
        is IOException -> R.string.error_connection
        else -> R.string.error_unknown
    }
}

private fun Throwable.serverCodeOrNull(): Int? {
    return when (this) {
        is ServerException -> code
        is HttpException -> code()
        else -> null
    }
}
