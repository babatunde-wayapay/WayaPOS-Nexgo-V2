package com.nexgo.wayapos.data.remote.model.fundtransfer.accountbalance


import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class DataResponse(
    @SerialName("data")
    val data: AccountBalanceData?,
    @SerialName("message")
    val message: String?,
    @SerialName("requestId")
    val requestId: String?,
    @SerialName("success")
    val success: Boolean?,
    @SerialName("timestamp")
    val timestamp: String?
)