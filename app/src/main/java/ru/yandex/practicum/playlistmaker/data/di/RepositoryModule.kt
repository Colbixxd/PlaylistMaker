package ru.yandex.practicum.playlistmaker.data.di

import org.koin.dsl.module
import ru.yandex.practicum.playlistmaker.data.NetworkClient
import ru.yandex.practicum.playlistmaker.data.network.RetrofitNetworkClient
import ru.yandex.practicum.playlistmaker.data.network.TracksRepositoryImpl
import ru.yandex.practicum.playlistmaker.data.storage.Storage
import ru.yandex.practicum.playlistmaker.domain.api.TracksRepository

val repositoryModule = module {
    single { Storage() }
    factory<NetworkClient> { RetrofitNetworkClient(get()) }
    factory<TracksRepository> { TracksRepositoryImpl(get()) }
}
