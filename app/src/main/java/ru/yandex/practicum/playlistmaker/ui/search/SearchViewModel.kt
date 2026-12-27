package ru.yandex.practicum.playlistmaker.ui.search

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import ru.yandex.practicum.playlistmaker.domain.api.TracksRepository
import java.io.IOException

class SearchViewModel(
    private val tracksRepository: TracksRepository,
    private val ioDispatcher: CoroutineDispatcher = Dispatchers.IO
) : ViewModel() {
    private val _searchScreenState = MutableStateFlow<SearchState>(SearchState.Initial)
    val searchScreenState = _searchScreenState.asStateFlow()

    private var searchJob: Job? = null

    fun search(whatSearch: String) {
        val query = whatSearch.trim()
        if (query.isEmpty()) return

        // Новый запрос отменяет предыдущий, чтобы старый ответ не затёр свежий
        searchJob?.cancel()
        _searchScreenState.value = SearchState.Searching
        searchJob = viewModelScope.launch {
            _searchScreenState.value = try {
                val tracks = withContext(ioDispatcher) { tracksRepository.searchTracks(query) }
                SearchState.Success(tracks)
            } catch (e: IOException) {
                SearchState.Fail(e.message.orEmpty())
            }
        }
    }

    fun clearSearch() {
        searchJob?.cancel()
        _searchScreenState.value = SearchState.Initial
    }
}
