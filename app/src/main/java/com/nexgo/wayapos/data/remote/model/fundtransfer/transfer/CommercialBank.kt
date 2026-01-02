package com.nexgo.wayapos.data.remote.model.fundtransfer.transfer


import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class CommercialBank(
    @SerialName("Code")
    val code: String?,
    @SerialName("ID")
    val iD: String?,
    @SerialName("Name")
    val name: String?,
    @SerialName("RequestStatus")
    val requestStatus: Boolean?,
    @SerialName("ResponseStatus")
    val responseStatus: String?,
    @SerialName("Status")
    val status: Boolean?
)