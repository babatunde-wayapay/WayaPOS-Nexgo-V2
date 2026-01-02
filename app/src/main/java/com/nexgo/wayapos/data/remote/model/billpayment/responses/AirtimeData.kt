package com.nexgo.wayapos.data.remote.model.billpayment.responses


import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class AirtimeData(
    @SerialName("additionalInfo")
    val additionalInfo: String?,
    @SerialName("amount")
    val amount: Double?,
    @SerialName("pins")
    val pins: String?,
    @SerialName("recipient")
    val recipient: String?,
    @SerialName("serviceType")
    val serviceType: String?,
    @SerialName("status")
    val status: String?,
    @SerialName("token")
    val token: String?,
    @SerialName("transactionDate")
    val transactionDate: List<Int?>?,
    @SerialName("transactionReference")
    val transactionReference: String?
)