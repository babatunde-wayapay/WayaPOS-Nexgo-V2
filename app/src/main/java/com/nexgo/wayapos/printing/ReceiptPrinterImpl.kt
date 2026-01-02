package com.nexgo.wayapos.printing

import android.content.Context
import android.graphics.BitmapFactory
import android.os.Bundle
import android.os.Environment
import android.os.RemoteException
import android.view.Gravity
import com.nexgo.wayapos.R
import com.nexgo.wayapos.core.postemplate.models.TransactionInfo
import com.nexgo.wayapos.data.EXTERNAL_DATE_FORMATTER
import com.nexgo.wayapos.data.local.SessionManager
import com.nexgo.wayapos.data.local.entity.GenericTransaction
import com.nexgo.wayapos.data.models.TransactionStatus
import com.nexgo.wayapos.data.remote.model.billpayment.responses.Pin
import com.nexgo.wayapos.domain.model.BillsPayment
import com.nexgo.wayapos.domain.model.FundTransfer
import com.nexgo.wayapos.presentation.eod.section.formatAmount


import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.serialization.json.Json
import timber.log.Timber
import java.io.File
import java.util.Date
import javax.inject.Inject
import kotlin.coroutines.resume
import kotlin.text.get
import kotlin.text.take
import kotlin.text.takeLast

