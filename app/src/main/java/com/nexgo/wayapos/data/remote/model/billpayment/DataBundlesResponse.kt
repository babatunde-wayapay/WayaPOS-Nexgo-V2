package com.nexgo.wayapos.data.remote.model.billpayment


import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class DataBundlesResponse(
    @SerialName("code")
    val code: String?,
    @SerialName("data")
    val dataBundles: List<DataBundle?>?,
    @SerialName("message")
    val message: String?,
    @SerialName("status")
    val status: String?
)