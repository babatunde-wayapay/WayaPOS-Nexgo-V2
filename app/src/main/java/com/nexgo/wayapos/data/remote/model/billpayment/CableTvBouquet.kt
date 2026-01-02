package com.nexgo.wayapos.data.remote.model.billpayment


import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class CableTvBouquet(
    @SerialName("availablePricingOptions")
    val availablePricingOptions: List<AvailablePricingOption> = emptyList(),
    @SerialName("code")
    val code: String?,
    @SerialName("description")
    val description: String?,
    @SerialName("name")
    val name: String?
)