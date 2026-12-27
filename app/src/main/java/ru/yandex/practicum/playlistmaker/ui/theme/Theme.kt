package ru.yandex.practicum.playlistmaker.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

val YpBlue = Color(0xFF3772E7)
val YpBlack = Color(0xFF1A1B22)
val YpGray = Color(0xFFAEAFB4)
val YpLightGray = Color(0xFFE6E8EB)

// surfaceVariant — фон поля поиска, onSurfaceVariant — второстепенный текст и иконки
private val LightColors = lightColorScheme(
    primary = YpBlue,
    onPrimary = Color.White,
    background = Color.White,
    onBackground = YpBlack,
    surface = Color.White,
    onSurface = YpBlack,
    surfaceVariant = YpLightGray,
    onSurfaceVariant = YpGray
)

private val DarkColors = darkColorScheme(
    primary = YpBlue,
    onPrimary = Color.White,
    background = YpBlack,
    onBackground = Color.White,
    surface = YpBlack,
    onSurface = Color.White,
    surfaceVariant = Color.White,
    onSurfaceVariant = Color.White
)

@Composable
fun PlaylistMakerTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = if (darkTheme) DarkColors else LightColors,
        content = content
    )
}
