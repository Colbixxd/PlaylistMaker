package ru.yandex.practicum.playlistmaker.ui.navigation

import android.net.Uri
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.lifecycle.compose.dropUnlessResumed
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import com.google.gson.Gson
import org.koin.androidx.compose.koinViewModel
import ru.yandex.practicum.playlistmaker.R
import ru.yandex.practicum.playlistmaker.domain.model.Track
import ru.yandex.practicum.playlistmaker.ui.details.DetailsScreen
import ru.yandex.practicum.playlistmaker.ui.main.MainScreen
import ru.yandex.practicum.playlistmaker.ui.search.SearchScreen
import ru.yandex.practicum.playlistmaker.ui.setting.SettingsScreen
import ru.yandex.practicum.playlistmaker.ui.stub.StubScreen

private const val TRACK_ARG = "trackJson"

@Composable
fun PlaylistHost(
    navController: NavHostController,
    darkTheme: Boolean,
    onDarkThemeChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier
) {
    val gson = remember { Gson() }

    fun navigateTo(screen: Screen) {
        navController.navigate(screen.route) { launchSingleTop = true }
    }

    fun navigateToDetails(track: Track) {
        // Uri.encode нужен, чтобы символы вроде «/» в названии не ломали маршрут
        val trackJson = Uri.encode(gson.toJson(track))
        navController.navigate("${Screen.DETAILS.route}/$trackJson") { launchSingleTop = true }
    }

    // dropUnlessResumed не даёт быстрому двойному нажатию закрыть сразу два экрана
    NavHost(
        navController = navController,
        startDestination = Screen.MAIN.route,
        modifier = modifier
    ) {
        composable(Screen.MAIN.route) {
            MainScreen(
                navigateToSearch = { navigateTo(Screen.SEARCH) },
                navigateToPlaylists = { navigateTo(Screen.PLAYLISTS) },
                navigateToFavorites = { navigateTo(Screen.FAVORITES) },
                navigateToSettings = { navigateTo(Screen.SETTINGS) }
            )
        }
        composable(Screen.SEARCH.route) {
            SearchScreen(
                viewModel = koinViewModel(),
                navigateToDetails = ::navigateToDetails,
                navigateBack = dropUnlessResumed { navController.popBackStack() }
            )
        }
        composable(Screen.PLAYLISTS.route) {
            StubScreen(
                title = stringResource(R.string.playlists),
                navigateBack = dropUnlessResumed { navController.popBackStack() }
            )
        }
        composable(Screen.FAVORITES.route) {
            StubScreen(
                title = stringResource(R.string.favorites),
                navigateBack = dropUnlessResumed { navController.popBackStack() }
            )
        }
        composable(Screen.SETTINGS.route) {
            SettingsScreen(
                darkTheme = darkTheme,
                onDarkThemeChange = onDarkThemeChange,
                navigateBack = dropUnlessResumed { navController.popBackStack() }
            )
        }
        composable("${Screen.DETAILS.route}/{$TRACK_ARG}") { backStackEntry ->
            val trackJson = backStackEntry.arguments?.getString(TRACK_ARG)
            if (trackJson != null) {
                DetailsScreen(
                    track = remember(trackJson) { gson.fromJson(trackJson, Track::class.java) },
                    navigateBack = dropUnlessResumed { navController.popBackStack() }
                )
            }
        }
    }
}
