package com.nexgo.wayapos.data.remote.model.auth


import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class TerminalLoginResponse(
    @SerialName("data")
    val data: LoginResponseData?,
    @SerialName("message")
    val message: String?,
    @SerialName("requestId")
    val requestId: String?,
    @SerialName("success")
    val success: Boolean?,
    @SerialName("timestamp")
    val timestamp: String?
)