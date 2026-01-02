package com.nexgo.wayapos.data.remote.model.fundtransfer.transfer

import kotlinx.serialization.Serializable

@Serializable
data class InterBankFundTransferRequest(
    val amount: String,
    val payerAccountNumber: String,
    val payer: String,
    val receiverBankCode: String,
    val receiverAccountNumber: String,
    val receiverName: String,
    val receiverPhoneNumber: String,
    val receiverAccountType: String = "",
    val receiverKyc: String = "",
    val receiverBvn: String = "",
    val narration: String,
    val userId: String,
    val reference: String,
    val terminalId: String,
    val agentId: String
)
