package com.nexgo.wayapos.domain.usescase

import com.nexgo.oaf.apiv3.DeviceEngine
import com.nexgo.wayapos.core.postemplate.models.TerminalKeyType
import com.nexgo.wayapos.data.local.SessionManager
import com.nexgo.wayapos.emv.PosDevice
import com.nexgo.wayapos.keyexchange.KeyExchangeRequest
import dagger.Lazy
import timber.log.Timber
import javax.inject.Inject

class KeyExchangeUseCase @Inject constructor(
    private val keyExchangeRequest: KeyExchangeRequest,
    private val sessionManager: SessionManager,
    private val posDevice: PosDevice,
    private val deviceEngine: Lazy<DeviceEngine>
): BaseUseCase<String?, Pair<Boolean, String>> {
    override suspend fun invoke(input: String?): Pair<Boolean, String> {
        return try {
            val terminalKeysResult = keyExchangeRequest.perform(input ?: "")
            if (terminalKeysResult.isSuccess) {
                val terminalKeys = terminalKeysResult.getOrNull() ?: return Pair(
                    terminalKeysResult.isSuccess,
                    "${terminalKeysResult.exceptionOrNull()?.message}"
                )

                Timber.d("MasterKey: ${terminalKeys.terminalMasterKey}")
                Timber.d("Enc PIN KEY: ${terminalKeys.encryptedTerminalPinKey}")
                Timber.d("Clear PIN KEY: ${terminalKeys.terminalPinKey}")
                Timber.d("Clear Session KEY: ${terminalKeys.terminalSessionKey}")

                val isTerminalMasterKeyInjected = posDevice.injectKey(
                    key = terminalKeys.terminalMasterKey,
                    terminalKeyType = TerminalKeyType.TMK,
                    index = 0
                )

                val isTerminalPinKeyInjected = posDevice.injectKey(
                    key = terminalKeys.encryptedTerminalPinKey,
                    terminalKeyType = TerminalKeyType.TPK,
                    index = 0
                )

                if (isTerminalMasterKeyInjected && isTerminalPinKeyInjected) {
                    Timber.d("KE Successful")
                    sessionManager.setIsKeyExchangeRequired(false)
                    sessionManager.saveTerminalId(input ?: "")
                    sessionManager.setSessionKey(terminalKeys.terminalSessionKey)
                    sessionManager.setParams(terminalKeys.params)
                    sessionManager.setTerminalSerialNumber("") //TODO: Device SN
                    Pair(terminalKeysResult.isSuccess, "${terminalKeysResult.getOrNull()?.params}")
                } else {
                    Pair(false, "Failed to inject either the TMK or the TPK")
                }

            } else {
                Pair(terminalKeysResult.isSuccess, "${terminalKeysResult.exceptionOrNull()?.message}")
            }
        } catch (e: Throwable) {
            Timber.e(e)
            Timber.d("KE USECASE ERROR")
            Pair(false, e.message ?: "Key Exchange was interrupted by an Exception")
        }
    }

}