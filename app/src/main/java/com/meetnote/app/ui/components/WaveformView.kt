package com.meetnote.app.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.meetnote.app.ui.theme.WaveformBar

@Composable
fun WaveformView(
    level: Float,
    modifier: Modifier = Modifier.fillMaxWidth().height(60.dp),
    barColor: Color = WaveformBar
) {
    Canvas(modifier = modifier) {
        val barWidth = 8f
        val gap = 6f
        val count = (size.width / (barWidth + gap)).toInt()
        val centerY = size.height / 2f

        for (i in 0 until count) {
            val factor = ((i * 37 + (level * 100).toInt()) % 100) / 100f
            val barHeight = (size.height * (0.1f + level * factor * 0.8f)).coerceAtLeast(10f)

            drawRect(
                color = barColor,
                topLeft = Offset(i * (barWidth + gap), centerY - barHeight / 2f),
                size = Size(barWidth, barHeight)
            )
        }
    }
}
