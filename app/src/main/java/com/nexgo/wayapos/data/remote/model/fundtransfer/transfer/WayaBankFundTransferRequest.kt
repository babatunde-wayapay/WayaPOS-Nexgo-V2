package com.nexgo.wayapos.data.remote.model.fundtransfer.transfer

import kotlinx.serialization.Serializable

@Serializable
data class WayaBankFundTransferRequest(
    val amount: String,
    val fromAccountNumber: String,
    val toAccountNumber: String,
    val toAccountName: String,
    val narration: String,
    val userId: String,
    val reference: String,
    val terminalId: String,
    val agentId: String
)
