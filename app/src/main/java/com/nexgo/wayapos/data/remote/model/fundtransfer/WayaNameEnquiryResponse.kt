package com.nexgo.wayapos.data.remote.model.fundtransfer


import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class WayaNameEnquiryResponse(
    @SerialName("accountName")
    val accountName: String?,
    @SerialName("accountNumber")
    val accountNumber: String?,
    @SerialName("accountStatus")
    val accountStatus: String?,
    @SerialName("accountType")
    val accountType: String?,
    @SerialName("message")
    val message: String?,
    @SerialName("successful")
    val successful: Boolean?
)