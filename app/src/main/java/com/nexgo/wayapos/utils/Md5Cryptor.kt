package com.nexgo.wayapos.utils

import java.security.MessageDigest
import java.security.NoSuchAlgorithmException

class Md5Cryptor {

    fun convert(s: String): String {
        try {
            val md = MessageDigest.getInstance("MD5")
            md.update(s.toByteArray())
            val byteData = md.digest()
            val hexString = StringBuilder()
            for (byteDatum in byteData) {
                val hex = Integer.toHexString(0xff and byteDatum.toInt())
                if (hex.length == 1) hexString.append('0')
                hexString.append(hex)
            }
            return hexString.toString().uppercase().trim();
        } catch (ex: NoSuchAlgorithmException) {
            return "Error."
        }
    }

}