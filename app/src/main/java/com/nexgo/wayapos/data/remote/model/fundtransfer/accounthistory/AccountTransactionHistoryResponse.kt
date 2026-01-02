package com.nexgo.wayapos.data.remote.model.fundtransfer.accounthistory


import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class AccountTransactionHistoryResponse(
    @SerialName("data")
    val data: HistoryResponseData?,
    @SerialName("message")
    val message: String?,
    @SerialName("requestId")
    val requestId: String?,
    @SerialName("success")
    val success: Boolean?,
    @SerialName("timestamp")
    val timestamp: String?
)