package com.meetnote.app.ui.components

import android.media.MediaPlayer
import android.media.PlaybackParams
import android.os.Build
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Slider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import java.io.File
import kotlinx.coroutines.delay

@Composable
fun AudioPlayerView(
    audioPath: String,
    onPositionChanged: (Long) -> Unit = {}
) {
    var isPlaying by remember { mutableStateOf(false) }
    var currentPositionMs by remember { mutableFloatStateOf(0f) }
    var durationMs by remember { mutableFloatStateOf(1f) }
    var speed by remember { mutableFloatStateOf(1.0f) }

    val mediaPlayer = remember { MediaPlayer() }

    DisposableEffect(audioPath) {
        val file = File(audioPath)
        if (file.exists()) {
            try {
                mediaPlayer.setDataSource(audioPath)
                mediaPlayer.prepare()
                durationMs = mediaPlayer.duration.toFloat().coerceAtLeast(1f)
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
        onDispose {
            mediaPlayer.release()
        }
    }

    LaunchedEffect(isPlaying) {
        while (isPlaying) {
            currentPositionMs = mediaPlayer.currentPosition.toFloat()
            onPositionChanged(mediaPlayer.currentPosition.toLong())
            delay(200)
        }
    }

    Column(modifier = Modifier.fillMaxWidth().padding(16.dp)) {
        Slider(
            value = currentPositionMs,
            onValueChange = {
                currentPositionMs = it
                mediaPlayer.seekTo(it.toInt())
            },
            valueRange = 0f..durationMs,
            modifier = Modifier.fillMaxWidth()
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "${(currentPositionMs.toInt() / 1000)}s / ${(durationMs.toInt() / 1000)}s",
                style = MaterialTheme.typography.bodyMedium
            )

            IconButton(
                onClick = {
                    if (isPlaying) {
                        mediaPlayer.pause()
                        isPlaying = false
                    } else {
                        mediaPlayer.start()
                        isPlaying = true
                    }
                }
            ) {
                Icon(
                    imageVector = if (isPlaying) Icons.Default.Pause else Icons.Default.PlayArrow,
                    contentDescription = if (isPlaying) "Pause" else "Play"
                )
            }

            OutlinedButton(
                onClick = {
                    speed = when (speed) {
                        1.0f -> 1.5f
                        1.5f -> 2.0f
                        else -> 1.0f
                    }
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                        try {
                            mediaPlayer.playbackParams = PlaybackParams().setSpeed(speed)
                        } catch (e: Exception) {
                            e.printStackTrace()
                        }
                    }
                }
            ) {
                Text("${speed}x")
            }
        }
    }
}
