package com.lx.gentleminutes.ui.settings

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.lx.gentleminutes.ui.theme.WarmBackground

@Composable
fun SettingsScreen(viewModel: SettingsViewModel, modifier: Modifier = Modifier) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    var iflytekAppId by remember { mutableStateOf("") }
    var iflytekApiKey by remember { mutableStateOf("") }
    var iflytekApiSecret by remember { mutableStateOf("") }
    var iflytekSecretKey by remember { mutableStateOf("") }
    var minimaxApiKey by remember { mutableStateOf("") }
    var minimaxModel by remember { mutableStateOf("MiniMax-M3") }

    fun clearIFlytekFields() {
        iflytekAppId = ""
        iflytekApiKey = ""
        iflytekApiSecret = ""
        iflytekSecretKey = ""
    }

    fun clearMiniMaxFields() {
        minimaxApiKey = ""
        minimaxModel = "MiniMax-M3"
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(WarmBackground)
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        Text("Settings", style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.SemiBold)
        Text("Keys are encrypted with Android Keystore and stored only on this device.")
        state.message?.let { Text(it, color = MaterialTheme.colorScheme.primary) }

        Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
            Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text("iFlytek ASR · ${if (state.isIFlytekConfigured) "configured" else "not configured"}", fontWeight = FontWeight.SemiBold)
                OutlinedTextField(iflytekAppId, { iflytekAppId = it }, label = { Text("App ID") }, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(iflytekApiKey, { iflytekApiKey = it }, label = { Text("API Key (speed ASR, optional for standard)") }, modifier = Modifier.fillMaxWidth(), visualTransformation = PasswordVisualTransformation())
                OutlinedTextField(iflytekApiSecret, { iflytekApiSecret = it }, label = { Text("API Secret (speed ASR, optional for standard)") }, modifier = Modifier.fillMaxWidth(), visualTransformation = PasswordVisualTransformation())
                OutlinedTextField(iflytekSecretKey, { iflytekSecretKey = it }, label = { Text("Secret Key (standard recording transcription)") }, modifier = Modifier.fillMaxWidth(), visualTransformation = PasswordVisualTransformation())
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Button(onClick = {
                        viewModel.saveIFlytek(iflytekAppId, iflytekApiKey, iflytekApiSecret, iflytekSecretKey)
                        clearIFlytekFields()
                    }) { Text("Save iFlytek") }
                    OutlinedButton(onClick = {
                        viewModel.clearIFlytek()
                        clearIFlytekFields()
                    }) { Text("Clear") }
                }
            }
        }

        Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
            Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text("MiniMax LLM · ${if (state.isMiniMaxConfigured) "configured" else "not configured"}", fontWeight = FontWeight.SemiBold)
                OutlinedTextField(minimaxApiKey, { minimaxApiKey = it }, label = { Text("API Key") }, modifier = Modifier.fillMaxWidth(), visualTransformation = PasswordVisualTransformation())
                OutlinedTextField(minimaxModel, { minimaxModel = it }, label = { Text("Model") }, modifier = Modifier.fillMaxWidth())
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Button(onClick = {
                        viewModel.saveMiniMax(minimaxApiKey, minimaxModel)
                        clearMiniMaxFields()
                    }) { Text("Save MiniMax") }
                    OutlinedButton(onClick = {
                        viewModel.clearMiniMax()
                        clearMiniMaxFields()
                    }) { Text("Clear") }
                }
            }
        }
        Spacer(Modifier.height(8.dp))
        Text("Privacy note: recordings are local until you explicitly transcribe; transcripts are sent to MiniMax only when you explicitly generate minutes.")
    }
}
