package com.nexgo.wayapos.data.local

import android.content.SharedPreferences
import androidx.core.content.edit
import kotlinx.serialization.json.Json
import javax.inject.Inject

class SessionManagerImpl @Inject constructor(
    private val preferences: SharedPreferences,
    private val json: Json
): SessionManager {
    override fun getSessionKey(): String {
       return preferences.getString(SESSION_KEY, "") ?: ""
    }

    override fun setSessionKey(sessionKey: String) {
        preferences.edit(true) {
            putString(SESSION_KEY, sessionKey)
        }
    }

    override fun setParams(params: String) {
        preferences.edit(true) {
            putString(PARAMS, params)
        }
    }

    override fun getParams(): String {
        return preferences.getString(PARAMS, "") ?: ""
    }

    override fun getMerchantID(): String {
        return preferences.getString(MERCHANT_ID, null) ?: ""
    }

    override fun saveMerchantId(merchantId: String) {
        preferences.edit(true) {
            putString(MERCHANT_ID, merchantId)
        }
    }

    override fun getTerminalID(): String {
        return preferences.getString(TERMINAL_ID, null) ?: ""
    }

    override fun saveTerminalId(terminalId: String) {
        preferences.edit(true) {
            putString(TERMINAL_ID, terminalId)
        }
    }

    override fun isKeyExchangeRequired(): Boolean {
        return preferences.getBoolean(KEY_EXCHANGE_REQUIRED, true)
    }

    override fun setTerminalSerialNumber(serial: String) {
        preferences.edit(true) {
            putString(TERMINAL_SERIAL_NO, serial)
        }
    }

    override fun getTerminalSerialNumber(): String {
        return preferences.getString(TERMINAL_SERIAL_NO, null) ?: ""
    }

    override fun setIsKeyExchangeRequired(isRequired: Boolean) {
        preferences.edit {
            putBoolean(KEY_EXCHANGE_REQUIRED, isRequired)
        }
    }

    override fun setEncryptedPinKey(pinKey: String) {
        preferences.edit(true) {
            putString(ENCRYPTED_PIN_KEY, pinKey)
        }
    }

    override fun getEncryptedPinKey(): String {
        return preferences.getString(ENCRYPTED_PIN_KEY, null) ?: ""
    }

    override fun setMasterKey(masterKey: String) {
        preferences.edit(true) {
            putString(MASTER_KEY, masterKey)
        }
    }

    override fun getMasterKey(): String {
        return preferences.getString(MASTER_KEY, null) ?: ""
    }

    override fun getAuthToken(): String {
        return preferences.getString(AUTH_TOKEN, null) ?: ""
    }

    override fun getAuthRefreshToken(): String {
        return preferences.getString(AUTH_REFRESH_TOKEN, null) ?: ""
    }

    override fun setAuthToken(token: String) {
        preferences.edit(true) {
            putString(AUTH_TOKEN, token)
        }
    }

    override fun setAuthRefreshToken(token: String) {
        preferences.edit(true) {
            putString(AUTH_REFRESH_TOKEN, token)
        }
    }

    override fun getTerminalIDFromLogin(): String {
        return preferences.getString(USER_TERMINAL_ID, null) ?: ""
    }

    override fun saveTerminalIdFromLogin(terminalId: String) {
        preferences.edit(true) {
            putString(USER_TERMINAL_ID, terminalId)
        }
    }

    override fun getUserId(): String {
        return preferences.getString(USER_ID, null) ?: ""
    }

    override fun saveUserId(userId: String) {
        preferences.edit(true) {
            putString(USER_ID, userId)
        }
    }

    override fun getUserAccountNumber(): String {
        return preferences.getString(USER_ACCOUNT_NUMBER, null) ?: ""
    }

    override fun saveUserAccountNumber(accountNumber: String) {
        preferences.edit(true) {
            putString(USER_ACCOUNT_NUMBER, accountNumber)
        }
    }

    override fun saveCanUserTransaction(canTransaction: Boolean) {
        preferences.edit(true) {
            putBoolean(USER_TRANSACT, canTransaction)
        }
    }

    override fun getCanUserTransaction(): Boolean {
        return preferences.getBoolean(USER_TRANSACT, false)
    }

    override fun getUserAccountName(): String {
        return preferences.getString(USER_ACCOUNT_NAME, null) ?: ""
    }

    override fun saveUserAccountName(accountName: String) {
        preferences.edit(true) {
            putString(USER_ACCOUNT_NAME, accountName)
        }
    }

    private companion object {
        const val SESSION_KEY = "session-key"
        const val ENCRYPTED_PIN_KEY = "encrypted-pin-key"
        const val MASTER_KEY = "master-key"
        const val PARAMS = "params"
        const val TERMINAL_ID = "terminal-id"
        const val MERCHANT_ID = "merchant-id"
        const val KEY_EXCHANGE_REQUIRED = "key-exchange-required"
        const val TERMINAL_SERIAL_NO = "terminal-serial-no"
        const val AUTH_TOKEN = "auth_token"
        const val AUTH_REFRESH_TOKEN = "auth_refresh_token"
        const val USER_ACCOUNT_NUMBER = "user_account_number"
        const val USER_ID = "user_id"
        const val USER_TRANSACT = "user_transact"
        const val USER_TERMINAL_ID = "user_terminal_id"
        const val USER_ACCOUNT_NAME = "user_account_name"

    }





}