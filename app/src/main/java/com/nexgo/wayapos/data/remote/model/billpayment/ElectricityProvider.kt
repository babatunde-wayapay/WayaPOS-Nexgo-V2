package com.nexgo.wayapos.data.remote.model.billpayment


import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class ElectricityProvider(
    @SerialName("name")
    val name: String?,
    @SerialName("shortname")
    val shortname: String?,
    @SerialName("biller_id")
    val billerId: Int?,
    @SerialName("product_id")
    val productId: Int,
    @SerialName("service_type")
    val serviceType: String? = null
)