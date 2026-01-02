package com.nexgo.wayapos.data.remote.model.billpayment

import kotlinx.serialization.Serializable

@Serializable
data class EpinPurchaseRequest(
    val userId: String,
    val accountNumber: String,
    val reference: String,
    val serviceType: String,
    val pinCode: String,
    val numberOfPins: Int,
    val amount: String,
    val customerName: String,
    val customerEmail: String,
    val terminalId: String,
    val agentId: String
)
