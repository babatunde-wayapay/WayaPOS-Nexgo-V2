package com.nexgo.wayapos.data.remote.model.auth


import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class PosTerminalData(
    @SerialName("data")
    val posData: PosData,
    @SerialName("error")
    val error: String?,
    @SerialName("message")
    val message: String?,
    @SerialName("posAccount")
    val posAccount: String?,
    @SerialName("success")
    val success: Boolean?,
    @SerialName("terminalId")
    val terminalId: String?,
    @SerialName("terminalSerialNumber")
    val terminalSerialNumber: String?,
    @SerialName("timestamp")
    val timestamp: String?
)