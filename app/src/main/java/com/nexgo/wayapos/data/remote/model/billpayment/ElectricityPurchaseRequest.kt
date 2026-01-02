package com.nexgo.wayapos.data.remote.model.billpayment

import kotlinx.serialization.Serializable

@Serializable
data class ElectricityPurchaseRequest(
    val userId: String,
    val accountNumber: String,
    val reference: String,
    val serviceType: String,
    val meterNumber: String,
    val amount: String,
    val phone: String,
    val customerName: String,
    val customerEmail: String,
    val terminalId: String,
    val agentId: String
)
