package com.nexgo.wayapos.presentation.eod.model

data class FundTransferDetails(
    val amount: String,
    val responseCode: String,
    val responseMessage: String,
    val dateTime: String,
    val accountName : String,
    val receiverAccountNumber: String,
    val receiverBank: String,
    val narration: String,
    val reference: String,
    val sessionID: String = ""
)
