package com.meetnote.app.ui.screens

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.meetnote.app.packmanager.ExtraPackInfo
import com.meetnote.app.ui.components.BentoCard

@Composable
fun ExtrasScreen(
    packs: List<ExtraPackInfo>,
    downloadProgress: Map<String, Float>,
    onBack: () -> Unit,
    onDownloadPack: (ExtraPackInfo) -> Unit,
    onDeletePack: (ExtraPackInfo) -> Unit
) {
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
                "Optional Extra Packs",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(start = 8.dp)
            )
        }

        Spacer(modifier = Modifier.height(12.dp))

        LazyColumn {
            items(packs) { pack ->
                BentoCard(modifier = Modifier.fillMaxWidth().padding(vertical = 6.dp)) {
                    Text(pack.name, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                    Text(
                        "${pack.sizeMb} MB • ${pack.description}",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                    )

                    val progress = downloadProgress[pack.id]
                    if (progress != null && progress in 0f..1f) {
                        Spacer(modifier = Modifier.height(8.dp))
                        LinearProgressIndicator(
                            progress = { progress },
                            modifier = Modifier.fillMaxWidth()
                        )
                        Text(
                            "Downloading... ${(progress * 100).toInt()}%",
                            style = MaterialTheme.typography.bodyMedium,
                            modifier = Modifier.padding(top = 4.dp)
                        )
                    } else {
                        Spacer(modifier = Modifier.height(12.dp))
                        if (pack.isInstalled) {
                            OutlinedButton(
                                onClick = { onDeletePack(pack) },
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text("Installed • Tap to Remove")
                            }
                        } else {
                            Button(
                                onClick = { onDownloadPack(pack) },
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text("Download Pack (${pack.sizeMb} MB)")
                            }
                        }
                    }
                }
            }
        }
    }
}
