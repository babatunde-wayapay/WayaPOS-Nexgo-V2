package com.nexgo.wayapos.data.remote.model.auth


import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class PosLoginResponse(
    @SerialName("data")
    val posTerminalData: PosTerminalData?,
    @SerialName("message")
    val message: String?,
    @SerialName("requestId")
    val requestId: String?,
    @SerialName("success")
    val success: Boolean?,
    @SerialName("timestamp")
    val timestamp: String?
)