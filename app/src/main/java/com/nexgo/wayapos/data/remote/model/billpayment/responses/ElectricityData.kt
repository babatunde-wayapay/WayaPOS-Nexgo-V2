package com.nexgo.wayapos.data.remote.model.billpayment.responses


import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class ElectricityData(
    @SerialName("amountOfPower")
    val amountOfPower: String?,
    @SerialName("statusCode")
    val statusCode: String?,
    @SerialName("tokenAmount")
    val tokenAmount: Double?,
    @SerialName("tokenCode")
    val tokenCode: String?,
    @SerialName("transactionMessage")
    val transactionMessage: String?,
    @SerialName("transactionReference")
    val transactionReference: String?,
    @SerialName("transactionStatus")
    val transactionStatus: String?
)