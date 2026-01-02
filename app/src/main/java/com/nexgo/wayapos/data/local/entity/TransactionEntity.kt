package com.nexgo.wayapos.data.local.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey
import com.nexgo.wayapos.BuildConfig
import com.nexgo.wayapos.core.postemplate.models.CardSlotType
import com.nexgo.wayapos.core.postemplate.models.TransactionType


@Entity(tableName = "transactions")
data class TransactionEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val amount: Double,
    val cashbackAmount: Double,
    val transactionType: TransactionType,
    val rrn: String,
    val stan: String,
    val dateTime: String,
    val terminalId: String,
    val merchantId: String,
    val merchantNameAndLocation: String,
    val terminalTransactionDateTime: String,
    val mcc: String,
    val currencyCode: String,
    val countryCode: String,
    val panEntryMode: String,
    val pinEntryCapability: String,
    val posPinCaptureCode: String,
    val posConditionCode: String,
    val pan: String,
    val expiry: String,
    val track2: String,
    val aid: String = "",
    val cardHolderName: String,
    val sequenceNumber: String,
    val iccData: String,
    val cardSlotType: CardSlotType?,
    val pinData: String? = null,
    val isFallback: Boolean = false,
    val responseCode: String,
    val authCode: String,
    val processingCode: String,
    val transactionState: String,
    val isTransactionNotified: Boolean = false,
    val appVersion: String = BuildConfig.VERSION_NAME,
    val isApproved: Boolean,
    @ColumnInfo(defaultValue = "{}")
    val extraData: String,
)