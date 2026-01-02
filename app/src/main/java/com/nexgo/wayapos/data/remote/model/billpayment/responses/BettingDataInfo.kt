package com.nexgo.wayapos.data.remote.model.billpayment.responses


import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class BettingDataInfo(
    @SerialName("baxiReference")
    val baxiReference: String?,
    @SerialName("provider_message")
    val providerMessage: String?,
    @SerialName("statusCode")
    val statusCode: String?,
    @SerialName("transactionMessage")
    val transactionMessage: String?,
    @SerialName("transactionReference")
    val transactionReference: String?,
    @SerialName("transactionStatus")
    val transactionStatus: String?
)