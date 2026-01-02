package com.nexgo.wayapos.domain.model

import java.util.Date

data class FundTransfer(
    val amount: String,
    val toAccount: String,
    val accountName : String,
    val narration: String,
    val reference: String,
    val agentId: String,
    val isSuccessful: Boolean,
    val responseMessage: String,
    val responseCode: String,
    val date: Date,
    val dateTime: String,
    val paymentChannelKey: String,
    val terminalId: String,
    val merchantId: String,
    val merchantName: String,
    val merchantLocation: String,
    val appVersion: String,
    val receiverBank: String,
    val receiverBankCode: String = "",
    val sessionID: String = ""
)
