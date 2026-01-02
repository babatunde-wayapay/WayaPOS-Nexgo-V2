package com.nexgo.wayapos.data.remote.model.billpayment


import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class EPinProvider(
    @SerialName("name")
    val name: String?,
    @SerialName("service_type")
    val serviceType: String?
)