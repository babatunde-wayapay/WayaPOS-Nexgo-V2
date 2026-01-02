package com.nexgo.wayapos.data.remote.model.auth


import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class TerminalLoginRequest(
    @SerialName("terminalId")
    val terminalId: String?,
    @SerialName("password")
    val password: String?,
    @SerialName("deviceInfo")
    val deviceInfo: DeviceInfo?,
    @SerialName("ipAddress")
    val ipAddress: String?,
)