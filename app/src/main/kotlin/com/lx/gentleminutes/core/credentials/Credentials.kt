package com.lx.gentleminutes.core.credentials

data class IFlytekCredentials(
    val appId: String,
    val apiKey: String,
    val apiSecret: String,
    val secretKey: String,
) {
    val isComplete: Boolean = appId.isNotBlank() && (secretKey.isNotBlank() || (apiKey.isNotBlank() && apiSecret.isNotBlank()))
}

data class MiniMaxCredentials(
    val apiKey: String,
    val model: String = "MiniMax-M3",
) {
    val isComplete: Boolean = apiKey.isNotBlank()
}
