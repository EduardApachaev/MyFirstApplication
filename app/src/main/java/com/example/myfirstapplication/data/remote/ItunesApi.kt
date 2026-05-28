package com.example.myfirstapplication.data.remote

import retrofit2.Response
import retrofit2.http.GET
import retrofit2.http.Query

interface ItunesApi {
    @GET("search")
    suspend fun searchSongs(
        @Query("term") term: String,
        @Query("entity") entity: String = "song",
        @Query("media") media: String = "music",
        @Query("limit") limit: Int = 25
    ): ItunesSearchResponse

    @GET("homework-not-found")
    suspend fun simulateNotFound(): Response<Unit>
}
