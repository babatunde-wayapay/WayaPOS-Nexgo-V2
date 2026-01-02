package com.nexgo.wayapos.data.remote.model.fundtransfer.transfer


import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class InterBankTransferFundResponse(
    @SerialName("IsSuccessFul")
    val isSuccessFul: Boolean?,
    @SerialName("Reference")
    val reference: String?,
    @SerialName("RequestStatus")
    val requestStatus: Boolean?,
    @SerialName("ResponseCode")
    val responseCode: String?,
    @SerialName("ResponseMessage")
    val responseMessage: String?,
    @SerialName("SessionID")
    val sessionID: String?,
    @SerialName("Status")
    val status: String?,
    @SerialName("StatusDescription")
    val statusDescription: String?,
    @SerialName("UniqueIdentifier")
    val uniqueIdentifier: String?
)