package com.nexgo.wayapos.data.remote.model.billpayment

import kotlinx.serialization.Serializable

@Serializable
data class CablePurchaseRequest(
    val userId: String,
    val accountNumber: String,
    val reference: String,
    val serviceType: String,
    val smartcardNumber: String,
    val totalAmount: Double,
    val monthsPaidFor: String,
    val productCode: String,
    val customerName: String,
    val customerEmail: String,
    val terminalId: String,
    val agentId: String
)
