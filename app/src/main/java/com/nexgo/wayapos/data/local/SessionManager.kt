package com.nexgo.wayapos.data.local

interface SessionManager {

    fun getSessionKey(): String

    fun setSessionKey(sessionKey: String)

    fun setParams(params: String)

    fun getParams(): String

    fun getMerchantID(): String

    fun saveMerchantId(merchantId: String)

    fun getTerminalID(): String

    fun saveTerminalId(terminalId: String)

    fun isKeyExchangeRequired(): Boolean

    fun setTerminalSerialNumber(serial: String)

    fun getTerminalSerialNumber(): String

    fun setIsKeyExchangeRequired(isRequired: Boolean)

    fun setEncryptedPinKey(pinKey: String)

    fun getEncryptedPinKey(): String

    fun setMasterKey(masterKey: String)

    fun getMasterKey(): String

    fun getAuthToken(): String

    fun getAuthRefreshToken(): String

    fun setAuthToken(token: String)

    fun setAuthRefreshToken(token: String)

    fun getTerminalIDFromLogin(): String

    fun saveTerminalIdFromLogin(terminalId: String)

    fun getUserId(): String

    fun saveUserId(userId: String)

    fun getUserAccountNumber(): String

    fun saveUserAccountNumber(accountNumber: String)

    fun saveCanUserTransaction(canTransaction: Boolean)

    fun getCanUserTransaction(): Boolean

    fun getUserAccountName(): String

    fun saveUserAccountName(accountName: String)

}