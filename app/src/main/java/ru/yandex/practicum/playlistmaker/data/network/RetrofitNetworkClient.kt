package ru.yandex.practicum.playlistmaker.data.network

import ru.yandex.practicum.playlistmaker.data.NetworkClient
import ru.yandex.practicum.playlistmaker.data.dto.BaseResponse
import ru.yandex.practicum.playlistmaker.data.dto.TracksSearchRequest
import ru.yandex.practicum.playlistmaker.data.dto.TracksSearchResponse
import ru.yandex.practicum.playlistmaker.data.storage.Storage

/** Пока обращается к эмулятору сервера, настоящая сеть появится в следующих спринтах. */
class RetrofitNetworkClient(private val storage: Storage) : NetworkClient {
    override fun doRequest(dto: Any): BaseResponse = when (dto) {
        is TracksSearchRequest -> TracksSearchResponse(storage.search(dto.expression))
        else -> BaseResponse(resultCode = 400)
    }
}
