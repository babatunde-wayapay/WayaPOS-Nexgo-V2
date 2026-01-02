package com.nexgo.wayapos.data.remote.model.billpayment.responses


import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class BettingPaymentResponse(
    @SerialName("code")
    val code: String?,
    @SerialName("data")
    val `data`: BettingDataInfo?,
    @SerialName("message")
    val message: String?,
    @SerialName("status")
    val status: String?
)