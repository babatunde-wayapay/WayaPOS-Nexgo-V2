package com.nexgo.wayapos.data.remote.model.fundtransfer.accounthistory


import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class HistoryResponseData(
    @SerialName("data")
    val transactionHistory: List<TransactionHistoryData>?,
    @SerialName("error")
    val error: String?,
    @SerialName("message")
    val message: String?,
    @SerialName("success")
    val success: Boolean?,
    @SerialName("timestamp")
    val timestamp: String?
)