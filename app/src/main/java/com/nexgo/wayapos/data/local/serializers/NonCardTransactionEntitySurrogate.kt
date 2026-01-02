package com.nexgo.wayapos.data.local.serializers

import android.annotation.SuppressLint
import com.nexgo.wayapos.data.models.TransactionStatus
import kotlinx.serialization.Serializable

@SuppressLint("UnsafeOptInUsageError")
@Serializable
data class NonCardTransactionEntitySurrogate(
    val id: Long = 0,
    val amount: Double,
    val currency: String,
    val reference: String,
    val date: Long,
    val transactionStatus: TransactionStatus,
    val paymentChannelKey: String,
    val transactionData: Map<String, String>,
    val terminalId: String?,
    val merchantId: String?,
    val merchantName: String?,
    val merchantLocation: String?,
    val appVersion: String?,
    val printStatus: Boolean?,
    val requestTime: Long = 0,
    val responseTime: Long = 0
)