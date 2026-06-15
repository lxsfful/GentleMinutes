package com.lx.gentleminutes.core.credentials

import android.content.Context
import android.content.SharedPreferences
import android.security.keystore.KeyGenParameterSpec
import android.security.keystore.KeyProperties
import android.util.Base64
import java.nio.charset.StandardCharsets
import java.security.KeyStore
import javax.crypto.Cipher
import javax.crypto.KeyGenerator
import javax.crypto.SecretKey
import javax.crypto.spec.GCMParameterSpec

class EncryptedCredentialStore(context: Context) : CredentialStore {
    private val preferences: SharedPreferences = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    override fun getIFlytekCredentials(): IFlytekCredentials? {
        val appId = getEncrypted(KEY_IFLYTEK_APP_ID).orEmpty()
        val apiKey = getEncrypted(KEY_IFLYTEK_API_KEY).orEmpty()
        val apiSecret = getEncrypted(KEY_IFLYTEK_API_SECRET).orEmpty()
        val secretKey = getEncrypted(KEY_IFLYTEK_SECRET_KEY).orEmpty()
        return IFlytekCredentials(appId, apiKey, apiSecret, secretKey).takeIf { it.isComplete }
    }

    override fun saveIFlytekCredentials(credentials: IFlytekCredentials) {
        preferences.edit()
            .putString(KEY_IFLYTEK_APP_ID, encrypt(credentials.appId))
            .putString(KEY_IFLYTEK_API_KEY, encrypt(credentials.apiKey))
            .putString(KEY_IFLYTEK_API_SECRET, encrypt(credentials.apiSecret))
            .putString(KEY_IFLYTEK_SECRET_KEY, encrypt(credentials.secretKey))
            .apply()
    }

    override fun clearIFlytekCredentials() {
        preferences.edit()
            .remove(KEY_IFLYTEK_APP_ID)
            .remove(KEY_IFLYTEK_API_KEY)
            .remove(KEY_IFLYTEK_API_SECRET)
            .remove(KEY_IFLYTEK_SECRET_KEY)
            .apply()
    }

    override fun getMiniMaxCredentials(): MiniMaxCredentials? {
        val apiKey = getEncrypted(KEY_MINIMAX_API_KEY).orEmpty()
        val model = getEncrypted(KEY_MINIMAX_MODEL).orEmpty().ifBlank { "MiniMax-M3" }
        return MiniMaxCredentials(apiKey, model).takeIf { it.isComplete }
    }

    override fun saveMiniMaxCredentials(credentials: MiniMaxCredentials) {
        preferences.edit()
            .putString(KEY_MINIMAX_API_KEY, encrypt(credentials.apiKey))
            .putString(KEY_MINIMAX_MODEL, encrypt(credentials.model))
            .apply()
    }

    override fun clearMiniMaxCredentials() {
        preferences.edit()
            .remove(KEY_MINIMAX_API_KEY)
            .remove(KEY_MINIMAX_MODEL)
            .apply()
    }

    private fun getEncrypted(key: String): String? = preferences.getString(key, null)?.let(::decrypt)

    private fun encrypt(plainText: String): String {
        val cipher = Cipher.getInstance(TRANSFORMATION)
        cipher.init(Cipher.ENCRYPT_MODE, getOrCreateSecretKey())
        val cipherText = cipher.doFinal(plainText.toByteArray(StandardCharsets.UTF_8))
        val iv = cipher.iv
        return Base64.encodeToString(iv + cipherText, Base64.NO_WRAP)
    }

    private fun decrypt(encoded: String): String {
        val payload = Base64.decode(encoded, Base64.NO_WRAP)
        val iv = payload.copyOfRange(0, GCM_IV_BYTES)
        val cipherText = payload.copyOfRange(GCM_IV_BYTES, payload.size)
        val cipher = Cipher.getInstance(TRANSFORMATION)
        cipher.init(Cipher.DECRYPT_MODE, getOrCreateSecretKey(), GCMParameterSpec(GCM_TAG_BITS, iv))
        return String(cipher.doFinal(cipherText), StandardCharsets.UTF_8)
    }

    private fun getOrCreateSecretKey(): SecretKey {
        val keyStore = KeyStore.getInstance(ANDROID_KEYSTORE).apply { load(null) }
        (keyStore.getEntry(KEY_ALIAS, null) as? KeyStore.SecretKeyEntry)?.let { return it.secretKey }
        val generator = KeyGenerator.getInstance(KeyProperties.KEY_ALGORITHM_AES, ANDROID_KEYSTORE)
        val spec = KeyGenParameterSpec.Builder(KEY_ALIAS, KeyProperties.PURPOSE_ENCRYPT or KeyProperties.PURPOSE_DECRYPT)
            .setBlockModes(KeyProperties.BLOCK_MODE_GCM)
            .setEncryptionPaddings(KeyProperties.ENCRYPTION_PADDING_NONE)
            .setRandomizedEncryptionRequired(true)
            .build()
        generator.init(spec)
        return generator.generateKey()
    }

    private companion object {
        const val PREFS_NAME = "gentle_minutes_credentials"
        const val ANDROID_KEYSTORE = "AndroidKeyStore"
        const val KEY_ALIAS = "gentle_minutes_credentials_key"
        const val TRANSFORMATION = "AES/GCM/NoPadding"
        const val GCM_IV_BYTES = 12
        const val GCM_TAG_BITS = 128
        const val KEY_IFLYTEK_APP_ID = "iflytek_app_id"
        const val KEY_IFLYTEK_API_KEY = "iflytek_api_key"
        const val KEY_IFLYTEK_API_SECRET = "iflytek_api_secret"
        const val KEY_IFLYTEK_SECRET_KEY = "iflytek_secret_key"
        const val KEY_MINIMAX_API_KEY = "minimax_api_key"
        const val KEY_MINIMAX_MODEL = "minimax_model"
    }
}
