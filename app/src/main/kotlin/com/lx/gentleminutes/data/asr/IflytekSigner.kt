package com.lx.gentleminutes.data.asr

import java.security.MessageDigest
import java.util.Base64
import javax.crypto.Mac
import javax.crypto.spec.SecretKeySpec

object IflytekSigner {
    fun createStandardSigna(appId: String, timestampSeconds: Long, secretKey: String): String {
        val md5 = MessageDigest.getInstance("MD5")
            .digest((appId + timestampSeconds).toByteArray(Charsets.UTF_8))
            .joinToString(separator = "") { byte -> "%02x".format(byte) }
        val mac = Mac.getInstance("HmacSHA1")
        mac.init(SecretKeySpec(secretKey.toByteArray(Charsets.UTF_8), "HmacSHA1"))
        return Base64.getEncoder().encodeToString(mac.doFinal(md5.toByteArray(Charsets.UTF_8)))
    }
}
