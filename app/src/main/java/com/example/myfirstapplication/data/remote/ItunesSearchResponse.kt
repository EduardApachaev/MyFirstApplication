package com.example.myfirstapplication.data.remote

import com.google.gson.annotations.SerializedName

data class ItunesSearchResponse(
    @SerializedName("resultCount")
    val resultCount: Int = 0,
    @SerializedName("results")
    val results: List<SongDto> = emptyList()
)

data class SongDto(
    @SerializedName("trackId")
    val trackId: Long? = null,
    @SerializedName("trackName")
    val trackName: String? = null,
    @SerializedName("artistName")
    val artistName: String? = null,
    @SerializedName("collectionName")
    val collectionName: String? = null,
    @SerializedName("artworkUrl100")
    val artworkUrl100: String? = null,
    @SerializedName("releaseDate")
    val releaseDate: String? = null,
    @SerializedName("primaryGenreName")
    val primaryGenreName: String? = null,
    @SerializedName("country")
    val country: String? = null,
    @SerializedName("trackTimeMillis")
    val trackTimeMillis: Long? = null,
    @SerializedName("trackPrice")
    val trackPrice: Double? = null,
    @SerializedName("currency")
    val currency: String? = null,
    @SerializedName("previewUrl")
    val previewUrl: String? = null,
    @SerializedName("trackViewUrl")
    val trackViewUrl: String? = null
)
