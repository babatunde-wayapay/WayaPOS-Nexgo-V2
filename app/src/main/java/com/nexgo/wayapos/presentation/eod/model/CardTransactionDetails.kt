package com.nexgo.wayapos.presentation.eod.model

data class CardTransactionDetails(
    val amount: String,
    val responseCode: String,
    val responseMessage: String,
    val dateTime: String,
    val cardHolder: String,
    val cardType: String,
    val pan: String,
    val cardExpiry: String,
    val aid: String,
    val stan: String,
    val rrn: String
)
