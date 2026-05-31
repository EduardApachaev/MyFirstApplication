package com.example.myfirstapplication.domain.model

import androidx.compose.runtime.Immutable

@Immutable
data class Song(
    val id: Long,
    val title: String,
    val artist: String,
    val album: String,
    val artworkUrl: String?,
    val releaseYear: String,
    val genre: String,
    val country: String,
    val duration: String,
    val price: String,
    val previewUrl: String?,
    val sourceUrl: String?
)
