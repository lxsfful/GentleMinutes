package com.lx.gentleminutes.core.result

sealed class AppError(open val message: String) {
    data class MissingCredential(val provider: String) : AppError("Add $provider credentials in Settings before continuing.")
    data object RecordingPermissionDenied : AppError("Microphone permission is required to record audio.")
    data object AudioFileMissing : AppError("The recording file is missing.")
    data object NetworkUnavailable : AppError("Network request failed. Check your connection and try again.")
    data class Unauthorized(val provider: String) : AppError("$provider rejected the credentials.")
    data class ProviderRejected(val provider: String, override val message: String) : AppError(message)
    data class MalformedProviderResponse(val provider: String) : AppError("$provider returned an unreadable response.")
    data class Unexpected(override val message: String) : AppError(message)
}
