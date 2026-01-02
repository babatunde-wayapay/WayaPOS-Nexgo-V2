package com.nexgo.wayapos.data.remote.model.fundtransfer.transfer

import kotlinx.serialization.Serializable

@Serializable
data class FundTransferCompleteRequest(
    val transactionId: String,
    val otp: String,
    val userId: String
)
