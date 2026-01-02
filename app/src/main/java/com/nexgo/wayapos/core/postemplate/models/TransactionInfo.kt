package com.nexgo.wayapos.core.postemplate.models

import kotlinx.serialization.Serializable
import timber.log.Timber
import java.text.SimpleDateFormat
import java.util.Locale
import kotlin.math.pow

@Serializable
data class TransactionInfo(
    var amount: Double,
    val paymentMethod: String = "CARD",
    var cashbackAmount: Double = 0.0,
    var transactionType: TransactionType,
    var accountType: AccountType = AccountType.DEFAULT,
    var rrn: String,
    val stan: String,
    val dateTime: String,
    val terminalTransactionDateTime: String,
    val terminalInfo: TerminalInfo,
    var cardInfo: CardInfo? = null,
    var isFallback: Boolean = false,
    var processingCode: String? = null,
    var responseInfo: TransactionResponseInfo? = TransactionResponseInfo(),
    var transactionState: TxState = TxState.NORMAL,
    var isTransactionNotified: Boolean = false,
    val appVersion: String,
    var requestTime: Long = 0,
    var responseTime: Long = 0,
) {
    val isTransactionApproved get() = responseInfo?.isApproved ?: false
    val transactionDate get() = dateTime.take(8)
    val transTimeHHmmss get() = dateTime.takeLast(6)
    val transDateDDMM get() = dateTime.take(4)
    val transactionTime: String
        get() {
            val date = SimpleDateFormat("yyyyMMddhhmmss", Locale.getDefault()).parse(dateTime)
            return SimpleDateFormat(
                "hhmm",
                Locale.getDefault()
            ).format(date)
        }
    val transHistoryTime: String
        get() {
            val time = SimpleDateFormat("yyyyMMddHHmmss", Locale.getDefault()).parse(dateTime)
            return SimpleDateFormat(
                "hh:mmaa",
                Locale.getDefault()
            ).format(time)
        }
    val fullDate: String
        get() {
            val completeDate = SimpleDateFormat("yyyyMMddhhmmss", Locale.getDefault()).parse(dateTime)
            return SimpleDateFormat(
                "E, dd MMM, yyyy",
                Locale.getDefault()
            ).format(completeDate)
        }
    val receiptDateTime: String
        get() {
            return try {
                val time = SimpleDateFormat(
                    "yyyyMMddHHmmss",
                    Locale.getDefault()
                ).parse(terminalTransactionDateTime)
                return SimpleDateFormat(
                    "dd/MM/yyyy HH:mm:ss",
                    Locale.getDefault()
                ).format(
                    time
                )
            } catch (e: Exception) {
                Timber.e(e)
                ""
            }
        }
    val receiptDate: String
        get() {
            val date = SimpleDateFormat("yyyyMMddHHmmss", Locale.getDefault()).parse(dateTime)
            return SimpleDateFormat(
                "dd/MM/yyyy",
                Locale.getDefault()
            ).format(date)
        }
    val echoDataDateTime: String
        get() {
            val date = SimpleDateFormat("yyyyMMddHHmmss", Locale.getDefault()).parse(dateTime)
            return SimpleDateFormat(
                "yy-MM-dd HH:mm:ss",
                Locale.getDefault()
            ).format(date)
        }

    fun isoAmount(minUnit: Int = 2): String {
        return "${amount * 10.0.pow(minUnit)}".substringBefore('.').padStart(12, '0')
    }

    val formattedAmount: String get() = String.format("%,.2f", amount)
    val formattedCashbackAmount: String get() = String.format("%,.2f", cashbackAmount)
    val formattedTotalAmount: String get() = String.format("%,.2f", amount + cashbackAmount)
    val processingCodeFromInfo: String get() = transactionType.codeAsString.plus(accountType.codeAsString).plus("00")
    fun getDateTime(format: String = "yyy-MM-dd HH:mm:ss"): String {
        val time = SimpleDateFormat(
            "yyyyMMddHHmmss",
            Locale.getDefault()
        ).parse(terminalTransactionDateTime)
        return SimpleDateFormat(format, Locale.getDefault()).format(time)
    }
}