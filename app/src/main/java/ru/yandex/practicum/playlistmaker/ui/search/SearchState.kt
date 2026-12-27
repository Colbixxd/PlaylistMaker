package ru.yandex.practicum.playlistmaker.ui.search

import ru.yandex.practicum.playlistmaker.domain.model.Track

sealed class SearchState {
    object Initial : SearchState() // пользователь ещё ничего не искал
    object Searching : SearchState() // идёт поиск
    data class Success(val foundList: List<Track>) : SearchState() // поиск завершён
    data class Fail(val error: String) : SearchState() // запрос завершился ошибкой
}
