package ru.yandex.practicum.playlistmaker.ui.di

import org.koin.core.module.dsl.viewModel
import org.koin.dsl.module
import ru.yandex.practicum.playlistmaker.ui.search.SearchViewModel

val viewModelModule = module {
    viewModel { SearchViewModel(get()) }
}
