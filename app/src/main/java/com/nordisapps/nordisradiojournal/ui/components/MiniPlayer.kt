package com.nordisapps.nordisradiojournal.ui.components

import androidx.compose.foundation.basicMarquee
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.Alignment
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.style.TextOverflow
import coil.compose.SubcomposeAsyncImage
import com.nordisapps.nordisradiojournal.data.Station
import com.nordisapps.nordisradiojournal.ui.theme.LocalImageLoader

@Composable
fun MiniPlayer(
    station: Station,
    trackTitle: String?,
    isPlaying: Boolean,
    onPlayPauseClick: () -> Unit,
    onClose: () -> Unit,
    onExpandClick: () -> Unit,
    modifier: Modifier = Modifier,
    isConnecting: Boolean = false
) {
    val imageLoader = LocalImageLoader.current
    val iconUrl = station.icon
    val stationName = station.name ?: ""
    val showTrack = !trackTitle.isNullOrBlank() && trackTitle != station.name

    Surface(
        onClick = onExpandClick,
        modifier = modifier.fillMaxWidth(),
        shape = CircleShape,
        color = MaterialTheme.colorScheme.surfaceContainerHigh,
        tonalElevation = 3.dp,
        shadowElevation = 8.dp
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 8.dp, end = 12.dp, top = 8.dp, bottom = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (iconUrl.isNullOrBlank()) {
                StationLogoPlaceholder(name = station.name, size = 40.dp)
            } else {
                SubcomposeAsyncImage(
                    model = iconUrl,
                    imageLoader = imageLoader,
                    contentDescription = stationName,
                    contentScale = ContentScale.Fit,
                    modifier = Modifier.size(40.dp),
                    loading = { StationLogoPlaceholder(name = stationName, size = 40.dp) },
                    error = { StationLogoPlaceholder(name = stationName, size = 40.dp) }
                )
            }

            Spacer(Modifier.width(12.dp))

            Column(Modifier.weight(1f)) {
                Text(
                    text = stationName.ifBlank { "Unknown" },
                    style = MaterialTheme.typography.bodyLarge,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                if (isConnecting) {
                    Text(
                        text = "Connecting...",
                        maxLines = 1,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                } else if (showTrack) {
                    Text(
                        text = trackTitle,
                        maxLines = 1,
                        softWrap = false,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier
                            .fillMaxWidth()
                            .then(
                                if (isPlaying) Modifier.basicMarquee(
                                    iterations = Int.MAX_VALUE,
                                    initialDelayMillis = 1200,
                                    velocity = 25.dp
                                ) else Modifier
                            )
                    )
                } else if (!station.stationCity.isNullOrBlank()) {
                    Text(
                        text = station.stationCity,
                        maxLines = 1,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            Row(horizontalArrangement = Arrangement.spacedBy(0.dp)) {
                IconButton(
                    onClick = onPlayPauseClick,
                    modifier = Modifier.size(40.dp)
                ) {
                    if (isConnecting) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(20.dp),
                            strokeWidth = 2.dp
                        )
                    } else {
                        Icon(
                            imageVector = if (isPlaying) Icons.Default.Pause else Icons.Default.PlayArrow,
                            contentDescription = null
                        )
                    }
                }
                IconButton(
                    onClick = onClose,
                    modifier = Modifier.size(40.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Close,
                        contentDescription = null
                    )
                }
            }
        }
    }
}