package com.nexgo.wayapos.utils

import javax.crypto.Cipher
import javax.crypto.spec.SecretKeySpec

class DesCryptor {
    private val transformation = "DESede/ECB/Nopadding"
    private val cipher: Cipher = Cipher.getInstance(transformation)

    fun decrypt(input: String, masterKey: String): String {
        cipher.init(Cipher.DECRYPT_MODE, getSecretKey(masterKey.fromHexString()))
        return cipher.doFinal(input.fromHexString()).toHexString()
    }

    fun encrypt(input: String, masterKey: String): String {
        cipher.init(Cipher.ENCRYPT_MODE, getSecretKey(masterKey.fromHexString()))
        return cipher.doFinal(input.fromHexString()).toHexString()
    }

    private fun getSecretKey(masterKey: ByteArray) = SecretKeySpec(masterKey, "DESede")
}