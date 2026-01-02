package com.nexgo.wayapos.data.remote.model.billpayment.responses


import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class ElectricityPurchaseResponse(
    @SerialName("data")
    val electricityData: ElectricityData?,
    @SerialName("code")
    val code: String?,
    @SerialName("message")
    val message: String?,
    @SerialName("status")
    val status: String?
)