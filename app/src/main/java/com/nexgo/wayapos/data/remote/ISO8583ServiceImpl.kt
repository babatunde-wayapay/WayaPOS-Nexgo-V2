package com.nexgo.wayapos.data.remote


import com.nexgo.wayapos.iso8583.RequestChannel
import com.nexgo.wayapos.iso8583.RequestPackager
import com.nexgo.wayapos.utils.fromHexString
import com.nexgo.wayapos.utils.performSHA256Hash

import org.jpos.iso.ISOChannel
import org.jpos.iso.ISOMsg
import org.jpos.iso.ISOUtil
import org.jpos.util.Logger
import org.jpos.util.SimpleLogListener
import timber.log.Timber
import javax.inject.Inject

class ISO8583ServiceImpl @Inject constructor(
//    private val sessionManager: SessionManager
) : ISO8583Service {

    override suspend fun sendRequest(isoMsg: ISOMsg, sessionKey: String): Result<ISOMsg> {
        return try {
            val isoChannel = getISOChannel()
            isoMsg.packager = isoChannel.packager
            isoMsg.removeBlankFields()
            isoMsg.repackMessageAndSetHash(sessionKey)
            isoChannel.connect()
            isoChannel.send(isoMsg)
            val response = isoChannel.receive()
            isoChannel.disconnect()
            Result.success(response)
        } catch (e: Exception) {
            Timber.e(e)
            Result.failure(e)
        }
    }

    private fun getISOChannel(): ISOChannel {
        //Staging 18.132.219.235:1032
        //Prod 18.175.80.194:2032
        //Test: 10.0.2.46
        Timber.d("IP: ${"switch.wayapos.ng"} \nPORT: ${"2032"} isSSL: ${false}")
        Timber.d("IP: ${"switch.wayapos.ng"} \nPORT: ${"2032"} isSSL: ${false}")
        return RequestChannel.getChannel("switch.wayapos.ng", 2032, false)
            .also { isoChannel ->
                isoChannel.packager = RequestPackager()
                isoChannel.setLogger(
                    Logger().apply {
                        addListener(SimpleLogListener(System.out))
                    },
                    "morefun-logger",
                )
            }
    }

    private fun ISOMsg.repackMessageAndSetHash(sessionKey: String) {
        if (sessionKey.isNotBlank()) {
            val hashField = getHashField(maxField)
            set(hashField, ISOUtil.hex2byte("0".repeat(64)))
            val pack = pack()
            val trimmed = ByteArray(pack.size - 64) { index ->
                pack[index]
            }
            val hash = getHashValue(trimmed, sessionKey)
            set(hashField, hash)
        }
    }

    private fun getHashField(maxField: Int): Int {
        return when {
            maxField <= 64 -> {
                64
            }

            maxField <= 128 -> {
                128
            }

            else -> throw IllegalStateException("Max field number supported is 128")
        }
    }

    private fun getHashValue(packedMsg: ByteArray, sessionKey: String): ByteArray {
        return performSHA256Hash(packedMsg, sessionKey.fromHexString())
    }

    private fun ISOMsg.removeBlankFields() {
        for (i in 0 until maxField) {
            try {
                if (hasField(i) && getString(i).isBlank()) {
                    unset(i)
                }
            } catch (e: Exception) {
                Timber.e(e)
            }
        }
    }
}