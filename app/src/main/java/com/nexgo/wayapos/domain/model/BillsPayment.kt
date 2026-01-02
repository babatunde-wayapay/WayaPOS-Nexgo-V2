package com.nexgo.wayapos.domain.model

import com.nexgo.wayapos.data.remote.model.billpayment.responses.Pin
import java.util.Date

data class BillsPayment(
    val amount: String,
    val paymentChannelKey: String,
    val customerName: String,
    val customerPhone: String,
    val customerEmail: String = "",
    val serviceProvider: String,
    val serviceType: String,
    val reference: String,
    val date: Date,
    val dateTime: String,
    val isSuccessful: Boolean,
    val responseMessage: String,
    val responseCode: String,
    val terminalId: String,
    val merchantId: String,
    val status: String,
    val customerId: String = "",
    val agentId: String = "",
    val appVersion: String,
    val airtimeInfoData: AirtimeInfoData? = null,
    val electricityInfoData: ElectricityInfoData? = null,
    val cableTvInfoData: CableTvInfoData? = null,
    val dataInfo: DataPlaInfoData? = null,
    val bettingInfo: BettingInfoData? = null,
    val ePinInfo: EPinInfoData? = null,
)


data class AirtimeInfoData(
    val phoneNumber: String,
    val network: String,
    val customerName: String,
    val customerEmail: String
)


data class ElectricityInfoData(
    val provider: String,
    val meterNumber: String,
    val address: String,
    val tokenAmount: String,
    val amountOfPower: String,
    val tokenValue: String,
    val customerName: String,
    val customerEmail: String
)

data class DataPlaInfoData(
    val provider: String,
    val dataPlan: String,
    val phoneNumber: String,
    val amount: String,
    val customerName: String,
)

data class CableTvInfoData(
    val provider: String,
    val bouquet: String,
    val totalAmount: String,
    val priceOption: String,
    val accountName: String,
    val smartCardNumber: String,
    val customerEmail: String
)

data class BettingInfoData(
    val provider: String,
    val amount: String,
    val accountName: String,
    val accountNumber: String,
    val customerEmail: String,
)

data class EPinInfoData(
    val provider: String,
    val bundle: String,
    val amount: String,
    val customerName: String,
    val customerEmail: String,
    val pinList: List<Pin>,
    val pinDataList: String,
)
