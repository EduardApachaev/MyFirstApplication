package com.example.myfirstapplication.presentation

import androidx.annotation.StringRes
import androidx.compose.runtime.Immutable
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.myfirstapplication.R
import com.example.myfirstapplication.data.ServerException
import com.example.myfirstapplication.domain.model.Song
import com.example.myfirstapplication.domain.repository.ResultSource
import com.example.myfirstapplication.domain.usecase.SearchSongsUseCase
import com.example.myfirstapplication.domain.usecase.SaveSelectedSongUseCase
import java.io.IOException
import javax.inject.Inject
import kotlinx.collections.immutable.ImmutableList
import kotlinx.collections.immutable.persistentListOf
import kotlinx.collections.immutable.toImmutableList
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import retrofit2.HttpException

class SongSearchViewModel @Inject constructor(
    private val searchSongsUseCase: SearchSongsUseCase,
    private val saveSelectedSongUseCase: SaveSelectedSongUseCase
) : ViewModel() {
    private val _uiState = MutableStateFlow(SongSearchUiState())
    val uiState: StateFlow<SongSearchUiState> = _uiState.asStateFlow()

    fun onQueryChange(query: String) {
        _uiState.update { it.copy(query = query, errorMessageResId = null, errorCode = null) }
    }

    fun selectSong(song: Song) {
        saveSelectedSongUseCase(song)
    }

    fun search() {
        val query = _uiState.value.query.trim()
        if (query.isBlank()) {
            _uiState.update {
                it.copy(errorMessageResId = R.string.error_empty_query, errorCode = null)
            }
            return
        }

        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessageResId = null, errorCode = null) }
            runCatching { searchSongsUseCase(query) }
                .onSuccess { result ->
                    val snackbarResId = when (result.source) {
                        ResultSource.Network -> R.string.snackbar_loaded_from_server
                        ResultSource.Cache -> R.string.snackbar_loaded_from_cache
                    }
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            songs = result.songs.toImmutableList(),
                            errorMessageResId = if (result.songs.isEmpty()) {
                                R.string.error_nothing_found
                            } else {
                                null
                            },
                            snackbarMessageResId = snackbarResId
                        )
                    }
                }
                .onFailure { throwable ->
                    val serverCode = throwable.serverCodeOrNull()
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            songs = persistentListOf(),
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

}

@Immutable
data class SongSearchUiState(
    val query: String = "",
    val songs: ImmutableList<Song> = persistentListOf(),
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
