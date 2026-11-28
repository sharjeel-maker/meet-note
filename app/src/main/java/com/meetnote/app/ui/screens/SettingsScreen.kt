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
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.meetnote.app.data.entity.CustomWordEntity
import com.meetnote.app.ui.components.BentoCard

@Composable
fun SettingsScreen(
    customWords: List<CustomWordEntity>,
    onAddWord: (String) -> Unit,
    onDeleteWord: (CustomWordEntity) -> Unit,
    onOpenExtras: () -> Unit,
    onOpenTestScreen: () -> Unit
) {
    var newWordText by remember { mutableStateOf("") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(20.dp)
    ) {
        Text("Settings", style = MaterialTheme.typography.headlineLarge, color = MaterialTheme.colorScheme.primary)
        Spacer(modifier = Modifier.height(16.dp))

        LazyColumn(modifier = Modifier.weight(1f)) {
            item {
                BentoCard(modifier = Modifier.fillMaxWidth().padding(vertical = 6.dp)) {
                    Text("Custom Vocabulary", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                    Text(
                        "Add unique company names, technical terms, or acronyms to boost Whisper transcription accuracy.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                    )
                    Spacer(modifier = Modifier.height(8.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        OutlinedTextField(
                            value = newWordText,
                            onValueChange = { newWordText = it },
                            placeholder = { Text("e.g. Antigravity, Kubernetes") },
                            modifier = Modifier.weight(1f),
                            singleLine = true
                        )
                        IconButton(
                            onClick = {
                                if (newWordText.isNotBlank()) {
                                    onAddWord(newWordText.trim())
                                    newWordText = ""
                                }
                            }
                        ) {
                            Icon(Icons.Default.Add, contentDescription = "Add Term")
                        }
                    }
                }
            }

            items(customWords) { word ->
                BentoCard(modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = word.word,
                            style = MaterialTheme.typography.bodyLarge,
                            fontWeight = FontWeight.SemiBold,
                            modifier = Modifier.weight(1f)
                        )
                        IconButton(onClick = { onDeleteWord(word) }) {
                            Icon(Icons.Default.Delete, contentDescription = "Delete", tint = MaterialTheme.colorScheme.error)
                        }
                    }
                }
            }

            item {
                Spacer(modifier = Modifier.height(12.dp))
                BentoCard(modifier = Modifier.fillMaxWidth().padding(vertical = 6.dp)) {
                    Text("Optional Extra Packs", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                    Text(
                        "Download optional speaker labels, max accuracy model, or LLM summary models on demand.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Button(onClick = onOpenExtras, modifier = Modifier.fillMaxWidth()) {
                        Text("Manage Extra Packs")
                    }
                }
            }

            item {
                BentoCard(modifier = Modifier.fillMaxWidth().padding(vertical = 6.dp)) {
                    Text("Diagnostics & Test Suite", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                    Text(
                        "Run native JNI audio cleanup test and Whisper model benchmark directly on device.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    OutlinedButton(onClick = onOpenTestScreen, modifier = Modifier.fillMaxWidth()) {
                        Text("Run System Test")
                    }
                }
            }
        }
    }
}
