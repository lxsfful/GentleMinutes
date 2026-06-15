package com.lx.gentleminutes.ui.settings

import androidx.lifecycle.ViewModel
import com.lx.gentleminutes.core.credentials.CredentialStore
import com.lx.gentleminutes.core.credentials.IFlytekCredentials
import com.lx.gentleminutes.core.credentials.MiniMaxCredentials
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

data class SettingsUiState(
    val isIFlytekConfigured: Boolean = false,
    val isMiniMaxConfigured: Boolean = false,
    val message: String? = null,
)

class SettingsViewModel(private val credentialStore: CredentialStore) : ViewModel() {
    private val _uiState = MutableStateFlow(loadState())
    val uiState: StateFlow<SettingsUiState> = _uiState.asStateFlow()

    fun saveIFlytek(appId: String, apiKey: String, apiSecret: String, secretKey: String) {
        credentialStore.saveIFlytekCredentials(IFlytekCredentials(appId.trim(), apiKey.trim(), apiSecret.trim(), secretKey.trim()))
        _uiState.value = loadState("iFlytek credentials saved on this device.")
    }

    fun saveMiniMax(apiKey: String, model: String) {
        credentialStore.saveMiniMaxCredentials(MiniMaxCredentials(apiKey.trim(), model.trim().ifBlank { "MiniMax-M3" }))
        _uiState.value = loadState("MiniMax credentials saved on this device.")
    }

    fun clearIFlytek() {
        credentialStore.clearIFlytekCredentials()
        _uiState.value = loadState("iFlytek credentials cleared.")
    }

    fun clearMiniMax() {
        credentialStore.clearMiniMaxCredentials()
        _uiState.value = loadState("MiniMax credentials cleared.")
    }

    private fun loadState(message: String? = null): SettingsUiState = SettingsUiState(
        isIFlytekConfigured = credentialStore.getIFlytekCredentials() != null,
        isMiniMaxConfigured = credentialStore.getMiniMaxCredentials() != null,
        message = message,
    )
}
