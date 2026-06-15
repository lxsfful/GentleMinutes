package com.lx.gentleminutes

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.List
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import com.lx.gentleminutes.ui.recorder.RecorderScreen
import com.lx.gentleminutes.ui.recorder.RecorderViewModel
import com.lx.gentleminutes.ui.recordings.RecordingsScreen
import com.lx.gentleminutes.ui.recordings.RecordingsViewModel
import com.lx.gentleminutes.ui.settings.SettingsScreen
import com.lx.gentleminutes.ui.settings.SettingsViewModel
import com.lx.gentleminutes.ui.theme.GentleMinutesTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val container = (application as GentleMinutesApplication).appContainer
        setContent {
            GentleMinutesTheme {
                val recorderViewModel: RecorderViewModel = viewModel(factory = container.recorderViewModelFactory)
                val recordingsViewModel: RecordingsViewModel = viewModel(factory = container.recordingsViewModelFactory)
                val settingsViewModel: SettingsViewModel = viewModel(factory = container.settingsViewModelFactory)
                GentleMinutesApp(recorderViewModel, recordingsViewModel, settingsViewModel)
            }
        }
    }
}

private enum class AppTab { Recorder, Recordings, Settings }

@Composable
private fun GentleMinutesApp(
    recorderViewModel: RecorderViewModel,
    recordingsViewModel: RecordingsViewModel,
    settingsViewModel: SettingsViewModel,
) {
    var selectedTab by remember { mutableStateOf(AppTab.Recorder) }
    Scaffold(
        bottomBar = {
            NavigationBar {
                NavigationBarItem(
                    selected = selectedTab == AppTab.Recorder,
                    onClick = { selectedTab = AppTab.Recorder },
                    icon = { Icon(Icons.Default.Mic, contentDescription = null) },
                    label = { Text("Record") },
                )
                NavigationBarItem(
                    selected = selectedTab == AppTab.Recordings,
                    onClick = { selectedTab = AppTab.Recordings },
                    icon = { Icon(Icons.Default.List, contentDescription = null) },
                    label = { Text("Meetings") },
                )
                NavigationBarItem(
                    selected = selectedTab == AppTab.Settings,
                    onClick = { selectedTab = AppTab.Settings },
                    icon = { Icon(Icons.Default.Settings, contentDescription = null) },
                    label = { Text("Settings") },
                )
            }
        },
    ) { padding ->
        when (selectedTab) {
            AppTab.Recorder -> RecorderScreen(recorderViewModel, Modifier.padding(padding))
            AppTab.Recordings -> RecordingsScreen(recordingsViewModel, Modifier.padding(padding))
            AppTab.Settings -> SettingsScreen(settingsViewModel, Modifier.padding(padding))
        }
    }
}
