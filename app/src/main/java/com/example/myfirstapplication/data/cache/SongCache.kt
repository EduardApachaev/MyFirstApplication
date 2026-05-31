package com.example.myfirstapplication.data.cache

import android.content.Context
import com.example.myfirstapplication.data.remote.SongDto
import com.example.myfirstapplication.di.ApplicationContext
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class SongCache @Inject constructor(
    @ApplicationContext context: Context
) {
    private val preferences = context.getSharedPreferences("song_search_cache", Context.MODE_PRIVATE)
    private val gson = Gson()
    private val songsType = object : TypeToken<List<SongDto>>() {}.type

    fun get(query: String, ttlMillis: Long): List<SongDto>? {
        val key = keyFor(query)
        val timestamp = preferences.getLong("${key}_time", 0L)
        if (timestamp == 0L || System.currentTimeMillis() - timestamp > ttlMillis) return null

        val json = preferences.getString("${key}_songs", null) ?: return null
        return runCatching { gson.fromJson<List<SongDto>>(json, songsType) }.getOrNull()
    }

    fun save(query: String, songs: List<SongDto>) {
        val key = keyFor(query)
        preferences.edit()
            .putLong("${key}_time", System.currentTimeMillis())
            .putString("${key}_songs", gson.toJson(songs, songsType))
            .apply()
    }

    private fun keyFor(query: String): String {
        return query.trim().lowercase().hashCode().toString()
    }
}
