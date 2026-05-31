package com.example.myfirstapplication.domain.usecase

import com.example.myfirstapplication.data.SongSelectionStore
import com.example.myfirstapplication.domain.model.Song
import io.mockk.Runs
import io.mockk.every
import io.mockk.just
import io.mockk.mockk
import io.mockk.verify
import org.junit.Test

class SaveSelectedSongUseCaseTest {

    private val selectionStore: SongSelectionStore = mockk()
    private val useCase = SaveSelectedSongUseCase(selectionStore)

    @Test
    fun `invoke saves song in selection store once`() {
        val song = testSong()
        every { selectionStore.save(song) } just Runs

        useCase(song)

        verify(exactly = 1) { selectionStore.save(song) }
    }

    private fun testSong(): Song {
        return Song(
            id = 7L,
            title = "Harder Better Faster Stronger",
            artist = "Daft Punk",
            album = "Discovery",
            artworkUrl = null,
            releaseYear = "2001",
            genre = "Electronic",
            country = "FRA",
            duration = "3:45",
            price = "",
            previewUrl = null,
            sourceUrl = null
        )
    }
}
