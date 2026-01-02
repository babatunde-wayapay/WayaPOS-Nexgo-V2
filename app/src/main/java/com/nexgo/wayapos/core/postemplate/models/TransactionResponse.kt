package com.nexgo.wayapos.core.postemplate.models

import kotlinx.serialization.Serializable

@Serializable
data class TransactionResponseInfo(
    val responseCode: String = DEFAULT_RESPONSE_CODE,
    val stan: String = "",
    val authCode: String = "",
    val isApproved: Boolean = false
) {
    companion object {
        const val DEFAULT_RESPONSE_CODE = "96"
    }

    fun withDefaultRC(): TransactionResponseInfo {
        return copy(responseCode = DEFAULT_RESPONSE_CODE)
    }
}

