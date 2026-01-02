package com.nexgo.wayapos.presentation.eod.model

import com.nexgo.wayapos.data.remote.model.billpayment.responses.Pin


data class AirtimeDetails(
    val amount: String,
    val network: String,
    val phoneNumber: String,
    val customerName: String,
    val dateTime: String,
    val reference: String,
    val status: String,
)

data class DataBillDetails(
    val amount: String,
    val provider: String,
    val dataPlan: String,
    val phoneNumber: String,
    val customerName: String,
    val dateTime: String,
    val status: String,
    val reference: String
)

data class ElectricityDetails(
    val amount: String,
    val provider: String,
    val tokenAmount: String,
    val phoneNumber: String,
    val meterNumber: String,
    val address: String,
    val powerUnits: String,
    val tokenCode: String,
    val name: String,
    val email: String,
    val dateTime: String,
    val status: String,
    val reference: String
)

data class CableTvDetails(
    val amount: String,
    val provider: String,
    val bouquet: String,
    val totalAmount: String,
    val priceOption: String,
    val accountName: String,
    val accountNumber: String,
    val email: String,
    val dateTime: String,
    val status: String,
    val reference: String
)

data class BettingDetails(
    val amount: String,
    val provider: String,
    val accountName: String,
    val accountNumber: String,
    val email: String,
    val status: String,
    val dateTime: String,
    val reference: String
)

data class EpinDetails(
    val amount: String,
    val provider: String,
    val bundle: String,
    val accountName: String,
    val accountNumber: String,
    val email: String,
    val reference: String,
    val dateTime: String,
    val status: String,
    val pinData: List<Pin>
)