package com.nexgo.wayapos.data.remote.model.billpayment


import com.nexgo.wayapos.data.remote.api.FlexibleDatacodeSerializer
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class DataBundle(
    @SerialName("allowance")
    val allowance: String?,
    @Serializable(with = FlexibleDatacodeSerializer::class)
    val datacode: String,
    @SerialName("name")
    val name: String?,
    @SerialName("price")
    val price: Double?,
    @SerialName("validity")
    val validity: String?
)