package ru.yandex.practicum.playlistmaker.data.network

import kotlinx.coroutines.delay
import ru.yandex.practicum.playlistmaker.data.NetworkClient
import ru.yandex.practicum.playlistmaker.data.dto.TrackDto
import ru.yandex.practicum.playlistmaker.data.dto.TracksSearchRequest
import ru.yandex.practicum.playlistmaker.data.dto.TracksSearchResponse
import ru.yandex.practicum.playlistmaker.domain.api.TracksRepository
import ru.yandex.practicum.playlistmaker.domain.model.Track
import java.io.IOException
import java.util.Locale

class TracksRepositoryImpl(private val networkClient: NetworkClient) : TracksRepository {

    override suspend fun searchTracks(expression: String): List<Track> {
        delay(NETWORK_DELAY_MILLIS) // имитация обращения по сети
        val response = networkClient.doRequest(TracksSearchRequest(expression))
        if (response !is TracksSearchResponse) {
            throw IOException("Код ответа: ${response.resultCode}")
        }
        return response.results.map { it.toTrack() }
    }

    private fun TrackDto.toTrack() = Track(
        id = id,
        trackName = trackName,
        artistName = artistName,
        trackTime = formatTime(trackTimeMillis)
    )

    private fun formatTime(millis: Long): String {
        val totalSeconds = millis / 1000
        return String.format(Locale.ROOT, "%02d:%02d", totalSeconds / 60, totalSeconds % 60)
    }

    private companion object {
        const val NETWORK_DELAY_MILLIS = 1_000L
    }
}
