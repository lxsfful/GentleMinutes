package com.lx.gentleminutes.data.asr

import com.lx.gentleminutes.core.credentials.CredentialStore
import com.lx.gentleminutes.core.result.AppError
import com.lx.gentleminutes.core.result.AppResult
import com.lx.gentleminutes.domain.model.Recording
import com.lx.gentleminutes.domain.model.Transcript
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext
import okhttp3.HttpUrl.Companion.toHttpUrl
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.asRequestBody
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.io.IOException

class IflytekAsrClient(
    private val credentialStore: CredentialStore,
    private val httpClient: OkHttpClient,
    private val clockSeconds: () -> Long = { System.currentTimeMillis() / 1000L },
) : AsrClient {
    override suspend fun transcribe(recording: Recording): AppResult<Transcript> {
        val credentials = credentialStore.getIFlytekCredentials()
            ?: return AppResult.Failure(AppError.MissingCredential(PROVIDER))
        if (credentials.secretKey.isBlank()) {
            return AppResult.Failure(AppError.MissingCredential("$PROVIDER standard secret key"))
        }
        val audioFile = File(recording.filePath)
        if (!audioFile.exists()) return AppResult.Failure(AppError.AudioFileMissing)

        return withContext(Dispatchers.IO) {
            try {
                val uploadResponse = uploadRecording(credentials.appId, credentials.secretKey, recording, audioFile)
                val orderId = parseOrderId(uploadResponse)
                val transcript = pollTranscript(credentials.appId, credentials.secretKey, orderId)
                AppResult.Success(Transcript(recording.id, transcript, PROVIDER, System.currentTimeMillis()))
            } catch (error: CancellationException) {
                throw error
            } catch (error: Throwable) {
                AppResult.Failure(mapFailure(error))
            }
        }
    }

    private fun uploadRecording(appId: String, secretKey: String, recording: Recording, audioFile: File): String {
        val timestamp = clockSeconds()
        val url = "$BASE_URL/upload".toHttpUrl().newBuilder()
            .addQueryParameter("appId", appId)
            .addQueryParameter("ts", timestamp.toString())
            .addQueryParameter("signa", IflytekSigner.createStandardSigna(appId, timestamp, secretKey))
            .addQueryParameter("fileName", audioFile.name)
            .addQueryParameter("fileSize", audioFile.length().toString())
            .addQueryParameter("duration", (recording.durationMillis / 1000L).coerceAtLeast(1L).toString())
            .build()
        val body = audioFile.asRequestBody("application/octet-stream".toMediaType())
        val request = Request.Builder().url(url).post(body).build()
        return execute(request)
    }

    private suspend fun pollTranscript(appId: String, secretKey: String, orderId: String): String {
        repeat(MAX_RESULT_POLLS) { attempt ->
            val resultResponse = queryResult(appId, secretKey, orderId)
            try {
                return parseTranscript(resultResponse)
            } catch (processing: ProcessingNotReadyException) {
                if (attempt == MAX_RESULT_POLLS - 1) throw ProviderRejectedException("$PROVIDER result is still processing. Try again later.")
                delay(RESULT_POLL_DELAY_MS)
            }
        }
        throw ProviderRejectedException("$PROVIDER result is still processing. Try again later.")
    }

    private fun queryResult(appId: String, secretKey: String, orderId: String): String {
        val timestamp = clockSeconds()
        val url = "$BASE_URL/getResult".toHttpUrl().newBuilder()
            .addQueryParameter("appId", appId)
            .addQueryParameter("ts", timestamp.toString())
            .addQueryParameter("signa", IflytekSigner.createStandardSigna(appId, timestamp, secretKey))
            .addQueryParameter("orderId", orderId)
            .build()
        val request = Request.Builder().url(url).get().build()
        return execute(request)
    }

    private fun execute(request: Request): String {
        httpClient.newCall(request).execute().use { response ->
            val body = response.body?.string().orEmpty()
            if (response.code == 401 || response.code == 403) throw UnauthorizedProviderException()
            if (!response.isSuccessful) throw ProviderRejectedException("$PROVIDER HTTP ${response.code}")
            return body
        }
    }

    private fun parseOrderId(payload: String): String {
        val json = JSONObject(payload)
        val code = json.optString("code")
        if (code.isNotBlank() && code != "000000") throw ProviderRejectedException(json.optString("desc", "$PROVIDER rejected upload."))
        val content = json.optJSONObject("content")
        return content?.optString("orderId")?.takeIf { it.isNotBlank() }
            ?: json.optString("orderId").takeIf { it.isNotBlank() }
            ?: throw ProviderRejectedException("$PROVIDER did not return an order id.")
    }

    fun parseTranscript(payload: String): String {
        val json = JSONObject(payload)
        val code = json.optString("code")
        if (code.isNotBlank() && code != "000000") throw ProviderRejectedException(json.optString("desc", "$PROVIDER rejected result."))
        val content = json.optJSONObject("content") ?: json
        val raw = content.optString("orderResult").ifBlank { content.optString("result") }
        if (raw.isBlank()) throw ProcessingNotReadyException()
        return runCatching { extractTextFromOrderResult(raw) }.getOrElse { raw }.ifBlank { raw }
    }

    private fun extractTextFromOrderResult(raw: String): String {
        val lattice = JSONObject(raw).optJSONArray("lattice") ?: return raw
        return buildString {
            for (index in 0 until lattice.length()) {
                val item = lattice.optJSONObject(index) ?: continue
                val jsonOneBest = item.optString("json_1best")
                if (jsonOneBest.isBlank()) continue
                appendWords(JSONObject(jsonOneBest).optJSONObject("st")?.optJSONArray("rt"))
            }
        }.trim()
    }

    private fun StringBuilder.appendWords(rt: JSONArray?) {
        if (rt == null) return
        for (i in 0 until rt.length()) {
            val ws = rt.optJSONObject(i)?.optJSONArray("ws") ?: continue
            for (j in 0 until ws.length()) {
                val cw = ws.optJSONObject(j)?.optJSONArray("cw") ?: continue
                for (k in 0 until cw.length()) append(cw.optJSONObject(k)?.optString("w").orEmpty())
            }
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
    private class ProcessingNotReadyException : RuntimeException()

    private companion object {
        const val PROVIDER = "iFlytek"
        const val BASE_URL = "https://raasr.xfyun.cn/v2/api"
        const val MAX_RESULT_POLLS = 6
        const val RESULT_POLL_DELAY_MS = 2_000L
    }
}
