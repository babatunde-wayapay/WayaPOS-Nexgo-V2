package com.nexgo.wayapos.data.remote.model.billpayment


import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class AirtimeProvider(
    @SerialName("name")
    val name: String?,
    @SerialName("plans")
    val plans: List<String?>?,
    @SerialName("service_type")
    val serviceType: String?,
    @SerialName("shortname")
    val shortname: String?
)