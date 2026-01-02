package com.nexgo.wayapos.data.local.entity

import com.nexgo.wayapos.data.models.TransactionStatus
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/**
 * At the time of writing this code, this is an exact replica of the [NonCardTransactionEntity],
 * */
@Serializable
data class GenericTransaction(
    @SerialName("id") val id: Long = 0,
    /**
     * We use Money class to represent amount and currency. It's very useful for calculations and conversions
     */
    @SerialName("amount") val amount: Double,
    /**
     * Use to identify the transaction. Different channels can have different ways of representing  a transaction reference.
     */
    @SerialName("reference") val reference: String,
    /**
     * Date of the transaction. Format yyyy-MM-dd HH:mm:ss format
     */
    @SerialName("date") val date: String,

    @SerialName("transactionStatus") val transactionStatus: TransactionStatus,
    /**
     * Use to identify the PaymentOption through which this transaction was initiated. Currently, It could be InstantTransfer, NQR, etc.
     * This would be used to determine which module that would handle the interpretation of this transaction
     */
    @SerialName("paymentChannelKey") val paymentChannelKey: String,
    /**
     * Holds other transaction details relevant to this transaction and payment channel
     */
    @SerialName("transactionData") val transactionData: Map<String, String>,

    // These merchant and terminal information is used for receipt reprint and such like
    @SerialName("terminalId") val terminalId: String?,
    @SerialName("merchantId") val merchantId: String?,
    @SerialName("merchantName") val merchantName: String?,
    @SerialName("merchantLocation") val merchantLocation: String?,
    @SerialName("appVersion") val appVersion: String?,
    @SerialName("printStatus") val printStatus:Boolean? = false,
)
