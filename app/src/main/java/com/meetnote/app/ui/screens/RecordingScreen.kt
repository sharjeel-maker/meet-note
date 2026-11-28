package com.meetnote.app.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.meetnote.app.ui.components.BentoCard
import com.meetnote.app.ui.components.WaveformView
import com.meetnote.app.ui.theme.AlertRed
import com.meetnote.app.ui.theme.BookmarkGold
import kotlinx.coroutines.delay

@Composable
fun RecordingScreen(
    inputLevel: Float,
    liveSegments: List<String>,
    onPause: () -> Unit,
    onResume: () -> Unit,
    onStop: () -> Unit,
    onBookmark: () -> Unit
) {
    var isPaused by remember { mutableStateOf(false) }
    var secondsElapsed by remember { mutableIntStateOf(0) }

    LaunchedEffect(isPaused) {
        while (!isPaused) {
            delay(1000)
            secondsElapsed++
        }
    }

    val hours = secondsElapsed / 3600
    val minutes = (secondsElapsed % 3600) / 60
    val secs = secondsElapsed % 60
    val timeStr = if (hours > 0) {
        "%02d:%02d:%02d".format(hours, minutes, secs)
    } else {
        "%02d:%02d".format(minutes, secs)
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(20.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = "Recording Session",
            style = MaterialTheme.typography.titleLarge,
            modifier = Modifier.padding(top = 16.dp)
        )

        Text(
            text = timeStr,
            style = MaterialTheme.typography.headlineLarge,
            color = AlertRed,
            modifier = Modifier.padding(vertical = 12.dp)
        )

        // Waveform & Input Warning
        WaveformView(level = inputLevel)

        if (inputLevel > 0.85f) {
            Text(
                text = "⚠️ Room is too loud! Move away from noise sources.",
                style = MaterialTheme.typography.bodyMedium,
                color = AlertRed,
                modifier = Modifier.padding(vertical = 4.dp)
            )
        } else if (inputLevel < 0.05f) {
            Text(
                text = "ℹ️ Low volume. Hold phone closer to speakers.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.6f),
                modifier = Modifier.padding(vertical = 4.dp)
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Bookmark & Live Transcript
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("Live Transcript", style = MaterialTheme.typography.headlineMedium)
            IconButton(onClick = onBookmark) {
                Icon(Icons.Default.Bookmark, contentDescription = "Bookmark", tint = BookmarkGold)
            }
        }

        BentoCard(modifier = Modifier.weight(1f).fillMaxWidth()) {
            if (liveSegments.isEmpty()) {
                Text(
                    text = "Listening... Transcript will appear in short bursts.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f)
                )
            } else {
                LazyColumn {
                    items(liveSegments) { segment ->
                        Text(
                            text = segment,
                            style = MaterialTheme.typography.bodyLarge,
                            modifier = Modifier.padding(vertical = 4.dp)
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Control Buttons
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceEvenly
        ) {
            OutlinedButton(
                onClick = {
                    if (isPaused) {
                        onResume()
                        isPaused = false
                    } else {
                        onPause()
                        isPaused = true
                    }
                },
                modifier = Modifier.height(50.dp)
            ) {
                Icon(
                    imageVector = if (isPaused) Icons.Default.PlayArrow else Icons.Default.Pause,
                    contentDescription = "Pause/Resume"
                )
                Text(if (isPaused) " Resume" else " Pause")
            }

            Button(
                onClick = onStop,
                colors = ButtonDefaults.buttonColors(containerColor = AlertRed),
                modifier = Modifier.height(50.dp)
            ) {
                Icon(Icons.Default.Stop, contentDescription = "Stop")
                Text(" Stop & Save")
            }
        }
    }
}
