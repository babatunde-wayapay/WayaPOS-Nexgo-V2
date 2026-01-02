package com.nexgo.wayapos.data.remote.model.fundtransfer.transfer


import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class WayaBankTransferFundResponse(
    @SerialName("IsSuccessful")
    val isSuccessful: Boolean?,
    @SerialName("Reference")
    val reference: String?,
    @SerialName("ResponseCode")
    val responseCode: String?,
    @SerialName("ResponseMessage")
    val responseMessage: String?
)