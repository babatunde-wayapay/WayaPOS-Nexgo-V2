package com.nexgo.wayapos.data.local.entity

import androidx.annotation.Keep
import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey
import com.nexgo.wayapos.data.local.serializers.NonCardTransactionEntitySerializer
import com.nexgo.wayapos.data.models.TransactionStatus
import kotlinx.serialization.Serializable
import org.joda.money.Money
import java.util.Date

@Keep
@Entity(tableName = "non_card_transactions" ,indices = [Index(value = ["reference"], unique = true)])
@Serializable(with = NonCardTransactionEntitySerializer::class)
data class NonCardTransactionEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    /**
     * We use Money class to represent amount and currency. It's very useful for calculations and conversions
     */
    val amount: Money,
    /**
     * Use to identify the transaction. Different channels can have different ways of representing  a transaction reference.
     */
    val reference: String,
    /**
     * Date of the transaction.
     */
    val date: Date,

    val transactionStatus: TransactionStatus,
    /**
     * Use to identify the PaymentOption through which this transaction was initiated. Currently, It could be Fund Transfer, Pay with
     * Transfer
     * Bill Payment, etc.
     * This would be used to determine which module that would handle the interpretation of this transaction
     */
    val paymentChannelKey: String,
    /**
     * Holds other transaction details relevant to this transaction and payment channel
     */
    val transactionData: Map<String, String>,

    // These merchant and terminal information is used for receipt reprint and such like
    val terminalId: String?,
    val merchantId: String?,
    val merchantName: String?,
    val merchantLocation: String?,
    val appVersion: String?,
    val printStatus:Boolean? = false,
) {
    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (javaClass != other?.javaClass) return false

        other as NonCardTransactionEntity

        if (reference != other.reference) return false
        if (paymentChannelKey != other.paymentChannelKey) return false
        if (terminalId != other.terminalId) return false

        return true
    }

    override fun hashCode(): Int {
        var result = reference.hashCode()
        result = 31 * result + paymentChannelKey.hashCode()
        result = 31 * result + (terminalId?.hashCode() ?: 0)
        return result
    }
}