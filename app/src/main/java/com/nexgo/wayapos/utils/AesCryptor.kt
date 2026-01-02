package com.nexgo.wayapos.utils

import android.util.Base64
import timber.log.Timber
import javax.crypto.Cipher
import javax.crypto.spec.IvParameterSpec
import javax.crypto.spec.SecretKeySpec
import kotlin.text.toHexString

class AesCryptor {

    private val transformation = "AES/CBC/PKCS5Padding"
    private val cipher: Cipher = Cipher.getInstance(transformation)

    fun decrypt(cipherHex: String?, encryptionKey: String, encryptionInitVector: String): String {
        try {
            val decodedHex: ByteArray = cipherHex?.fromHexString() ?: return ""
            val keySpec = SecretKeySpec(encryptionKey.toByteArray(), "AES")
            val ivSpec = IvParameterSpec(encryptionInitVector.toByteArray())
            cipher.init(Cipher.DECRYPT_MODE, keySpec, ivSpec)
            val decryptedText = cipher.doFinal(decodedHex)

            return String(decryptedText)
        } catch (ex: Exception) {
            Timber.e(ex)
            return ""
        }
    }

    @OptIn(ExperimentalStdlibApi::class)
    fun encrypt(input: String, encryptionKey: String, encryptionInitVector: String): String {
        try {
            val keySpec = SecretKeySpec(encryptionKey.toByteArray(), "AES")
            val ivSpec = IvParameterSpec(encryptionInitVector.toByteArray())
            cipher.init(Cipher.ENCRYPT_MODE, keySpec, ivSpec)
            val result = cipher.doFinal(input.toByteArray()).toHexString()
            return result
        } catch (ex: Exception) {
            Timber.e(ex)
            return ""
        }
    }

    fun decryptQrCodeContent(content: String?, encryptionKey: String, encryptionInitVector: String): String {
        try {
            val decodedHex: ByteArray = content?.let {
                Base64.decode(it, Base64.NO_WRAP)
            } ?: return ""

            val keySpec = SecretKeySpec(encryptionKey.toByteArray(), "AES")
            val ivSpec = IvParameterSpec(encryptionInitVector.toByteArray())
            cipher.init(Cipher.DECRYPT_MODE, keySpec, ivSpec)
            val decryptedText = cipher.doFinal(decodedHex)
            return String(decryptedText)
        } catch (ex: Exception) {
            Timber.e(ex)
            return ""
        }
    }

    fun encryptQrCodeContent(
        content: String,
        encryptionKey: String,
        encryptionInitVector: String
    ): String {
        try {
            val keySpec = SecretKeySpec(encryptionKey.toByteArray(), "AES")
            val ivSpec = IvParameterSpec(encryptionInitVector.toByteArray())
            cipher.init(Cipher.ENCRYPT_MODE, keySpec, ivSpec)
            val result = cipher.doFinal(content.toByteArray())
            return String(Base64.encode(result, Base64.NO_WRAP))
        } catch (ex: Exception) {
            Timber.e(ex)
            return ""
        }
    }

}