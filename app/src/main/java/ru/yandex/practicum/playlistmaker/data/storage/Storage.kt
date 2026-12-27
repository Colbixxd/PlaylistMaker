package ru.yandex.practicum.playlistmaker.data.storage

import ru.yandex.practicum.playlistmaker.data.dto.TrackDto

/** Эмулятор сервера: хранит треки и ищет среди них. */
class Storage {
    private val tracks = listOf(
        TrackDto(1, "Yesterday (Remastered 2009)", "The Beatles", 125_000),
        TrackDto(2, "Here Comes The Sun (Remastered 2009)", "The Beatles", 185_000),
        TrackDto(3, "No Reply", "The Beatles", 135_000),
        TrackDto(4, "Let It Be", "The Beatles", 243_000),
        TrackDto(5, "Girl", "The Beatles", 151_000),
        TrackDto(6, "Michelle", "The Beatles", 162_000),
        TrackDto(7, "Eleanor Rigby", "The Beatles", 128_000),
        TrackDto(8, "Come Together", "The Beatles", 259_000),
        TrackDto(9, "Владивосток 2000", "Мумий Тролль", 158_000),
        TrackDto(10, "Группа крови", "Кино", 283_000),
        TrackDto(11, "Не смотри назад", "Ария", 312_000),
        TrackDto(12, "Звезда по имени Солнце", "Кино", 225_000),
        TrackDto(13, "Лондон", "Аквариум", 272_000),
        TrackDto(14, "На заре", "Альянс", 230_000)
    )

    fun search(expression: String): List<TrackDto> = tracks.filter { track ->
        track.trackName.contains(expression, ignoreCase = true) ||
            track.artistName.contains(expression, ignoreCase = true)
    }
}
