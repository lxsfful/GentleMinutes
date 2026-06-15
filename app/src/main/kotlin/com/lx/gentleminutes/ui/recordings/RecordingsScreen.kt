package com.lx.gentleminutes.ui.recordings

import androidx.compose.foundation.background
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
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.lx.gentleminutes.domain.model.ProcessingStatus
import com.lx.gentleminutes.domain.model.Recording
import com.lx.gentleminutes.ui.theme.WarmBackground
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun RecordingsScreen(viewModel: RecordingsViewModel, modifier: Modifier = Modifier) {
    val recordings by viewModel.recordings.collectAsStateWithLifecycle()
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val pendingAction = state.pendingAction
    if (pendingAction != null) {
        PrivacyDisclosureDialog(
            action = pendingAction,
            onConfirm = viewModel::confirmPendingAction,
            onCancel = viewModel::cancelPendingAction,
        )
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(WarmBackground)
            .padding(20.dp),
    ) {
        Text("Meetings", style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.SemiBold)
        Text("Your recordings stay on this device until you choose a remote action.")
        Spacer(Modifier.height(16.dp))
        state.message?.let { Text(it, color = MaterialTheme.colorScheme.primary) }
        if (state.isProcessing) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                CircularProgressIndicator()
                Text("Processing securely...")
            }
        }
        LazyColumn(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            if (recordings.isEmpty()) {
                item {
                    Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
                        Text("No recordings yet. Start with one calm tap.", modifier = Modifier.padding(20.dp))
                    }
                }
            }
            items(recordings, key = { it.id }) { recording ->
                RecordingCard(
                    recording = recording,
                    isSelected = state.selectedRecording?.id == recording.id,
                    onSelect = { viewModel.selectRecording(recording) },
                    onTranscribe = { viewModel.requestTranscription(recording) },
                    onGenerateMinutes = { viewModel.requestMinutes(recording) },
                    onDelete = { viewModel.deleteRecording(recording) },
                )
            }
            state.transcript?.let { transcript ->
                item {
                    DetailCard(title = "Transcript", body = transcript.text)
                }
            }
            state.minutes?.let { minutes ->
                item {
                    DetailCard(title = "Meeting minutes", body = minutes.markdown)
                }
            }
        }
    }
}

@Composable
private fun RecordingCard(
    recording: Recording,
    isSelected: Boolean,
    onSelect: () -> Unit,
    onTranscribe: () -> Unit,
    onGenerateMinutes: () -> Unit,
    onDelete: () -> Unit,
) {
    Card(
        onClick = onSelect,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = if (isSelected) 4.dp else 1.dp),
    ) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Text(recording.title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
            Text("${formatDate(recording.createdAtMillis)} · ${formatDuration(recording.durationMillis)}")
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                AssistChip(onClick = {}, label = { Text("Transcript: ${recording.transcriptStatus.label()}") })
                AssistChip(onClick = {}, label = { Text("Minutes: ${recording.minutesStatus.label()}") })
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(onClick = onTranscribe) { Text("Transcribe") }
                OutlinedButton(onClick = onGenerateMinutes) { Text("Minutes") }
                TextButton(onClick = onDelete) { Text("Delete") }
            }
        }
    }
}

@Composable
private fun DetailCard(title: String, body: String) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
    ) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
            Text(body)
        }
    }
}

@Composable
private fun PrivacyDisclosureDialog(action: RemoteAction, onConfirm: () -> Unit, onCancel: () -> Unit) {
    val text = when (action) {
        RemoteAction.Transcribe -> "This will upload the selected audio recording to iFlytek for speech-to-text processing. Continue only if you have consent to process this meeting audio."
        RemoteAction.GenerateMinutes -> "This will send the transcript text to MiniMax to generate written meeting minutes. Audio is not sent to MiniMax."
    }
    AlertDialog(
        onDismissRequest = onCancel,
        title = { Text("Remote processing disclosure") },
        text = { Text(text) },
        confirmButton = { Button(onClick = onConfirm) { Text("Continue") } },
        dismissButton = { TextButton(onClick = onCancel) { Text("Cancel") } },
    )
}

private fun ProcessingStatus.label(): String = when (this) {
    ProcessingStatus.NotStarted -> "not started"
    ProcessingStatus.InProgress -> "in progress"
    ProcessingStatus.Succeeded -> "done"
    ProcessingStatus.Failed -> "failed"
}

private fun formatDate(millis: Long): String = SimpleDateFormat("MM-dd HH:mm", Locale.getDefault()).format(Date(millis))

private fun formatDuration(millis: Long): String {
    val seconds = millis / 1000L
    return "%02d:%02d".format(seconds / 60L, seconds % 60L)
}