@OptIn(ExperimentalCoroutinesApi::class)
class ReceiptPrinterImpl @Inject constructor(
    @ApplicationContext private val context: Context,
    private val sessionManager: SessionManager,
    private val json: Json,
): ReceiptPrinter {
    private val mFontPath = Environment.getExternalStorageDirectory().toString() + File.separator + "times.ttf"

    @OptIn(ExperimentalCoroutinesApi::class)
    override suspend fun printTransactionReceipt(
        transactionInfo: TransactionInfo,
        receiptCopy: ReceiptCopy
    ): Result<Boolean> {
        try {
           return Result.success(true)
        } catch (e: Exception) {
            Timber.e(e)
            return Result.failure(Throwable(""))
        }
    }

    override suspend fun reprintTransactionReceipt(transaction: GenericTransaction): Result<Boolean> {
        return when( transaction.paymentChannelKey) {
            "Card" -> {
                try {
                    return suspendCancellableCoroutine { continuation ->

                    }
                }
                catch (e: Exception) {
                    Timber.e(e)
                    Result.failure(Throwable(""))
                }
            }
            "FUND_TRANSFER" -> {
                try {
                    return suspendCancellableCoroutine { continuation ->

                    }
                }
                catch (e: Exception) {
                    Timber.e(e)
                    Result.failure(Throwable(""))
                }
            }
            "BILLS_PAYMENT" -> {
                try {
                    return suspendCancellableCoroutine { continuation ->

                    }
                }
                catch (e: Exception) {
                    Timber.e(e)
                    Result.failure(Throwable(""))
                }
            }
            else -> {
                Result.success(true)
            }
        }
    }

    override suspend fun printEndOfDayReceipt(transactions: List<GenericTransaction>): Result<Boolean> {
       return  try {
            suspendCancellableCoroutine { continuation ->

            }
        } catch (e: Exception) {
           Timber.e(e)
           Result.failure(Throwable(""))
       }
    }

    override suspend fun printFundTransferReceipt(
        fundTransfer: FundTransfer,
        receiptCopy: ReceiptCopy
    ): Result<Boolean> {
        try {
            val defaultLogo by lazy { BitmapFactory.decodeResource(context.resources, R.drawable.waya) }
            return suspendCancellableCoroutine { continuation ->

            }
        } catch (e: Exception) {
            Timber.e(e)
            return Result.failure(Throwable(""))
        }
    }

    override suspend fun printBillsPaymentReceipt(
        billsPayment: BillsPayment,
        receiptCopy: ReceiptCopy
    ): Result<Boolean> {
        try {
            val defaultLogo by lazy { BitmapFactory.decodeResource(context.resources, R.drawable.waya) }
            return suspendCancellableCoroutine { continuation ->

            }
        } catch (e: Exception) {
            Timber.e(e)
            return Result.failure(Throwable(""))
        }
    }

//    private fun handleCardTransactionReprint(genericTransaction: GenericTransaction) {
//        val defaultLogo by lazy { BitmapFactory.decodeResource(context.resources, R.drawable.waya) }
//
//        val fontSize = FontFamily.MIDDLE
//
//        val transactionType = genericTransaction.transactionData["transactionType"]
//        val terminalId = genericTransaction.terminalId
//        val merchantId = genericTransaction.merchantId
//        val date = genericTransaction.date
//        val cardType = genericTransaction.transactionData["appLabel"]
//        val isPinOnline = genericTransaction.transactionData["isOnline"] == "1"
//        val pan = genericTransaction.transactionData["pan"]
//        val cardHolderName = genericTransaction.transactionData["cardholdername"]
//        val cardExpiryDate = genericTransaction.transactionData["cardExpireDate"]
//        val isApproved = genericTransaction.transactionData["is_approved"] == "1"
//        val responseCode = genericTransaction.transactionData["respcode"]
//        val authCode = genericTransaction.transactionData["authcode"]?.ifEmpty { null }
//        val amount =  genericTransaction.amount
//        val rrn = genericTransaction.reference
//        val stan = genericTransaction.transactionData["stan"]
//
//
//
//        val logoEntity = MulPrintStrEntity(transactionType, fontSize)
//        logoEntity.bitmap = defaultLogo
//        logoEntity.marginX = 50
//        logoEntity.gravity = Gravity.CENTER
//        logoEntity.isUnderline = true
//        logoEntity.yspace = 30
//
//        printerList.add(logoEntity)
//        printerList.add(MulPrintStrEntity("DUPLICATE COPY", fontSize).setGravity(Gravity.CENTER))
//
//        printerList.add(MulPrintStrEntity("WAYAPOS", fontSize).setGravity(Gravity.CENTER))
//        printerList.add(MulPrintStrEntity("---X---X---X---X---X--X--X--X--X--X", fontSize))
//        printerList.add(
//            MulPrintStrEntity(
//                PrinterUtil.makeLineText(
//                    PrinterUtil.TextItem("Terminal ID:").setFont(fontSize),
//                    PrinterUtil.TextItem(terminalId).setFont(fontSize).setPaddingAlign(Gravity.RIGHT)
//                ), fontSize
//            )
//        )
//        printerList.add(
//            MulPrintStrEntity(
//                PrinterUtil.makeLineText(
//                    PrinterUtil.TextItem("Merchant ID:").setFont(fontSize),
//                    PrinterUtil.TextItem(merchantId).setFont(fontSize).setPaddingAlign(Gravity.RIGHT)
//                ), fontSize
//            )
//        )
//
//        printerList.add(
//            MulPrintStrEntity(
//                PrinterUtil.makeLineText(
//                    PrinterUtil.TextItem("DATE:").setFont(fontSize),
//                    PrinterUtil.TextItem(date.take(10)).setFont(fontSize).setPaddingAlign(Gravity.RIGHT)
//                ), fontSize
//            )
//        )
//
//        printerList.add(
//            MulPrintStrEntity(
//                PrinterUtil.makeLineText(
//                    PrinterUtil.TextItem("TIME:").setFont(fontSize),
//                    PrinterUtil.TextItem(date.takeLast(9)).setFont(fontSize).setPaddingAlign(Gravity.RIGHT)
//                ), fontSize
//            )
//        )
//
//        printerList.add(
//            MulPrintStrEntity(
//                PrinterUtil.makeLineText(
//                    PrinterUtil.TextItem("CARD:").setFont(fontSize),
//                    PrinterUtil.TextItem(cardType).setFont(fontSize).setPaddingAlign(Gravity.RIGHT)
//                ), fontSize
//            )
//        )
//        printerList.add(
//            MulPrintStrEntity(
//                PrinterUtil.makeLineText(
//                    PrinterUtil.TextItem("PAN:").setFont(fontSize),
//                    PrinterUtil.TextItem(pan).setFont(fontSize).setPaddingAlign(Gravity.RIGHT)
//                ), fontSize
//            )
//        )
//        printerList.add(
//            MulPrintStrEntity(
//                PrinterUtil.makeLineText(
//                    PrinterUtil.TextItem("EXPIRY DATE:").setFont(fontSize),
//                    PrinterUtil.TextItem(cardExpiryDate).setFont(fontSize).setPaddingAlign(Gravity.RIGHT)
//                ), fontSize
//            )
//        )
//
//        printerList.add(
//            MulPrintStrEntity(
//                PrinterUtil.makeLineText(
//                    PrinterUtil.TextItem("NAME:").setFont(fontSize),
//                    PrinterUtil.TextItem(cardHolderName).setFont(fontSize).setPaddingAlign(Gravity.RIGHT)
//                ), fontSize
//            )
//        )
//
//
//        printerList.add(MulPrintStrEntity(if (isPinOnline) "Online CVM" else "PIN Verified", fontSize).setGravity(Gravity.LEFT))
//
//
//        printerList.add(MulPrintStrEntity("-------------------------------------------", fontSize))
//
//        printerList.add(
//            MulPrintStrEntity(
//                if (isApproved) "TRANSACTION APPROVED" else "TRANSACTION DECLINED",
//                fontSize
//            ).setGravity(
//                Gravity.CENTER
//            )
//        )
//        printerList.add(MulPrintStrEntity("-------------------------------------------", fontSize))
//
//        printerList.add(
//            MulPrintStrEntity(
//                PrinterUtil.makeLineText(
//                    PrinterUtil.TextItem("RESPONSE CODE:").setFont(fontSize),
//                    PrinterUtil.TextItem(responseCode).setFont(fontSize).setPaddingAlign(Gravity.RIGHT)
//                ), fontSize
//            )
//        )
//
//        authCode?.takeIf { it.isNotBlank() }?.let {
//            printerList.add(
//                MulPrintStrEntity(
//                    PrinterUtil.makeLineText(
//                        PrinterUtil.TextItem("AUTH CODE:").setFont(fontSize),
//                        PrinterUtil.TextItem(authCode).setFont(fontSize).setPaddingAlign(Gravity.RIGHT)
//                    ), fontSize
//                )
//            )
//        }
//
//        printerList.add(
//            MulPrintStrEntity(
//                PrinterUtil.makeLineText(
//                    PrinterUtil.TextItem("RRN:").setFont(fontSize),
//                    PrinterUtil.TextItem(rrn).setFont(fontSize).setPaddingAlign(Gravity.RIGHT)
//                ), fontSize
//            )
//        )
//
//        printerList.add(
//            MulPrintStrEntity(
//                PrinterUtil.makeLineText(
//                    PrinterUtil.TextItem("STAN:").setFont(fontSize),
//                    PrinterUtil.TextItem(stan).setFont(fontSize).setPaddingAlign(Gravity.RIGHT)
//                ), fontSize
//            )
//        )
//
//        printerList.add(MulPrintStrEntity("-------------------------------------------", fontSize))
//
//        printerList.add(
//            MulPrintStrEntity(
//                PrinterUtil.makeLineText(
//                    PrinterUtil.TextItem("AMOUNT:").setFont(fontSize),
//                    PrinterUtil.TextItem("N ${AmountFormatter.roundOff(amount)}").setFont(fontSize).setPaddingAlign(Gravity
//                        .RIGHT)
//                ), fontSize
//            )
//        )
//        printerList.add(MulPrintStrEntity("-------------------------------------------", fontSize))
//        printerList.add(MulPrintStrEntity("THANKS FOR COMING", fontSize).setGravity(Gravity.CENTER))
//        printerList.add(MulPrintStrEntity("POWERED BY WAYAPOS", fontSize).setGravity(Gravity.CENTER))
//        printerList.add(MulPrintStrEntity("-------------------------------------------", fontSize))
//        printerList.add(MulPrintStrEntity("\n", fontSize))
//    }

    private fun handleFundTransferReprint(genericTransaction: GenericTransaction) {
        val defaultLogo by lazy { BitmapFactory.decodeResource(context.resources, R.drawable.waya) }



        val amount = formatAmount(genericTransaction.amount) ?: "0.00"
        val responseCode = genericTransaction.transactionData["respcode"] ?: ""
        val responseMessage = genericTransaction.transactionStatus.name
        val date = genericTransaction.transactionData["date"] ?: ""
        val accountName = genericTransaction.transactionData["accountName"] ?: ""
        val receiverAccountNumber = genericTransaction.transactionData["toAccount"] ?: ""
        val receiverBank = genericTransaction.transactionData["receiverBank"] ?: ""
        val narration = genericTransaction.transactionData["narration"] ?: ""
        val reference = genericTransaction.transactionData["reference"] ?: ""

        val terminalId = sessionManager.getTerminalID()
        val merchantId = sessionManager.getTerminalID()



    }

    private fun handleBillPaymentReprint(genericTransaction: GenericTransaction) {
        val defaultLogo by lazy { BitmapFactory.decodeResource(context.resources, R.drawable.waya) }


        val amount = formatAmount(genericTransaction.amount) ?: "0.00"
        val responseCode = genericTransaction.transactionData["respcode"] ?: ""
        val responseMessage = genericTransaction.transactionStatus.name
        val date = genericTransaction.transactionData["date"] ?: ""
        val accountName = genericTransaction.transactionData["accountName"] ?: ""
        val receiverAccountNumber = genericTransaction.transactionData["toAccount"] ?: ""
        val receiverBank = genericTransaction.transactionData["receiverBank"] ?: ""
        val narration = genericTransaction.transactionData["narration"] ?: ""
        val reference = genericTransaction.transactionData["reference"] ?: ""

        val transactionType = genericTransaction.transactionData["transactionType"] ?: ""

        val accountNumber = genericTransaction.transactionData["accountNumber"] ?: ""

        val network = genericTransaction.transactionData["provider"] ?: ""
        val phoneNumber = genericTransaction.transactionData["customerPhoneNumber"] ?: ""
        val customerName = genericTransaction.transactionData["name"] ?: ""
        val status = genericTransaction.transactionStatus.name

        val provider = genericTransaction.transactionData["provider"] ?: ""
        val dataPlan = genericTransaction.transactionData["dataPlan"] ?: ""

        val tokenAmount = genericTransaction.transactionData["tokenAmount"] ?: ""
        val meterNumber = genericTransaction.transactionData["meterNumber"] ?: ""
        val address = genericTransaction.transactionData["address"] ?: ""
        val powerUnits = genericTransaction.transactionData["powerUnits"] ?: ""
        val tokenCode = genericTransaction.transactionData["tokenCode"] ?: ""
        val name = genericTransaction.transactionData["name"] ?: ""
        val email = genericTransaction.transactionData["email"] ?: ""

        val bouquet = genericTransaction.transactionData["bouquet"] ?: ""
        val totalAmount = genericTransaction.transactionData["totalAmount"] ?: ""
        val priceOption = genericTransaction.transactionData["priceOption"] ?: ""
        val smartCardNumber = genericTransaction.transactionData["smartCardNumber"] ?: ""

        val bundle = genericTransaction.transactionData["bundle"] ?: ""

        val pinDataList = genericTransaction.transactionData["pinDataList"] ?: ""

        val isSuccessful = status == TransactionStatus.Approved.name


        val terminalId = sessionManager.getTerminalID()
        val merchantId = sessionManager.getTerminalID()



        when(transactionType) {
            "airtime" -> {


            }
            "data" -> {


            }
            "electricity" -> {

            }
            "cable" -> {

            }
            "betting" -> {


            }
            "epin" -> {


                if (pinDataList.isNotEmpty()) {
                    val pinData = json.decodeFromString<List<Pin>>(genericTransaction.transactionData["pinDataList"] ?: "")
                    pinData.forEach { pin ->

                    }
                }
            }
        }

    }

    private fun handleEndOfDayReceipt(transactions: List<GenericTransaction>) {
        val defaultLogo by lazy { BitmapFactory.decodeResource(context.resources, R.drawable.waya) }

        val terminalId = transactions.first().terminalId
        val merchantId = transactions.first().merchantId
        val date = EXTERNAL_DATE_FORMATTER.format(Date())



        val headerPrint = String.format("%-10.10s %-2.2s %-5.5s %-12.12s %1.1s", "  TIME    ", "TT", "REF  ", "   AMOUNT   ", "S")



        var totalApprovedTransactions = 0
        var totalApprovedAmount = 0.0
        var totalDeclinedTransaction = 0
        var totalDeclinedAmount = 0.0
        var allTransactionsCount = 0

        transactions.forEachIndexed {index, transaction ->
            val time = transaction.date.takeLast(9)
            val transactionType = transaction.transactionData["transactionType"]
            val stan = transaction.transactionData["stan"] ?: transaction.transactionData["reference"]?.takeLast(6)
            val amount = formatAmount(transaction.amount)
            val isApproved = transaction.transactionData["is_approved"] == "1" || transaction.transactionStatus == TransactionStatus.Approved
            val transStatus = if (isApproved) "A" else "F"

            val data = String.format(
                "%-10.10s %-2.2s %-5.5s %-12.12s %1.1s",
                time,
                transactionType,
                stan,
                amount,
                transStatus
            )




            if (transactions.lastIndex != index) {
            }

            allTransactionsCount++
            val eodAmount = transaction.amount
            if (isApproved) {
                totalApprovedAmount += eodAmount
                totalApprovedTransactions++

            } else {
                totalDeclinedAmount += eodAmount
                totalDeclinedTransaction++
            }
        }


    }

}