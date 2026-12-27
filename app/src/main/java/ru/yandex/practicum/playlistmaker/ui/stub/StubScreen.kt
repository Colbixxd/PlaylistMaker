package ru.yandex.practicum.playlistmaker.ui.stub

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import ru.yandex.practicum.playlistmaker.R
import ru.yandex.practicum.playlistmaker.ui.common.ScreenTopBar

/** Временный экран для разделов, которые появятся в следующих спринтах. */
@Composable
fun StubScreen(title: String, navigateBack: () -> Unit) {
    Column(modifier = Modifier.fillMaxSize()) {
        ScreenTopBar(title = title, navigateBack = navigateBack)
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Text(
                text = stringResource(R.string.section_in_progress),
                color = MaterialTheme.colorScheme.onSurface
            )
        }
    }
}
