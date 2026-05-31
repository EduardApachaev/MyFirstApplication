package com.example.myfirstapplication.domain.usecase

import com.example.myfirstapplication.domain.model.Song
import com.example.myfirstapplication.domain.repository.ResultSource
import com.example.myfirstapplication.domain.repository.SongRepository
import com.example.myfirstapplication.domain.repository.SongSearchResult
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Test

class SearchSongsUseCaseTest {

    private val repository: SongRepository = mockk()
    private val useCase = SearchSongsUseCase(repository)

    @Test
    fun `invoke calls repository once and returns songs for query`() = runTest {
        val query = "Daft Punk"
        val expected = SongSearchResult(
            songs = listOf(testSong()),
            source = ResultSource.Network
        )
        coEvery { repository.searchSongs(query) } returns expected

        val actual = useCase(query)

        assertEquals(expected, actual)
        coVerify(exactly = 1) { repository.searchSongs(query) }
    }

    private fun testSong(): Song {
        return Song(
            id = 1L,
            title = "One More Time",
            artist = "Daft Punk",
            album = "Discovery",
            artworkUrl = null,
            releaseYear = "2000",
            genre = "Electronic",
            country = "FRA",
            duration = "5:20",
            price = "",
            previewUrl = null,
            sourceUrl = null
        )
    }
}
