package ru.yandex.practicum.playlistmaker.data.dto

open class BaseResponse(val resultCode: Int)

class TracksSearchRequest(val expression: String)

class TracksSearchResponse(val results: List<TrackDto>) : BaseResponse(resultCode = 200)
