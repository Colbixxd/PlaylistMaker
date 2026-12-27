package ru.yandex.practicum.playlistmaker.data

import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import ru.yandex.practicum.playlistmaker.data.dto.BaseResponse
import ru.yandex.practicum.playlistmaker.data.network.RetrofitNetworkClient
import ru.yandex.practicum.playlistmaker.data.network.TracksRepositoryImpl
import ru.yandex.practicum.playlistmaker.data.storage.Storage
import java.io.IOException

class TracksRepositoryImplTest {
    private val repository = TracksRepositoryImpl(RetrofitNetworkClient(Storage()))

    @Test
    fun `поиск не учитывает регистр`() = runTest {
        val expected = repository.searchTracks("Yesterday")
        assertEquals(1, expected.size)
        assertEquals(expected, repository.searchTracks("yESTERDAY"))
        assertEquals(2, repository.searchTracks("кино").size)
    }

    @Test
    fun `длительность в формате минуты и секунды`() = runTest {
        assertEquals("02:05", repository.searchTracks("Yesterday").single().trackTime)
    }

    @Test
    fun `для неизвестного запроса список пуст`() = runTest {
        assertTrue(repository.searchTracks("укыеруцрефрф").isEmpty())
    }

    @Test
    fun `ошибка сервера превращается в IOException`() = runTest {
        val failing = TracksRepositoryImpl(object : NetworkClient {
            override fun doRequest(dto: Any) = BaseResponse(resultCode = 500)
        })
        val error = runCatching { failing.searchTracks("Girl") }.exceptionOrNull()
        assertTrue(error is IOException)
    }
}
