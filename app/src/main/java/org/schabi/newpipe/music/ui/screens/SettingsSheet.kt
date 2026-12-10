package org.schabi.newpipe.music.ui.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import org.schabi.newpipe.BuildConfig
import org.schabi.newpipe.music.model.MusicBrand
import org.schabi.newpipe.music.ui.components.GlassContainer
import org.schabi.newpipe.music.ui.icons.MusicIcons
import org.schabi.newpipe.music.ui.theme.SurfaceDark
import org.schabi.newpipe.music.ui.theme.TextPrimary
import org.schabi.newpipe.music.ui.theme.TextSecondary

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsSheet(
    onDismiss: () -> Unit,
    onRefreshLibrary: () -> Unit,
    onOpenEqualizer: () -> Unit,
    onClearHistory: () -> Unit
) {
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = SurfaceDark,
        contentColor = TextPrimary
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 22.dp, vertical = 8.dp)
        ) {
            Text(
                text = "Settings",
                style = MaterialTheme.typography.titleLarge,
                color = TextPrimary
            )
            Text(
                text = "${MusicBrand.APP_NAME} v${BuildConfig.VERSION_NAME}",
                style = MaterialTheme.typography.bodySmall,
                color = TextSecondary
            )

            Spacer(modifier = Modifier.height(18.dp))

            SettingsActionRow(
                icon = MusicIcons.Refresh,
                title = "Refresh charts & library",
                subtitle = "Reload trending tracks, playlists, and artists",
                onClick = {
                    onRefreshLibrary()
                    onDismiss()
                }
            )
            Spacer(modifier = Modifier.height(10.dp))

            SettingsActionRow(
                icon = MusicIcons.Equalizer,
                title = "Audio equalizer",
                subtitle = "Adjust presets and frequency bands",
                onClick = {
                    onDismiss()
                    onOpenEqualizer()
                }
            )
            Spacer(modifier = Modifier.height(10.dp))

            SettingsActionRow(
                icon = MusicIcons.Delete,
                title = "Clear listening history",
                subtitle = "Remove all tracks from Listen again",
                onClick = {
                    onClearHistory()
                    onDismiss()
                }
            )

            Spacer(modifier = Modifier.height(28.dp))
        }
    }
}

@Composable
private fun SettingsActionRow(
    icon: ImageVector,
    title: String,
    subtitle: String,
    onClick: () -> Unit
) {
    GlassContainer(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(22.dp)
            )
            Spacer(modifier = Modifier.width(14.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium,
                    color = TextPrimary
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = TextSecondary
                )
            }
        }
    }
}
