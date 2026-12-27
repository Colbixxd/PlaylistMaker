package ru.yandex.practicum.playlistmaker.ui

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.delay
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test
import ru.yandex.practicum.playlistmaker.domain.api.TracksRepository
import ru.yandex.practicum.playlistmaker.domain.model.Track
import ru.yandex.practicum.playlistmaker.ui.search.SearchState
import ru.yandex.practicum.playlistmaker.ui.search.SearchViewModel
import java.io.IOException

@OptIn(ExperimentalCoroutinesApi::class)
class SearchViewModelTest {
    private val dispatcher = StandardTestDispatcher()

    private val repository = object : TracksRepository {
        override suspend fun searchTracks(expression: String): List<Track> {
            delay(if (expression == "slow") 5_000 else 1_000)
            if (expression == "error") throw IOException("нет сети")
            return listOf(trackFor(expression))
        }
    }

    private fun trackFor(name: String) = Track(1, name, "artist", "01:00")

    private fun createViewModel() = SearchViewModel(repository, dispatcher)

    @Before
    fun setUp() = Dispatchers.setMain(dispatcher)

    @After
    fun tearDown() = Dispatchers.resetMain()

    @Test
    fun `успешный поиск проходит все состояния`() = runTest(dispatcher) {
        val viewModel = createViewModel()
        assertEquals(SearchState.Initial, viewModel.searchScreenState.value)
        viewModel.search(" Girl ")
        assertEquals(SearchState.Searching, viewModel.searchScreenState.value)
        advanceUntilIdle()
        assertEquals(SearchState.Success(listOf(trackFor("Girl"))), viewModel.searchScreenState.value)
    }

    @Test
    fun `ошибка сети даёт состояние Fail`() = runTest(dispatcher) {
        val viewModel = createViewModel()
        viewModel.search("error")
        advanceUntilIdle()
        assertEquals(SearchState.Fail("нет сети"), viewModel.searchScreenState.value)
    }

    @Test
    fun `очистка отменяет текущий поиск`() = runTest(dispatcher) {
        val viewModel = createViewModel()
        viewModel.search("Girl")
        viewModel.clearSearch()
        advanceUntilIdle()
        assertEquals(SearchState.Initial, viewModel.searchScreenState.value)
    }

    @Test
    fun `новый поиск вытесняет старый`() = runTest(dispatcher) {
        val viewModel = createViewModel()
        viewModel.search("slow")
        viewModel.search("fast")
        advanceUntilIdle()
        assertEquals(SearchState.Success(listOf(trackFor("fast"))), viewModel.searchScreenState.value)
    }

    @Test
    fun `пустой запрос не запускает поиск`() = runTest(dispatcher) {
        val viewModel = createViewModel()
        viewModel.search("   ")
        assertEquals(SearchState.Initial, viewModel.searchScreenState.value)
    }
}
