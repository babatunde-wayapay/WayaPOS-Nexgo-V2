package com.nexgo.wayapos.data.remote.model.billpayment

import kotlinx.serialization.Serializable

@Serializable
data class DataPurchaseRequest(
    val userId: String,
    val accountNumber: String,
    val reference: String,
    val serviceType: String,
    val dataCode: String,
    val amount: Double,
    val phone: String,
    val customerName: String,
    val customerEmail: String,
    val terminalId: String,
    val agentId: String
)
