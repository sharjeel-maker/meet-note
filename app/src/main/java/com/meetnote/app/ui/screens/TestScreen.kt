package com.meetnote.app.ui.screens

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.meetnote.app.audio.AudioCleanupPipeline
import com.meetnote.app.ui.components.BentoCard

@Composable
fun TestScreen(
    onBack: () -> Unit
) {
    var logText by remember { mutableStateOf("Tap button below to start JNI Native Pipeline Test.\n") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onBack) {
                Icon(Icons.Default.ArrowBack, contentDescription = "Back")
            }
            Text(
                "System & JNI Diagnostics",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(start = 8.dp)
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        BentoCard(modifier = Modifier.weight(1f).fillMaxWidth()) {
            Text("Diagnostic Log Output", style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.primary)
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = logText,
                style = MaterialTheme.typography.bodySmall,
                fontFamily = FontFamily.Monospace,
                color = MaterialTheme.colorScheme.onSurface
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        Button(
            onClick = {
                logText += "[1/3] Initializing AudioCleanupPipeline...\n"
                try {
                    val pipeline = AudioCleanupPipeline()
                    logText += "SUCCESS: AudioCleanupPipeline created.\n"

                    logText += "[2/3] Generating synthetic 16kHz sine wave audio frame (480 samples)...\n"
                    val pcmSample = ShortArray(480) { i -> (Math.sin(i * 0.1) * 10000).toInt().toShort() }

                    logText += "[3/3] Running RNNoise JNI high-pass + spectral noise gate filter...\n"
                    val cleaned = pipeline.processFrame(pcmSample)
                    logText += "SUCCESS: Processed ${cleaned.size} samples without native crash!\n"
                    logText += "JNI Native C/C++ Integration Verified OK! ✅\n"
                    pipeline.close()
                } catch (e: Exception) {
                    logText += "ERROR: JNI test failed: ${e.message}\n"
                }
            },
            modifier = Modifier.fillMaxWidth().height(50.dp)
        ) {
            Text("Run JNI Native C Pipeline Test")
        }
    }
}
