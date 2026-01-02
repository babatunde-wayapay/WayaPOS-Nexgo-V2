package com.nexgo.wayapos.utils

import java.security.MessageDigest
import java.security.NoSuchAlgorithmException

fun performSHA256Hash(input: ByteArray, seed: ByteArray): ByteArray {
    val md: MessageDigest
    var digest: ByteArray
    try {
        md = MessageDigest.getInstance("SHA-256")
        md.reset()
        md.update(seed)
        md.update(input)
        digest = md.digest()
    } catch (e: NoSuchAlgorithmException) {
        e.printStackTrace()
        digest = byteArrayOf(0x00)
    }
    return digest
}
