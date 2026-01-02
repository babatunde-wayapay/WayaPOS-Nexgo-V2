package com.nexgo.wayapos.data.remote.model.fundtransfer.transfer


import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class InterBankNameEnquiry(
    @SerialName("accountNumber")
    val accountNumber: String? = null,
    @SerialName("institutionCode")
    val institutionCode: String? = null,
    @SerialName("name")
    val name: String? = null,
    @SerialName("successful")
    val successful: Boolean? = null,
    @SerialName("responseMessage")
    val responseMessage: String? = null,
)