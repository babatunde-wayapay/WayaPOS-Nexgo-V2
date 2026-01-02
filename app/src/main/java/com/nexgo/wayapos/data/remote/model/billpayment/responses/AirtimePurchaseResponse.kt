package com.nexgo.wayapos.data.remote.model.billpayment.responses


import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class AirtimePurchaseResponse(
    @SerialName("data")
    val airtimeData: AirtimeData?,
    @SerialName("message")
    val message: String?,
    @SerialName("status")
    val status: String?
)