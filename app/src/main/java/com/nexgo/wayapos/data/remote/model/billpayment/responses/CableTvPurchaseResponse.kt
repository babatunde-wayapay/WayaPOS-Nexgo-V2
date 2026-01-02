package com.nexgo.wayapos.data.remote.model.billpayment.responses


import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class CableTvPurchaseResponse(
    @SerialName("code")
    val code: String?,
    @SerialName("data")
    val cableTvInfo: CableTvInfo?,
    @SerialName("message")
    val message: String?,
    @SerialName("status")
    val status: String?
)