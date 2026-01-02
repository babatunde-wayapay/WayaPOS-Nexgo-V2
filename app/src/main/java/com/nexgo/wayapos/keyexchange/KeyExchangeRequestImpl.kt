package com.nexgo.wayapos.keyexchange

import com.nexgo.wayapos.data.local.SessionManager
import com.nexgo.wayapos.data.remote.ISO8583Service
import com.nexgo.wayapos.iso8583.RequestBody
import com.nexgo.wayapos.utils.AesCryptor
import com.nexgo.wayapos.utils.DesCryptor
import com.nexgo.wayapos.utils.generateRandomNumber
import com.nexgo.wayapos.utils.getStan
import com.nexgo.wayapos.utils.isApprovedCompletely
import org.jpos.iso.ISOMsg
import timber.log.Timber
import javax.inject.Inject

class KeyExchangeRequestImpl @Inject constructor(
    private val sessionManager: SessionManager,
    private val isoService: ISO8583Service,
    private val desCryptor: DesCryptor,
    private val aesCryptor: AesCryptor
): KeyExchangeRequest {
    private var terminalIdForKE = ""

    companion object {
        const val MTI = "0800"
        const val TMK_PROCESSING_CODE = "9A0000"
        const val TSK_PROCESSING_CODE = "9B0000"
        const val TPK_PROCESSING_CODE = "9G0000"
        const val PARAM_PROCESSING_CODE = "9C0000"
    }

    override suspend fun perform(terminalId: String): Result<TerminalKeys> {
        return try {
            println("Key Change Perform called")
            terminalIdForKE = terminalId
            val terminalMasterKey = requestTerminalMasterKey()
            val terminalSessionKey = requestTerminalSessionKey(terminalMasterKey)
            val terminalPinkey= requestTerminalPinKey(terminalSessionKey, terminalMasterKey)
            val params = requestParameters(terminalSessionKey)
            return Result.success(
                TerminalKeys(
                    terminalMasterKey = terminalMasterKey,
                    terminalSessionKey = terminalSessionKey,
                    encryptedTerminalPinKey = terminalPinkey.first,
                    terminalPinKey = terminalPinkey.second,
                    params = params
                )
            )
        } catch (ex: Throwable) {
            Timber.e(ex)
            Timber.d("KE Request")
            Result.failure(ex)
        }
    }

    private suspend fun requestTerminalMasterKey(): String {
        val masterKeyRequest = getKeyExchangeRequest(TMK_PROCESSING_CODE)
        val result = isoService.sendRequest(masterKeyRequest, "")
        val response = result.getOrNull() ?: throw Exception("TMK Failed: (RC: -1)")
        if (response.isApprovedCompletely()) {
            val encryptedTerminalMasterKey = response.getString(53).take(32)
            return desCryptor.decrypt(encryptedTerminalMasterKey, getClearTerminalMasterKey())
        } else {
            throw Throwable("TMK failed. (RC: ${response.getValue(39)})")
        }
    }

    private suspend fun requestTerminalSessionKey(masterKey: String): String {
        val tskRequest = getKeyExchangeRequest(TSK_PROCESSING_CODE)
        val result = isoService.sendRequest(tskRequest)
        val response = result.getOrNull() ?: throw Exception("TSK Failed: (RC: -1)")
        if (response.isApprovedCompletely()) {
            val encryptedSessionKey = response.getString(53).take(32)
            return desCryptor.decrypt(encryptedSessionKey, masterKey)
        } else {
            throw Throwable("TSK failed. (RC: ${response.getValue(39)})")
        }
    }

    private suspend fun requestTerminalPinKey(sessionKey: String, masterKey: String): Pair<String, String> {
        val tpkRequest = getKeyExchangeRequest(TPK_PROCESSING_CODE)
        val result = isoService.sendRequest(tpkRequest, sessionKey)
        val response = result.getOrNull() ?: throw Exception("TPK Failed: (RC: -1)")
        if (response.isApprovedCompletely()) {
            val encryptedPinKey = response.getString(53).take(32)
            return Pair(encryptedPinKey, desCryptor.decrypt(encryptedPinKey, masterKey))
        } else {
            throw Throwable("TPK failed. (RC: ${response.getValue(39)})")
        }
    }

    private suspend fun requestParameters(sessionKey: String): String {
        val paramRequest = getKeyExchangeRequest(PARAM_PROCESSING_CODE)
        paramRequest.set(62, "01008$terminalIdForKE")
        val result = isoService.sendRequest(paramRequest, sessionKey)
        val response = result.getOrNull() ?: throw Exception("Param download Failed: (RC: -1)")
        if (response.isApprovedCompletely()) {
            return response.getString(62)
        } else {
            throw Throwable("PARAM DOWNLOAD failed. (RC: ${response.getValue(39)})")
        }
    }

    private fun  getClearTerminalMasterKey() = "11111111111111111111111111111111"

    private fun getKeyExchangeRequest(processingCode: String): ISOMsg {
        return RequestBody.getDefaultBody().apply {
            mti = MTI
            set(3, processingCode)
            set(11, getStan())
            set(37, generateRandomNumber(12))
            set(41, terminalIdForKE)
        }
    }

}