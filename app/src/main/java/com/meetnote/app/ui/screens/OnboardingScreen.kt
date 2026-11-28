package com.meetnote.app.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.Checkbox
import androidx.compose.material3.MaterialTheme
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
import com.meetnote.app.ui.components.BentoCard

@Composable
fun OnboardingScreen(
    onComplete: () -> Unit
) {
    var consentAgreed by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        verticalArrangement = Arrangement.SpaceBetween,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Column {
            Text(
                text = "Welcome to MeetNote",
                style = MaterialTheme.typography.headlineLarge,
                color = MaterialTheme.colorScheme.primary,
                modifier = Modifier.padding(top = 32.dp)
            )
            Text(
                text = "Offline Meeting Recording & AI Transcription",
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.7f),
                modifier = Modifier.padding(bottom = 24.dp)
            )

            // Card 1: What it does
            BentoCard(modifier = Modifier.fillMaxWidth().padding(vertical = 6.dp)) {
                Text("🔒 100% Offline & Private", fontWeight = FontWeight.Bold)
                Text(
                    "All recordings, transcripts, and summaries stay strictly on your phone. No accounts or cloud needed.",
                    style = MaterialTheme.typography.bodyMedium,
                    modifier = Modifier.padding(top = 4.dp)
                )
            }

            // Card 2: Tip
            BentoCard(
                modifier = Modifier.fillMaxWidth().padding(vertical = 6.dp),
                containerColor = MaterialTheme.colorScheme.tertiaryContainer
            ) {
                Text("💡 Tip for High Accuracy", fontWeight = FontWeight.Bold)
                Text(
                    "Keep your phone close to speakers and away from loud fans or background music.",
                    style = MaterialTheme.typography.bodyMedium,
                    modifier = Modifier.padding(top = 4.dp)
                )
            }

            // Card 3: Consent Reminder
            BentoCard(
                modifier = Modifier.fillMaxWidth().padding(vertical = 6.dp),
                containerColor = MaterialTheme.colorScheme.surfaceVariant
            ) {
                Text("⚖️ Recording Legal Consent", fontWeight = FontWeight.Bold)
                Text(
                    "Only record people who know and agree. Recording laws vary by region.",
                    style = MaterialTheme.typography.bodyMedium,
                    modifier = Modifier.padding(top = 4.dp)
                )
            }
        }

        Column(modifier = Modifier.fillMaxWidth()) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.padding(bottom = 16.dp)
            ) {
                Checkbox(
                    checked = consentAgreed,
                    onCheckedChange = { consentAgreed = it }
                )
                Text(
                    text = "I agree to comply with local recording laws.",
                    style = MaterialTheme.typography.bodyMedium
                )
            }

            Button(
                onClick = onComplete,
                enabled = consentAgreed,
                modifier = Modifier.fillMaxWidth().height(52.dp),
                shape = MaterialTheme.shapes.large
            ) {
                Text("Get Started")
            }
            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}
