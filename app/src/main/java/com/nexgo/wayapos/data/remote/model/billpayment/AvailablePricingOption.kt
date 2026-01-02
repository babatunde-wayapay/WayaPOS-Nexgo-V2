package com.nexgo.wayapos.data.remote.model.billpayment


import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class AvailablePricingOption(
    @SerialName("invoicePeriod")
    val invoicePeriod: Int?,
    @SerialName("monthsPaidFor")
    val monthsPaidFor: Int?,
    @SerialName("price")
    val price: Int?
)