package ru.yandex.practicum.playlistmaker.ui.search

import androidx.annotation.DrawableRes
import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import ru.yandex.practicum.playlistmaker.R
import ru.yandex.practicum.playlistmaker.domain.model.Track
import ru.yandex.practicum.playlistmaker.ui.common.ScreenTopBar
import ru.yandex.practicum.playlistmaker.ui.theme.YpBlack
import ru.yandex.practicum.playlistmaker.ui.theme.YpBlue
import ru.yandex.practicum.playlistmaker.ui.theme.YpGray

@Composable
fun SearchScreen(
    viewModel: SearchViewModel,
    navigateToDetails: (Track) -> Unit,
    navigateBack: () -> Unit
) {
    val screenState by viewModel.searchScreenState.collectAsStateWithLifecycle()
    var text by rememberSaveable { mutableStateOf("") }
    val focusManager = LocalFocusManager.current

    Column(modifier = Modifier.fillMaxSize()) {
        ScreenTopBar(title = stringResource(R.string.search), navigateBack = navigateBack)
        SearchField(
            text = text,
            onTextChange = { text = it },
            onSearch = {
                if (text.isNotBlank()) {
                    viewModel.search(text)
                    focusManager.clearFocus()
                }
            },
            onClear = {
                text = ""
                viewModel.clearSearch()
            }
        )
        SearchResults(screenState = screenState, onTrackClick = navigateToDetails)
    }
}

@Composable
private fun SearchField(
    text: String,
    onTextChange: (String) -> Unit,
    onSearch: () -> Unit,
    onClear: () -> Unit
) {
    // Фон поля светлый в обеих темах, поэтому текст и иконки всегда тёмные
    val containerColor = MaterialTheme.colorScheme.surfaceVariant
    OutlinedTextField(
        value = text,
        onValueChange = onTextChange,
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp),
        placeholder = { Text(stringResource(R.string.search_tracks_placeholder)) },
        leadingIcon = {
            IconButton(onClick = onSearch) {
                Icon(
                    imageVector = Icons.Filled.Search,
                    contentDescription = stringResource(R.string.search_icon)
                )
            }
        },
        trailingIcon = {
            if (text.isNotEmpty()) {
                IconButton(onClick = onClear) {
                    Icon(
                        imageVector = Icons.Filled.Clear,
                        contentDescription = stringResource(R.string.clear_search)
                    )
                }
            }
        },
        singleLine = true,
        shape = RoundedCornerShape(8.dp),
        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
        keyboardActions = KeyboardActions(onSearch = { onSearch() }),
        colors = OutlinedTextFieldDefaults.colors(
            focusedContainerColor = containerColor,
            unfocusedContainerColor = containerColor,
            focusedBorderColor = Color.Transparent,
            unfocusedBorderColor = Color.Transparent,
            focusedTextColor = YpBlack,
            unfocusedTextColor = YpBlack,
            cursorColor = YpBlue,
            focusedPlaceholderColor = YpGray,
            unfocusedPlaceholderColor = YpGray,
            focusedLeadingIconColor = YpGray,
            unfocusedLeadingIconColor = YpGray,
            focusedTrailingIconColor = YpGray,
            unfocusedTrailingIconColor = YpGray
        )
    )
}

@Composable
private fun SearchResults(screenState: SearchState, onTrackClick: (Track) -> Unit) {
    when (screenState) {
        is SearchState.Initial -> Unit

        is SearchState.Searching -> {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator()
            }
        }

        is SearchState.Success -> {
            if (screenState.foundList.isEmpty()) {
                InformerState(
                    image = R.drawable.ic_nothing_found,
                    title = stringResource(R.string.nothing_found)
                )
            } else {
                LazyColumn(modifier = Modifier.fillMaxSize()) {
                    items(items = screenState.foundList, key = { it.id }) { track ->
                        TrackListItem(track = track, onClick = { onTrackClick(track) })
                    }
                }
            }
        }

        is SearchState.Fail -> {
            InformerState(
                image = R.drawable.ic_no_connection,
                title = stringResource(R.string.connection_problem),
                subtitle = stringResource(R.string.check_connection),
                details = screenState.error
            )
        }
    }
}

@Composable
private fun InformerState(
    @DrawableRes image: Int,
    title: String,
    subtitle: String? = null,
    details: String? = null
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 24.dp, vertical = 100.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Image(
            painter = painterResource(image),
            contentDescription = null,
            modifier = Modifier.size(120.dp)
        )
        InformerText(title)
        if (!subtitle.isNullOrBlank()) InformerText(subtitle)
        if (!details.isNullOrBlank()) {
            Text(
                text = details,
                modifier = Modifier.padding(top = 16.dp),
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                fontSize = 14.sp,
                textAlign = TextAlign.Center
            )
        }
    }
}

@Composable
private fun InformerText(text: String) {
    Text(
        text = text,
        modifier = Modifier.padding(top = 16.dp),
        color = MaterialTheme.colorScheme.onSurface,
        fontSize = 19.sp,
        fontWeight = FontWeight.Medium,
        textAlign = TextAlign.Center
    )
}

@Composable
private fun TrackListItem(track: Track, onClick: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Image(
            painter = painterResource(R.drawable.ic_music),
            contentDescription = null,
            modifier = Modifier.size(45.dp)
        )
        Column(
            modifier = Modifier
                .weight(1f)
                .padding(horizontal = 8.dp)
        ) {
            Text(
                text = track.trackName,
                color = MaterialTheme.colorScheme.onSurface,
                fontSize = 16.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = stringResource(
                    R.string.track_artist_and_time,
                    track.artistName,
                    track.trackTime
                ),
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                fontSize = 11.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
        Icon(
            imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
            contentDescription = null,
            modifier = Modifier.size(24.dp),
            tint = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}
