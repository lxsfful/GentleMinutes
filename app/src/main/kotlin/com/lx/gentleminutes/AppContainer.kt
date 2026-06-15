package com.lx.gentleminutes

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.room.Room
import com.lx.gentleminutes.core.audio.MediaRecorderAudioRecorder
import com.lx.gentleminutes.core.credentials.EncryptedCredentialStore
import com.lx.gentleminutes.data.asr.IflytekAsrClient
import com.lx.gentleminutes.data.db.GentleMinutesDatabase
import com.lx.gentleminutes.data.llm.MiniMaxMinutesClient
import com.lx.gentleminutes.data.recording.RecordingFileStore
import com.lx.gentleminutes.data.recording.RecordingRepositoryImpl
import com.lx.gentleminutes.ui.recorder.RecorderViewModel
import com.lx.gentleminutes.ui.recordings.RecordingsViewModel
import com.lx.gentleminutes.ui.settings.SettingsViewModel
import okhttp3.OkHttpClient
import java.util.concurrent.TimeUnit

class AppContainer(context: Context) {
    private val appContext = context.applicationContext
    private val database = Room.databaseBuilder(appContext, GentleMinutesDatabase::class.java, "gentle_minutes.db").build()
    private val credentialStore = EncryptedCredentialStore(appContext)
    private val httpClient = OkHttpClient.Builder()
        .connectTimeout(20, TimeUnit.SECONDS)
        .readTimeout(90, TimeUnit.SECONDS)
        .writeTimeout(90, TimeUnit.SECONDS)
        .build()
    private val recordingRepository = RecordingRepositoryImpl(
        audioRecorder = MediaRecorderAudioRecorder(appContext),
        fileStore = RecordingFileStore(appContext),
        recordingDao = database.recordingDao(),
        transcriptDao = database.transcriptDao(),
        minutesDao = database.minutesDao(),
    )
    private val asrClient = IflytekAsrClient(credentialStore, httpClient)
    private val minutesClient = MiniMaxMinutesClient(credentialStore, httpClient)

    val recorderViewModelFactory = viewModelFactory { RecorderViewModel(recordingRepository) }
    val recordingsViewModelFactory = viewModelFactory { RecordingsViewModel(recordingRepository, asrClient, minutesClient) }
    val settingsViewModelFactory = viewModelFactory { SettingsViewModel(credentialStore) }

    private fun <T : ViewModel> viewModelFactory(create: () -> T): ViewModelProvider.Factory = object : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <VM : ViewModel> create(modelClass: Class<VM>): VM = create() as VM
    }
}
