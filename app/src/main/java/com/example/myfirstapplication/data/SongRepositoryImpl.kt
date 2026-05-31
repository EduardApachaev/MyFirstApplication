package com.example.myfirstapplication.data

import com.example.myfirstapplication.data.cache.SongCache
import com.example.myfirstapplication.data.remote.ItunesApi
import com.example.myfirstapplication.data.remote.SongDto
import com.example.myfirstapplication.domain.model.Song
import com.example.myfirstapplication.domain.repository.ResultSource
import com.example.myfirstapplication.domain.repository.SongRepository
import com.example.myfirstapplication.domain.repository.SongSearchResult
import java.io.IOException
import java.util.Locale
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class SongRepositoryImpl @Inject constructor(
    private val api: ItunesApi,
    private val cache: SongCache
) : SongRepository {
    private val cacheTtlMillis: Long = 60_000L

    override suspend fun searchSongs(query: String): SongSearchResult {
        val normalizedQuery = query.trim()
        if (normalizedQuery.equals("404", ignoreCase = true) ||
            normalizedQuery.equals("error", ignoreCase = true)
        ) {
            val response = api.simulateNotFound()
            throw ServerException(response.code())
        }

        cache.get(normalizedQuery, cacheTtlMillis)?.let { cachedSongs ->
            return SongSearchResult(cachedSongs.mapNotNull(SongDto::toDomain), ResultSource.Cache)
        }

        val response = api.searchSongs(term = normalizedQuery)
        cache.save(normalizedQuery, response.results)
        return SongSearchResult(response.results.mapNotNull(SongDto::toDomain), ResultSource.Network)
    }
}

class ServerException(val code: Int) : IOException("Server returned HTTP $code")

private fun SongDto.toDomain(): Song? {
    val id = trackId ?: return null
    return Song(
        id = id,
        title = trackName.orUnknown(),
        artist = artistName.orUnknown(),
        album = collectionName.orUnknown(),
        artworkUrl = artworkUrl100?.replace("100x100bb", "600x600bb"),
        releaseYear = releaseDate?.take(4).orUnknown(),
        genre = primaryGenreName.orUnknown(),
        country = country.orUnknown(),
        duration = trackTimeMillis.formatDuration(),
        price = formatPrice(trackPrice, currency),
        previewUrl = previewUrl,
        sourceUrl = trackViewUrl
    )
}

private fun String?.orUnknown(): String = this?.takeIf { it.isNotBlank() } ?: ""

private fun Long?.formatDuration(): String {
    val millis = this ?: return ""
    val totalSeconds = millis / 1000
    val minutes = totalSeconds / 60
    val seconds = totalSeconds % 60
    return "%d:%02d".format(Locale.US, minutes, seconds)
}

private fun formatPrice(price: Double?, currency: String?): String {
    if (price == null || currency.isNullOrBlank() || price <= 0.0) return ""
    return "%.2f %s".format(Locale.US, price, currency)
}
