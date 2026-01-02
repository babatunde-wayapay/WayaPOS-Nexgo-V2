package com.nexgo.wayapos.data.remote.model.billpayment


import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class EPinBundle(
    @SerialName("amount")
    val amount: Int?,
    @SerialName("available")
    val available: Int?,
    @SerialName("description")
    val description: String?
)