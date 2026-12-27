package ru.yandex.practicum.playlistmaker.domain.api

import ru.yandex.practicum.playlistmaker.domain.model.Track
import java.io.IOException

interface TracksRepository {
    /** Ищет треки по названию и исполнителю без учёта регистра. */
    @Throws(IOException::class)
    suspend fun searchTracks(expression: String): List<Track>
}
