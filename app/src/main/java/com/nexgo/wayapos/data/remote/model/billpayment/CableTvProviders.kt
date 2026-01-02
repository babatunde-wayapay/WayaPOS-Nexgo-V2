package com.nexgo.wayapos.data.remote.model.billpayment


import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class CableTvProviders(
    @SerialName("providers")
    val providers: List<CableTvProvider?>?
)