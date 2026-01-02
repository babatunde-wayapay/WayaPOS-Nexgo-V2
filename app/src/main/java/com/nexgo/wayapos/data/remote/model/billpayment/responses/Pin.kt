package com.nexgo.wayapos.data.remote.model.billpayment.responses


import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class Pin(
    @SerialName("expiresOn")
    val expiresOn: String?,
    @SerialName("instructions")
    val instructions: String?,
    @SerialName("pin")
    val pin: String?,
    @SerialName("serialNumber")
    val serialNumber: String?
)