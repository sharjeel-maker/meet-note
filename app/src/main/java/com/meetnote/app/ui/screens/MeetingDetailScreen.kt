package com.meetnote.app.ui.screens

import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.meetnote.app.data.entity.MeetingEntity
import com.meetnote.app.data.entity.SegmentEntity
import com.meetnote.app.ui.components.AudioPlayerView
import com.meetnote.app.ui.components.BentoCard
import com.meetnote.app.ui.theme.AlertRed
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun MeetingDetailScreen(
    meeting: MeetingEntity,
    segments: List<SegmentEntity>,
    onBack: () -> Unit,
    onShareText: () -> Unit,
    onSharePdf: () -> Unit,
    onDelete: () -> Unit
) {
    var selectedTab by remember { mutableIntStateOf(0) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        // Header
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onBack) {
                Icon(Icons.Default.ArrowBack, contentDescription = "Back")
            }
            Text(
                text = meeting.title,
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.weight(1f).padding(horizontal = 8.dp)
            )
            IconButton(onClick = onShareText) {
                Icon(Icons.Default.Share, contentDescription = "Share")
            }
            IconButton(onClick = onDelete) {
                Icon(Icons.Default.Delete, contentDescription = "Delete", tint = AlertRed)
            }
        }

        val dateStr = SimpleDateFormat("EEEE, MMM dd, yyyy • HH:mm", Locale.getDefault()).format(Date(meeting.timestampMs))
        Text(
            text = dateStr,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.6f),
            modifier = Modifier.padding(start = 12.dp, bottom = 12.dp)
        )

        // Audio Player View
        if (meeting.audioFilePath.isNotEmpty()) {
            AudioPlayerView(audioFilePath = meeting.audioFilePath)
            Spacer(modifier = Modifier.height(12.dp))
        }

        // Tabs: Summary vs Transcript
        TabRow(selectedTabIndex = selectedTab) {
            Tab(selected = selectedTab == 0, onClick = { selectedTab = 0 }) {
                Text("Summary", modifier = Modifier.padding(12.dp))
            }
            Tab(selected = selectedTab == 1, onClick = { selectedTab = 1 }) {
                Text("Full Transcript (${segments.size})", modifier = Modifier.padding(12.dp))
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        if (selectedTab == 0) {
            // Summary Tab
            LazyColumn(modifier = Modifier.weight(1f)) {
                item {
                    BentoCard(modifier = Modifier.fillMaxWidth().padding(vertical = 6.dp)) {
                        Text("Overview", style = MaterialTheme.typography.titleLarge, color = MaterialTheme.colorScheme.primary)
                        Text(
                            text = meeting.summaryOverview.ifEmpty { "No overview available." },
                            style = MaterialTheme.typography.bodyLarge,
                            modifier = Modifier.padding(top = 4.dp)
                        )
                    }
                }
                item {
                    BentoCard(modifier = Modifier.fillMaxWidth().padding(vertical = 6.dp)) {
                        Text("Key Decisions", style = MaterialTheme.typography.titleLarge, color = MaterialTheme.colorScheme.primary)
                        Text(
                            text = meeting.keyDecisions.ifEmpty { "None detected." },
                            style = MaterialTheme.typography.bodyLarge,
                            modifier = Modifier.padding(top = 4.dp)
                        )
                    }
                }
                item {
                    BentoCard(modifier = Modifier.fillMaxWidth().padding(vertical = 6.dp)) {
                        Text("Action Items", style = MaterialTheme.typography.titleLarge, color = MaterialTheme.colorScheme.primary)
                        Text(
                            text = meeting.actionItems.ifEmpty { "None detected." },
                            style = MaterialTheme.typography.bodyLarge,
                            modifier = Modifier.padding(top = 4.dp)
                        )
                    }
                }
            }
        } else {
            // Transcript Tab
            LazyColumn(modifier = Modifier.weight(1f)) {
                items(segments) { seg ->
                    BentoCard(modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp)) {
                        val secs = seg.startMs / 1000
                        val timeFormatted = "%02d:%02d".format(secs / 60, secs % 60)
                        Text(
                            text = "[$timeFormatted] ${seg.speakerTag.ifEmpty { "Speaker" }}",
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Text(
                            text = seg.text,
                            style = MaterialTheme.typography.bodyLarge,
                            modifier = Modifier.padding(top = 2.dp)
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceEvenly
        ) {
            OutlinedButton(onClick = onShareText, modifier = Modifier.weight(1f).padding(end = 6.dp)) {
                Text("Share Text")
            }
            Button(onClick = onSharePdf, modifier = Modifier.weight(1f).padding(start = 6.dp)) {
                Text("Share PDF")
            }
        }
    }
}
