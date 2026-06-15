package com.lx.gentleminutes.data.llm

import com.lx.gentleminutes.core.credentials.CredentialStore
import com.lx.gentleminutes.core.result.AppError
import com.lx.gentleminutes.core.result.AppResult
import com.lx.gentleminutes.domain.model.MeetingMinutes
import com.lx.gentleminutes.domain.model.Transcript
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONArray
import org.json.JSONObject
import java.io.IOException

class MiniMaxMinutesClient(
    private val credentialStore: CredentialStore,
    private val httpClient: OkHttpClient,
) : MinutesClient {
    override suspend fun generateMinutes(transcript: Transcript): AppResult<MeetingMinutes> {
        val credentials = credentialStore.getMiniMaxCredentials()
            ?: return AppResult.Failure(AppError.MissingCredential(PROVIDER))
        return withContext(Dispatchers.IO) {
            try {
                val requestBody = JSONObject()
                    .put("model", credentials.model)
                    .put("temperature", 0.2)
                    .put("max_completion_tokens", 4000)
                    .put(
                        "messages",
                        JSONArray()
                            .put(JSONObject().put("role", "system").put("content", MinutesPromptBuilder.buildSystemPrompt()))
                            .put(JSONObject().put("role", "user").put("content", MinutesPromptBuilder.buildUserPrompt(transcript.text))),
                    )
                    .toString()
                    .toRequestBody(JSON_MEDIA_TYPE)
                val request = Request.Builder()
                    .url("https://api.minimaxi.com/v1/chat/completions")
                    .header("Authorization", "Bearer ${credentials.apiKey}")
                    .header("Content-Type", "application/json")
                    .post(requestBody)
                    .build()
                val markdown = executeAndParse(request)
                AppResult.Success(MeetingMinutes(transcript.recordingId, markdown, PROVIDER, System.currentTimeMillis()))
            } catch (error: CancellationException) {
                throw error
            } catch (error: Throwable) {
                AppResult.Failure(mapFailure(error))
            }
        }
    }

    private fun executeAndParse(request: Request): String {
        httpClient.newCall(request).execute().use { response ->
            val body = response.body?.string().orEmpty()
            if (response.code == 401 || response.code == 403) throw UnauthorizedProviderException()
            if (!response.isSuccessful) throw ProviderRejectedException("$PROVIDER HTTP ${response.code}")
            val content = JSONObject(body)
                .optJSONArray("choices")
                ?.optJSONObject(0)
                ?.optJSONObject("message")
                ?.optString("content")
                .orEmpty()
            if (content.isBlank()) throw ProviderRejectedException("$PROVIDER returned empty content.")
            return content
        }
    }

    private fun mapFailure(error: Throwable): AppError = when (error) {
        is UnauthorizedProviderException -> AppError.Unauthorized(PROVIDER)
        is ProviderRejectedException -> AppError.ProviderRejected(PROVIDER, error.safeMessage)
        is IOException -> AppError.NetworkUnavailable
        else -> AppError.MalformedProviderResponse(PROVIDER)
    }

    private class UnauthorizedProviderException : RuntimeException()
    private class ProviderRejectedException(val safeMessage: String) : RuntimeException(safeMessage)

    private companion object {
        const val PROVIDER = "MiniMax"
        val JSON_MEDIA_TYPE = "application/json; charset=utf-8".toMediaType()
    }
}
