package com.nexgo.wayapos.data.remote.model.fundtransfer.accountbalance


import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class ResponseData(
    @SerialName("data")
    val `data`: DataResponse?,
    @SerialName("error")
    val error: String?,
    @SerialName("message")
    val message: String?,
    @SerialName("success")
    val success: Boolean?,
    @SerialName("timestamp")
    val timestamp: String?
)