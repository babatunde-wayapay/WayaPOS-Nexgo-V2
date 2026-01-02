package com.nexgo.wayapos.data.remote.model.billpayment.responses


import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class EPinPurchaseResponse(
    @SerialName("pins")
    val pins: List<Pin>?,
    @SerialName("statusCode")
    val statusCode: String?,
    @SerialName("transactionMessage")
    val transactionMessage: String?,
    @SerialName("transactionReference")
    val transactionReference: String?,
    @SerialName("transactionStatus")
    val transactionStatus: String?
)