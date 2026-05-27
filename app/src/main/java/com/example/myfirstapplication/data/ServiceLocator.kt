package com.example.myfirstapplication.data

import android.content.Context
import com.example.myfirstapplication.data.cache.SongCache
import com.example.myfirstapplication.data.remote.ItunesApi
import com.example.myfirstapplication.domain.repository.SongRepository
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

object ServiceLocator {
    @Volatile
    private var repository: SongRepository? = null

    fun provideSongRepository(context: Context): SongRepository {
        return repository ?: synchronized(this) {
            repository ?: createRepository(context.applicationContext).also { repository = it }
        }
    }

    private fun createRepository(context: Context): SongRepository {
        val loggingInterceptor = HttpLoggingInterceptor().apply {
            level = HttpLoggingInterceptor.Level.BASIC
        }
        val client = OkHttpClient.Builder()
            .addInterceptor(loggingInterceptor)
            .build()
        val api = Retrofit.Builder()
            .baseUrl("https://itunes.apple.com/")
            .client(client)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(ItunesApi::class.java)

        return SongRepositoryImpl(api = api, cache = SongCache(context))
    }
}
