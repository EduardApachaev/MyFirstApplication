package com.example.myfirstapplication.presentation

import com.example.myfirstapplication.MainDispatcherRule
import com.example.myfirstapplication.R
import com.example.myfirstapplication.domain.model.Song
import com.example.myfirstapplication.domain.repository.ResultSource
import com.example.myfirstapplication.domain.repository.SongSearchResult
import com.example.myfirstapplication.domain.usecase.SaveSelectedSongUseCase
import com.example.myfirstapplication.domain.usecase.SearchSongsUseCase
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Rule
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class SongSearchViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private val searchSongsUseCase: SearchSongsUseCase = mockk()
    private val saveSelectedSongUseCase: SaveSelectedSongUseCase = mockk(relaxed = true)
    private val viewModel = SongSearchViewModel(searchSongsUseCase, saveSelectedSongUseCase)

    @Test
    fun `search puts returned songs into state`() = runTest {
        val song = testSong()
        coEvery { searchSongsUseCase("Daft Punk") } returns SongSearchResult(
            songs = listOf(song),
            source = ResultSource.Network
        )

        viewModel.onQueryChange("  Daft Punk  ")
        viewModel.search()

        val state = viewModel.uiState.value
        assertEquals(listOf(song), state.songs)
        assertFalse(state.isLoading)
        assertNull(state.errorMessageResId)
        assertEquals(R.string.snackbar_loaded_from_server, state.snackbarMessageResId)
        coVerify(exactly = 1) { searchSongsUseCase("Daft Punk") }
    }

    @Test
    fun `search shows nothing found error when use case returns empty list`() = runTest {
        coEvery { searchSongsUseCase("Unknown song") } returns SongSearchResult(
            songs = emptyList(),
            source = ResultSource.Network
        )

        viewModel.onQueryChange("Unknown song")
        viewModel.search()

        val state = viewModel.uiState.value
        assertEquals(emptyList<Song>(), state.songs)
        assertFalse(state.isLoading)
        assertEquals(R.string.error_nothing_found, state.errorMessageResId)
        assertEquals(R.string.snackbar_loaded_from_server, state.snackbarMessageResId)
        coVerify(exactly = 1) { searchSongsUseCase("Unknown song") }
    }

    private fun testSong(): Song {
        return Song(
            id = 42L,
            title = "Digital Love",
            artist = "Daft Punk",
            album = "Discovery",
            artworkUrl = null,
            releaseYear = "2001",
            genre = "Electronic",
            country = "FRA",
            duration = "4:58",
            price = "",
            previewUrl = null,
            sourceUrl = null
        )
    }
}
