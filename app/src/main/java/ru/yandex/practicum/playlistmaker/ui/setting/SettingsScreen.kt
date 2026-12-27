package ru.yandex.practicum.playlistmaker.ui.setting

import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.selection.toggleable
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.SupportAgent
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import ru.yandex.practicum.playlistmaker.R
import ru.yandex.practicum.playlistmaker.ui.common.ScreenTopBar

@Composable
fun SettingsScreen(
    darkTheme: Boolean,
    onDarkThemeChange: (Boolean) -> Unit,
    navigateBack: () -> Unit
) {
    val context = LocalContext.current
    val shareMessage = stringResource(R.string.share_app_message)
    val email = stringResource(R.string.developer_email)
    val emailSubject = stringResource(R.string.email_subject)
    val emailBody = stringResource(R.string.email_body)
    val agreementUrl = stringResource(R.string.user_agreement_url)
    val noAppMessage = stringResource(R.string.no_suitable_app)

    Column(modifier = Modifier.fillMaxSize()) {
        ScreenTopBar(title = stringResource(R.string.settings), navigateBack = navigateBack)

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(61.dp)
                .toggleable(
                    value = darkTheme,
                    role = Role.Switch,
                    onValueChange = onDarkThemeChange
                )
                .padding(horizontal = 16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            SettingsText(stringResource(R.string.dark_theme), Modifier.weight(1f))
            Switch(checked = darkTheme, onCheckedChange = null)
        }
        SettingsItem(stringResource(R.string.share_app), Icons.Filled.Share) {
            context.openExternal(shareIntent(shareMessage), noAppMessage)
        }
        SettingsItem(stringResource(R.string.write_to_developers), Icons.Filled.SupportAgent) {
            context.openExternal(emailIntent(email, emailSubject, emailBody), noAppMessage)
        }
        SettingsItem(
            stringResource(R.string.user_agreement),
            Icons.AutoMirrored.Filled.KeyboardArrowRight
        ) {
            context.openExternal(Intent(Intent.ACTION_VIEW, Uri.parse(agreementUrl)), noAppMessage)
        }
    }
}

@Composable
private fun SettingsItem(title: String, icon: ImageVector, onClick: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(61.dp)
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        SettingsText(title, Modifier.weight(1f))
        Icon(
            imageVector = icon,
            contentDescription = null,
            modifier = Modifier.size(24.dp),
            tint = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
private fun SettingsText(text: String, modifier: Modifier = Modifier) {
    Text(
        text = text,
        modifier = modifier,
        color = MaterialTheme.colorScheme.onSurface,
        fontSize = 16.sp
    )
}

private fun shareIntent(message: String): Intent {
    val intent = Intent(Intent.ACTION_SEND)
        .setType("text/plain")
        .putExtra(Intent.EXTRA_TEXT, message)
    return Intent.createChooser(intent, null)
}

private fun emailIntent(address: String, subject: String, body: String): Intent =
    Intent(Intent.ACTION_SENDTO, Uri.parse("mailto:"))
        .putExtra(Intent.EXTRA_EMAIL, arrayOf(address))
        .putExtra(Intent.EXTRA_SUBJECT, subject)
        .putExtra(Intent.EXTRA_TEXT, body)

private fun Context.openExternal(intent: Intent, noAppMessage: String) {
    try {
        startActivity(intent)
    } catch (e: ActivityNotFoundException) {
        Toast.makeText(this, noAppMessage, Toast.LENGTH_SHORT).show()
    }
}
