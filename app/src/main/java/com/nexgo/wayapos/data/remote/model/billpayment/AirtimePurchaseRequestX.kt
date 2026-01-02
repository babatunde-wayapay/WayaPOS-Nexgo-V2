package com.nexgo.wayapos.data.remote.model.billpayment


import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class AirtimePurchaseRequestX(
    @SerialName("accountNumber")
    val accountNumber: String?,
    @SerialName("agentId")
    val agentId: String?,
    @SerialName("amount")
    val amount: String?,
    @SerialName("customerEmail")
    val customerEmail: String?,
    @SerialName("customerName")
    val customerName: String?,
    @SerialName("phone")
    val phone: String?,
    @SerialName("reference")
    val reference: String?,
    @SerialName("serviceType")
    val serviceType: String?,
    @SerialName("terminalId")
    val terminalId: String?,
    @SerialName("userId")
    val userId: String?
)