package com.nexgo.wayapos.printing

import android.content.Context
import android.graphics.BitmapFactory
import android.graphics.Typeface
import android.os.Bundle
import android.os.Environment
import android.os.RemoteException
import android.view.Gravity
import com.nexgo.oaf.apiv3.DeviceEngine
import com.nexgo.oaf.apiv3.SdkResult
import com.nexgo.oaf.apiv3.device.printer.AlignEnum
import com.nexgo.oaf.apiv3.device.printer.GrayLevelEnum
import com.nexgo.oaf.apiv3.device.printer.Printer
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
import com.nexgo.wayapos.utils.AmountFormatter
import com.nexgo.wayapos.utils.maskCardSerial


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
    private val printer: Printer,
    private val sessionManager: SessionManager,
    private val json: Json,
): ReceiptPrinter {

    private val FONT_SIZE_SMALL = 20
    private val FONT_SIZE_NORMAL = 22
    private val FONT_SIZE_BIG = 24
    private val FONT_SIZE_BIGGER = 28


    @OptIn(ExperimentalCoroutinesApi::class)
    override suspend fun printTransactionReceipt(
        transactionInfo: TransactionInfo,
        receiptCopy: ReceiptCopy
    ): Result<Boolean> {
        try {
            return suspendCancellableCoroutine { continuation ->
                val status = printer.status
                when (status) {
                    SdkResult.Printer_PaperLack -> {
                        continuation.resume(
                            Result.failure(
                                Throwable(
                                    message = "Printer Out of Paper"
                                )
                            )
                        )
                        return@suspendCancellableCoroutine
                    }

                    SdkResult.Printer_Fault -> {
                        continuation.resume(
                            Result.failure(
                                Throwable(
                                    message = "PRINTER FAULTY CONTACT WAYAPOS"
                                )
                            )
                        )
                        return@suspendCancellableCoroutine
                    }

                    SdkResult.Printer_Print_Fail -> {
                        continuation.resume(
                            Result.failure(
                                Throwable(
                                    message = "PRINTING FAILED"
                                )
                            )
                        )
                        return@suspendCancellableCoroutine
                    }

                    //roll paper or not
                    else -> {

                        val defaultLogo by lazy { BitmapFactory.decodeResource(context.resources, R.drawable.waya) }

                        printer.initPrinter() //init printer
                        printer.setTypeface(Typeface.MONOSPACE) //change print type
                        printer.setLetterSpacing(2) //change the line space between each line
                        printer.setGray(GrayLevelEnum.LEVEL_1) //change print gray

                        printer.appendImage(defaultLogo, AlignEnum.CENTER)
                        printer.appendPrnStr(transactionInfo.transactionType.name, FONT_SIZE_NORMAL, AlignEnum.CENTER, false)

                        if(receiptCopy == ReceiptCopy.MERCHANT) {
                            printer.appendPrnStr("MERCHANT COPY", FONT_SIZE_NORMAL, AlignEnum.CENTER, false)
                        } else {
                            printer.appendPrnStr("CUSTOMER COPY", FONT_SIZE_NORMAL, AlignEnum.CENTER, false)
                        }

                        printer.appendPrnStr("WAYAPOS", FONT_SIZE_NORMAL, AlignEnum.CENTER, false)
                        printer.appendPrnStr("---X---X---X---X---X--X--X--X--X--X", FONT_SIZE_NORMAL, AlignEnum.CENTER, false)

                        printer.appendPrnStr(
                            "Terminal ID:",
                            transactionInfo.terminalInfo.terminalId,
                            FONT_SIZE_NORMAL,
                            false
                        )

                        printer.appendPrnStr(
                            "Merchant ID:",
                            transactionInfo.terminalInfo.merchantId,
                            FONT_SIZE_NORMAL,
                            false
                        )

                        printer.appendPrnStr(
                            "DATE:",
                            transactionInfo.getDateTime().take(10),
                            FONT_SIZE_NORMAL,
                            false
                        )

                        printer.appendPrnStr(
                            "TIME:",
                            transactionInfo.getDateTime().takeLast(9),
                            FONT_SIZE_NORMAL,
                            false
                        )

                        printer.appendPrnStr(
                            "CARD:",
                            transactionInfo.cardInfo?.cardLabel,
                            FONT_SIZE_NORMAL,
                            false
                        )

                        printer.appendPrnStr(
                            "PAN:",
                            transactionInfo.cardInfo?.pan.maskCardSerial(),
                            FONT_SIZE_NORMAL,
                            false
                        )

                        printer.appendPrnStr(
                            "EXPIRY DATE:",
                            transactionInfo.cardInfo?.expiry,
                            FONT_SIZE_NORMAL,
                            false
                        )

                        printer.appendPrnStr(
                            "NAME:",
                            transactionInfo.cardInfo?.cardHolderName,
                            FONT_SIZE_NORMAL,
                            false
                        )

                        transactionInfo.cardInfo?.let {
                            printer.appendPrnStr(
                                if (it.isOnlinePin) "Online CVM" else "PIN Verified",
                                FONT_SIZE_NORMAL,
                                AlignEnum.LEFT,
                                false
                            )
                        }

                        printer.appendPrnStr("-------------------------------------------", FONT_SIZE_NORMAL, AlignEnum.CENTER, false)

                        printer.appendPrnStr(
                            if (transactionInfo.responseInfo?.isApproved == true) "TRANSACTION APPROVED" else "TRANSACTION DECLINED",
                            FONT_SIZE_NORMAL,
                            AlignEnum.CENTER,
                            false
                        )

                        printer.appendPrnStr("-------------------------------------------", FONT_SIZE_NORMAL, AlignEnum.CENTER, false)

                        printer.appendPrnStr(
                            "RESPONSE CODE:",
                            transactionInfo.responseInfo?.responseCode,
                            FONT_SIZE_NORMAL,
                            false
                        )

                        transactionInfo.responseInfo?.authCode?.takeIf { it.isNotBlank() }?.let {
                            printer.appendPrnStr(
                                "AUTH CODE:",
                                it,
                                FONT_SIZE_NORMAL,
                                false
                            )
                        }

                        printer.appendPrnStr(
                            "RRN:",
                            transactionInfo.rrn,
                            FONT_SIZE_NORMAL,
                            false
                        )

                        printer.appendPrnStr(
                            "STAN:",
                            transactionInfo.stan,
                            FONT_SIZE_NORMAL,
                            false
                        )

                        printer.appendPrnStr("-------------------------------------------", FONT_SIZE_NORMAL, AlignEnum.CENTER, false)

                        printer.appendPrnStr(
                            "AMOUNT:",
                            "N ${AmountFormatter.roundOff(transactionInfo.amount)}",
                            FONT_SIZE_NORMAL,
                            false
                        )

                        printer.appendPrnStr("-------------------------------------------", FONT_SIZE_NORMAL, AlignEnum.CENTER, false)

                        printer.appendPrnStr("THANKS FOR COMING", FONT_SIZE_NORMAL, AlignEnum.CENTER, false)
                        printer.appendPrnStr("POWERED BY WAYAPOS", FONT_SIZE_NORMAL, AlignEnum.CENTER, false)

                        printer.appendPrnStr("-------------------------------------------", FONT_SIZE_NORMAL, AlignEnum.CENTER, false)

                        printer.appendPrnStr("\n", FONT_SIZE_NORMAL, AlignEnum.CENTER, false)


                        printer.feedPaper(0)
                        //roll paper or not
                        printer.startPrint(false) { retCode: Int ->
                            Timber.d("Printer Success")
                            continuation.resume(Result.success(true)) { cause, _, _ -> (cause) }
                        }
                    }
                }
            }
        } catch (e: Exception) {
            Timber.e(e)
            return Result.failure(Throwable(""))
        }
    }

    override suspend fun reprintTransactionReceipt(transaction: GenericTransaction): Result<Boolean> {
        printer.setTypeface(Typeface.DEFAULT)
        return when( transaction.paymentChannelKey) {
            "Card" -> {
                try {
                    return suspendCancellableCoroutine { continuation ->

                        val status = printer.status
                        when (status) {
                            SdkResult.Printer_PaperLack -> {
                                continuation.resume(
                                    Result.failure(
                                        Throwable(
                                            message = "Printer Out of Paper"
                                        )
                                    )
                                )
                                return@suspendCancellableCoroutine
                            }

                            SdkResult.Printer_Fault -> {
                                continuation.resume(
                                    Result.failure(
                                        Throwable(
                                            message = "PRINTER FAULTY CONTACT WAYAPOS"
                                        )
                                    )
                                )
                                return@suspendCancellableCoroutine
                            }

                            SdkResult.Printer_Print_Fail -> {
                                continuation.resume(
                                    Result.failure(
                                        Throwable(
                                            message = "PRINTING FAILED"
                                        )
                                    )
                                )
                                return@suspendCancellableCoroutine
                            }

                            //roll paper or not
                            else -> {
                                handleCardTransactionReprint(transaction)

                                printer.feedPaper(0)
                                //roll paper or not
                                printer.startPrint(false) { retCode: Int ->
                                    Timber.d("Printer Success")
                                    continuation.resume(Result.success(true)) { cause, _, _ -> (cause) }
                                }
                            }
                        }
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

                        val status = printer.status
                        when (status) {
                            SdkResult.Printer_PaperLack -> {
                                continuation.resume(
                                    Result.failure(
                                        Throwable(
                                            message = "Printer Out of Paper"
                                        )
                                    )
                                )
                                return@suspendCancellableCoroutine
                            }

                            SdkResult.Printer_Fault -> {
                                continuation.resume(
                                    Result.failure(
                                        Throwable(
                                            message = "PRINTER FAULTY CONTACT WAYAPOS"
                                        )
                                    )
                                )
                                return@suspendCancellableCoroutine
                            }

                            SdkResult.Printer_Print_Fail -> {
                                continuation.resume(
                                    Result.failure(
                                        Throwable(
                                            message = "PRINTING FAILED"
                                        )
                                    )
                                )
                                return@suspendCancellableCoroutine
                            }

                            //roll paper or not
                            else -> {
                                handleFundTransferReprint(transaction)

                                printer.feedPaper(0)
                                //roll paper or not
                                printer.startPrint(false) { retCode: Int ->
                                    Timber.d("Printer Success")
                                    continuation.resume(Result.success(true)) { cause, _, _ -> (cause) }
                                }
                            }
                        }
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
                        val status = printer.status
                        when (status) {
                            SdkResult.Printer_PaperLack -> {
                                continuation.resume(
                                    Result.failure(
                                        Throwable(
                                            message = "Printer Out of Paper"
                                        )
                                    )
                                )
                                return@suspendCancellableCoroutine
                            }

                            SdkResult.Printer_Fault -> {
                                continuation.resume(
                                    Result.failure(
                                        Throwable(
                                            message = "PRINTER FAULTY CONTACT WAYAPOS"
                                        )
                                    )
                                )
                                return@suspendCancellableCoroutine
                            }

                            SdkResult.Printer_Print_Fail -> {
                                continuation.resume(
                                    Result.failure(
                                        Throwable(
                                            message = "PRINTING FAILED"
                                        )
                                    )
                                )
                                return@suspendCancellableCoroutine
                            }

                            //roll paper or not
                            else -> {
                                handleBillPaymentReprint(transaction)

                                printer.feedPaper(0)
                                //roll paper or not
                                printer.startPrint(false) { retCode: Int ->
                                    Timber.d("Printer Success")
                                    continuation.resume(Result.success(true)) { cause, _, _ -> (cause) }
                                }
                            }
                        }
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
                val status = printer.status
                when (status) {
                    SdkResult.Printer_PaperLack -> {
                        continuation.resume(
                            Result.failure(
                                Throwable(
                                    message = "Printer Out of Paper"
                                )
                            )
                        )
                        return@suspendCancellableCoroutine
                    }

                    SdkResult.Printer_Fault -> {
                        continuation.resume(
                            Result.failure(
                                Throwable(
                                    message = "PRINTER FAULTY CONTACT WAYAPOS"
                                )
                            )
                        )
                        return@suspendCancellableCoroutine
                    }

                    SdkResult.Printer_Print_Fail -> {
                        continuation.resume(
                            Result.failure(
                                Throwable(
                                    message = "PRINTING FAILED"
                                )
                            )
                        )
                        return@suspendCancellableCoroutine
                    }

                    //roll paper or not
                    else -> {
                        handleEndOfDayReceipt(transactions)

                        printer.feedPaper(0)
                        //roll paper or not
                        printer.startPrint(false) { retCode: Int ->
                            Timber.d("Printer Success")
                            continuation.resume(Result.success(true)) { cause, _, _ -> (cause) }
                        }
                    }
                }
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
                val status = printer.status
                when (status) {
                    SdkResult.Printer_PaperLack -> {
                        continuation.resume(
                            Result.failure(
                                Throwable(
                                    message = "Printer Out of Paper"
                                )
                            )
                        )
                        return@suspendCancellableCoroutine
                    }

                    SdkResult.Printer_Fault -> {
                        continuation.resume(
                            Result.failure(
                                Throwable(
                                    message = "PRINTER FAULTY CONTACT WAYAPOS"
                                )
                            )
                        )
                        return@suspendCancellableCoroutine
                    }

                    SdkResult.Printer_Print_Fail -> {
                        continuation.resume(
                            Result.failure(
                                Throwable(
                                    message = "PRINTING FAILED"
                                )
                            )
                        )
                        return@suspendCancellableCoroutine
                    }

                    //roll paper or not
                    else -> {

                        val defaultLogo by lazy { BitmapFactory.decodeResource(context.resources, R.drawable.waya) }

                        printer.initPrinter() //init printer
                        printer.setTypeface(Typeface.MONOSPACE) //change print type
                        printer.setLetterSpacing(2) //change the line space between each line
                        printer.setGray(GrayLevelEnum.LEVEL_1) //change print gray

                        printer.appendImage(defaultLogo, AlignEnum.CENTER)
                        printer.appendPrnStr("FUND TRANSFER", FONT_SIZE_NORMAL, AlignEnum.CENTER, false)

                        if(receiptCopy == ReceiptCopy.MERCHANT) {
                            printer.appendPrnStr("MERCHANT COPY", FONT_SIZE_NORMAL, AlignEnum.CENTER, false)
                        } else {
                            printer.appendPrnStr("CUSTOMER COPY", FONT_SIZE_NORMAL, AlignEnum.CENTER, false)
                        }

                        printer.appendPrnStr("WAYAPOS", FONT_SIZE_NORMAL, AlignEnum.CENTER, false)
                        printer.appendPrnStr("---X---X---X---X---X--X--X--X--X--X", FONT_SIZE_NORMAL, AlignEnum.CENTER, false)

                        printer.appendPrnStr(
                            "Terminal ID:",
                            fundTransfer.terminalId,
                            FONT_SIZE_NORMAL,
                            false
                        )

                        printer.appendPrnStr(
                            "Merchant ID:",
                            fundTransfer.merchantId,
                            FONT_SIZE_NORMAL,
                            false
                        )

                        printer.appendPrnStr(
                            "DATE:",
                            fundTransfer.dateTime.take(10),
                            FONT_SIZE_NORMAL,
                            false
                        )

                        printer.appendPrnStr(
                            "TIME:",
                            fundTransfer.dateTime.takeLast(9),
                            FONT_SIZE_NORMAL,
                            false
                        )

                        printer.appendPrnStr(
                            "Acct Name:",
                            fundTransfer.accountName,
                            FONT_SIZE_NORMAL,
                            false
                        )

                        printer.appendPrnStr(
                            "Acct No:",
                            fundTransfer.toAccount,
                            FONT_SIZE_NORMAL,
                            false
                        )

                        printer.appendPrnStr(
                            "Bank:",
                            fundTransfer.receiverBank,
                            FONT_SIZE_NORMAL,
                            false
                        )

                        printer.appendPrnStr("-------------------------------------------", FONT_SIZE_NORMAL, AlignEnum.CENTER, false)

                        printer.appendPrnStr(
                            if (fundTransfer.isSuccessful) "TRANSACTION APPROVED" else "TRANSACTION DECLINED",
                            FONT_SIZE_NORMAL,
                            AlignEnum.CENTER,
                            false
                        )

                        printer.appendPrnStr("-------------------------------------------", FONT_SIZE_NORMAL, AlignEnum.CENTER, false)

                        printer.appendPrnStr(
                            "RESPONSE CODE:",
                            fundTransfer.responseCode,
                            FONT_SIZE_NORMAL,
                            false
                        )

                        printer.appendPrnStr(
                            "REF:",
                            fundTransfer.reference,
                            FONT_SIZE_NORMAL,
                            false
                        )

                        printer.appendPrnStr(
                            "Narration:",
                            fundTransfer.narration,
                            FONT_SIZE_NORMAL,
                            false
                        )

                        printer.appendPrnStr("-------------------------------------------", FONT_SIZE_NORMAL, AlignEnum.CENTER, false)

                        printer.appendPrnStr(
                            "AMOUNT:",
                            "N ${formatAmount(fundTransfer.amount.toDouble())}",
                            FONT_SIZE_NORMAL,
                            false
                        )

                        printer.appendPrnStr("-------------------------------------------", FONT_SIZE_NORMAL, AlignEnum.CENTER, false)
                        printer.appendPrnStr("THANKS FOR COMING", FONT_SIZE_NORMAL, AlignEnum.CENTER, false)
                        printer.appendPrnStr("POWERED BY WAYAPOS", FONT_SIZE_NORMAL, AlignEnum.CENTER, false)
                        printer.appendPrnStr("-------------------------------------------", FONT_SIZE_NORMAL, AlignEnum.CENTER, false)
                        printer.appendPrnStr("\n", FONT_SIZE_NORMAL, AlignEnum.CENTER, false)

                        printer.feedPaper(0)
                        //roll paper or not
                        printer.startPrint(false) { retCode: Int ->
                            Timber.d("Printer Success")
                            continuation.resume(Result.success(true)) { cause, _, _ -> (cause) }
                        }
                    }
                }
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
            return suspendCancellableCoroutine { continuation ->
                val status = printer.status
                when (status) {
                    SdkResult.Printer_PaperLack -> {
                        continuation.resume(
                            Result.failure(
                                Throwable(
                                    message = "Printer Out of Paper"
                                )
                            )
                        )
                        return@suspendCancellableCoroutine
                    }

                    SdkResult.Printer_Fault -> {
                        continuation.resume(
                            Result.failure(
                                Throwable(
                                    message = "PRINTER FAULTY CONTACT WAYAPOS"
                                )
                            )
                        )
                        return@suspendCancellableCoroutine
                    }

                    SdkResult.Printer_Print_Fail -> {
                        continuation.resume(
                            Result.failure(
                                Throwable(
                                    message = "PRINTING FAILED"
                                )
                            )
                        )
                        return@suspendCancellableCoroutine
                    }

                    //roll paper or not
                    else -> {
                        val defaultLogo by lazy { BitmapFactory.decodeResource(context.resources, R.drawable.waya) }

                        printer.initPrinter() //init printer
                        printer.setTypeface(Typeface.MONOSPACE) //change print type
                        printer.setLetterSpacing(2) //change the line space between each line
                        printer.setGray(GrayLevelEnum.LEVEL_1) //change print gray

                        printer.appendImage(defaultLogo, AlignEnum.CENTER)
                        printer.appendPrnStr("BILLS PAYMENT", FONT_SIZE_NORMAL, AlignEnum.CENTER, false)

                        if (receiptCopy == ReceiptCopy.MERCHANT) {
                            printer.appendPrnStr("MERCHANT COPY", FONT_SIZE_NORMAL, AlignEnum.CENTER, false)
                        } else {
                            printer.appendPrnStr("CUSTOMER COPY", FONT_SIZE_NORMAL, AlignEnum.CENTER, false)
                        }

                        printer.appendPrnStr("WAYAPOS", FONT_SIZE_NORMAL, AlignEnum.CENTER, false)
                        printer.appendPrnStr("---X---X---X---X---X--X--X--X--X--X", FONT_SIZE_NORMAL, AlignEnum.CENTER, false)

                        printer.appendPrnStr(
                            "Terminal ID:",
                            billsPayment.terminalId,
                            FONT_SIZE_NORMAL,
                            false
                        )

                        printer.appendPrnStr(
                            "Merchant ID:",
                            billsPayment.merchantId,
                            FONT_SIZE_NORMAL,
                            false
                        )

                        printer.appendPrnStr(
                            "DATE:",
                            billsPayment.dateTime.take(10),
                            FONT_SIZE_NORMAL,
                            false
                        )

                        printer.appendPrnStr(
                            "TIME:",
                            billsPayment.dateTime.takeLast(9),
                            FONT_SIZE_NORMAL,
                            false
                        )



                        billsPayment.airtimeInfoData?.let { airtimeInfoData ->
                            printer.appendPrnStr("AIRTIME", FONT_SIZE_NORMAL, AlignEnum.CENTER, false)

                            printer.appendPrnStr(
                                "Provider:",
                                airtimeInfoData.network,
                                FONT_SIZE_NORMAL,
                                false
                            )

                            printer.appendPrnStr(
                                "Number:",
                                airtimeInfoData.phoneNumber,
                                FONT_SIZE_NORMAL,
                                false
                            )

                            printer.appendPrnStr(
                                "Cus Name:",
                                airtimeInfoData.customerName,
                                FONT_SIZE_NORMAL,
                                false
                            )

                            printer.appendPrnStr(
                                "Cus Email:",
                                airtimeInfoData.customerEmail,
                                FONT_SIZE_NORMAL,
                                false
                            )
                        }

                        billsPayment.dataInfo?.let { dataInfo ->
                            printer.appendPrnStr("DATA", FONT_SIZE_NORMAL, AlignEnum.CENTER, false)

                            printer.appendPrnStr(
                                "Provider:",
                                dataInfo.provider,
                                FONT_SIZE_NORMAL,
                                false
                            )

                            printer.appendPrnStr(
                                "Bundle:",
                                dataInfo.dataPlan,
                                FONT_SIZE_NORMAL,
                                false
                            )

                            printer.appendPrnStr(
                                "Phone Number:",
                                dataInfo.phoneNumber,
                                FONT_SIZE_NORMAL,
                                false
                            )

                            printer.appendPrnStr(
                                "Cus Name:",
                                dataInfo.customerName,
                                FONT_SIZE_NORMAL,
                                false
                            )
                        }

                        billsPayment.electricityInfoData?.let { electricityInfo ->

                            printer.appendPrnStr("ELECTRICITY", FONT_SIZE_NORMAL, AlignEnum.CENTER, false)

                            printer.appendPrnStr(
                                "Provider:",
                                electricityInfo.provider,
                                FONT_SIZE_NORMAL,
                                false
                            )

                            printer.appendPrnStr(
                                "Meter No:",
                                electricityInfo.meterNumber,
                                FONT_SIZE_NORMAL,
                                false
                            )

                            printer.appendPrnStr(
                                "Address:",
                                electricityInfo.address,
                                FONT_SIZE_NORMAL,
                                false
                            )

                            printer.appendPrnStr(
                                "Cus Name:",
                                electricityInfo.customerName,
                                FONT_SIZE_NORMAL,
                                false
                            )

                            printer.appendPrnStr("TOKEN", FONT_SIZE_NORMAL, AlignEnum.CENTER, false)
                            printer.appendPrnStr(electricityInfo.tokenValue, FONT_SIZE_BIG, AlignEnum.CENTER, false)

                        }

                        billsPayment.cableTvInfoData?.let { cableInfo ->

                            printer.appendPrnStr("CABLE", FONT_SIZE_NORMAL, AlignEnum.CENTER, false)

                            printer.appendPrnStr(
                                "Provider:",
                                cableInfo.provider,
                                FONT_SIZE_NORMAL,
                                false
                            )

                            printer.appendPrnStr(
                                "Bouquet:",
                                cableInfo.bouquet,
                                FONT_SIZE_NORMAL,
                                false
                            )

                            printer.appendPrnStr(
                                "IUC/SM No:",
                                cableInfo.smartCardNumber,
                                FONT_SIZE_NORMAL,
                                false
                            )

                            printer.appendPrnStr(
                                "Cus Name:",
                                cableInfo.accountName,
                                FONT_SIZE_NORMAL,
                                false
                            )

                        }

                        billsPayment.bettingInfo?.let { bettingInfo ->

                            printer.appendPrnStr("BETTING", FONT_SIZE_NORMAL, AlignEnum.CENTER, false)

                            printer.appendPrnStr(
                                "Provider:",
                                bettingInfo.provider,
                                FONT_SIZE_NORMAL,
                                false
                            )

                            printer.appendPrnStr(
                                "Acct No:",
                                bettingInfo.accountNumber,
                                FONT_SIZE_NORMAL,
                                false
                            )

                            printer.appendPrnStr(
                                "Name:",
                                bettingInfo.accountName,
                                FONT_SIZE_NORMAL,
                                false
                            )
                        }
                        billsPayment.ePinInfo?.let { ePin ->
                            printer.appendPrnStr("E-PIN", FONT_SIZE_NORMAL, AlignEnum.CENTER, false)

                            printer.appendPrnStr(
                                "Provider:",
                                ePin.provider,
                                FONT_SIZE_NORMAL,
                                false
                            )

                            printer.appendPrnStr(
                                "Bundle:",
                                ePin.bundle,
                                FONT_SIZE_NORMAL,
                                false
                            )

                            ePin.pinList.forEach { pin ->
                                printer.appendPrnStr("PIN", FONT_SIZE_BIG, AlignEnum.CENTER, false)
                                printer.appendPrnStr(pin.pin, FONT_SIZE_NORMAL, AlignEnum.CENTER, false)
                                printer.appendPrnStr(" ", FONT_SIZE_NORMAL, AlignEnum.CENTER, false)
                                printer.appendPrnStr("Serial Number", FONT_SIZE_BIG, AlignEnum.CENTER, false)
                                printer.appendPrnStr(pin.serialNumber, FONT_SIZE_NORMAL, AlignEnum.CENTER, false)
                            }
                        }

                        printer.appendPrnStr("-------------------------------------------", FONT_SIZE_NORMAL, AlignEnum.CENTER, false)


                        printer.appendPrnStr(
                            if (billsPayment.isSuccessful) "TRANSACTION APPROVED" else "TRANSACTION DECLINED",
                            FONT_SIZE_NORMAL,
                            AlignEnum.CENTER,
                            false
                        )

                        printer.appendPrnStr("-------------------------------------------", FONT_SIZE_NORMAL, AlignEnum.CENTER, false)

                        printer.appendPrnStr(
                            "RESPONSE CODE:",
                            billsPayment.responseCode,
                            FONT_SIZE_NORMAL,
                            false
                        )

                        printer.appendPrnStr(
                            "REF:",
                            billsPayment.reference,
                            FONT_SIZE_NORMAL,
                            false
                        )


                        printer.appendPrnStr("-------------------------------------------", FONT_SIZE_NORMAL, AlignEnum.CENTER, false)

                        printer.appendPrnStr(
                            "AMOUNT:",
                            "N ${formatAmount(billsPayment.amount.toDouble())}",
                            FONT_SIZE_NORMAL,
                            false
                        )

                        printer.appendPrnStr("-------------------------------------------", FONT_SIZE_NORMAL, AlignEnum.CENTER, false)
                        printer.appendPrnStr("THANKS FOR COMING", FONT_SIZE_NORMAL, AlignEnum.CENTER, false)
                        printer.appendPrnStr("POWERED BY WAYAPOS", FONT_SIZE_NORMAL, AlignEnum.CENTER, false)
                        printer.appendPrnStr("-------------------------------------------", FONT_SIZE_NORMAL, AlignEnum.CENTER, false)
                        printer.appendPrnStr("\n", FONT_SIZE_NORMAL, AlignEnum.CENTER, false)

                        printer.feedPaper(0)
                        //roll paper or not
                        printer.startPrint(false) { retCode: Int ->
                            Timber.d("Printer Success")
                            continuation.resume(Result.success(true)) { cause, _, _ -> (cause) }
                        }
                    }
                }

            }
        } catch (e: Exception) {
            Timber.e(e)
            return Result.failure(Throwable(""))
        }
    }

    private fun handleCardTransactionReprint(genericTransaction: GenericTransaction) {
        val defaultLogo by lazy { BitmapFactory.decodeResource(context.resources, R.drawable.waya) }


        val transactionType = genericTransaction.transactionData["transactionType"]
        val terminalId = genericTransaction.terminalId
        val merchantId = genericTransaction.merchantId
        val date = genericTransaction.date
        val cardType = genericTransaction.transactionData["appLabel"]
        val isPinOnline = genericTransaction.transactionData["isOnline"] == "1"
        val pan = genericTransaction.transactionData["pan"]
        val cardHolderName = genericTransaction.transactionData["cardholdername"]
        val cardExpiryDate = genericTransaction.transactionData["cardExpireDate"]
        val isApproved = genericTransaction.transactionData["is_approved"] == "1"
        val responseCode = genericTransaction.transactionData["respcode"]
        val authCode = genericTransaction.transactionData["authcode"]?.ifEmpty { null }
        val amount =  genericTransaction.amount
        val rrn = genericTransaction.reference
        val stan = genericTransaction.transactionData["stan"]


        printer.initPrinter() //init printer
        printer.setTypeface(Typeface.MONOSPACE) //change print type
        printer.setLetterSpacing(2) //change the line space between each line
        printer.setGray(GrayLevelEnum.LEVEL_1) //change print gray



        printer.appendImage(defaultLogo, AlignEnum.CENTER)
        printer.appendPrnStr(transactionType, FONT_SIZE_NORMAL, AlignEnum.CENTER, false)
        printer.appendPrnStr("DUPLICATE COPY", FONT_SIZE_NORMAL, AlignEnum.CENTER, false)
        printer.appendPrnStr("WAYAPOS", FONT_SIZE_NORMAL, AlignEnum.CENTER, false)


        printer.appendPrnStr("---X---X---X---X---X--X--X--X--X--X", FONT_SIZE_NORMAL, AlignEnum.CENTER, false)

        printer.appendPrnStr(
            "Terminal ID:",
            terminalId,
            FONT_SIZE_NORMAL,
            false
        )

        printer.appendPrnStr(
            "Merchant ID:",
            merchantId,
            FONT_SIZE_NORMAL,
            false
        )

        printer.appendPrnStr(
            "DATE:",
            date.take(10),
            FONT_SIZE_NORMAL,
            false
        )

        printer.appendPrnStr(
            "TIME:",
            date.takeLast(9),
            FONT_SIZE_NORMAL,
            false
        )

        printer.appendPrnStr(
            "CARD:",
            cardType,
            FONT_SIZE_NORMAL,
            false
        )

        printer.appendPrnStr(
            "PAN:",
            pan,
            FONT_SIZE_NORMAL,
            false
        )

        printer.appendPrnStr(
            "EXPIRY DATE:",
            cardExpiryDate,
            FONT_SIZE_NORMAL,
            false
        )

        printer.appendPrnStr(
            "NAME:",
            cardHolderName?.trim(),
            FONT_SIZE_NORMAL,
            false
        )

        printer.appendPrnStr(
            if (isPinOnline) "Online CVM" else "PIN Verified",
            FONT_SIZE_NORMAL,
            AlignEnum.LEFT,
            false
        )


        printer.appendPrnStr("-------------------------------------------", FONT_SIZE_NORMAL, AlignEnum.CENTER, false)

        printer.appendPrnStr(
            if (isApproved) "TRANSACTION APPROVED" else "TRANSACTION DECLINED",
            FONT_SIZE_NORMAL,
            AlignEnum.CENTER,
            false
        )

        printer.appendPrnStr("-------------------------------------------", FONT_SIZE_NORMAL, AlignEnum.CENTER, false)

        printer.appendPrnStr(
            "RESPONSE CODE:",
            responseCode,
            FONT_SIZE_NORMAL,
            false
        )

        authCode?.takeIf { it.isNotBlank() }?.let {
            printer.appendPrnStr(
                "AUTH CODE:",
                authCode,
                FONT_SIZE_NORMAL,
                false
            )
        }

        printer.appendPrnStr(
            "RRN:",
            rrn,
            FONT_SIZE_NORMAL,
            false
        )

        printer.appendPrnStr(
            "STAN:",
            stan,
            FONT_SIZE_NORMAL,
            false
        )

        printer.appendPrnStr("-------------------------------------------", FONT_SIZE_NORMAL, AlignEnum.CENTER, false)

        printer.appendPrnStr(
            "AMOUNT:",
            "N ${AmountFormatter.roundOff(amount)}",
            FONT_SIZE_NORMAL,
            false
        )

        printer.appendPrnStr("-------------------------------------------", FONT_SIZE_NORMAL, AlignEnum.CENTER, false)

        printer.appendPrnStr("THANKS FOR COMING", FONT_SIZE_NORMAL, AlignEnum.CENTER, false)
        printer.appendPrnStr("POWERED BY WAYAPOS", FONT_SIZE_NORMAL, AlignEnum.CENTER, false)

        printer.appendPrnStr("-------------------------------------------", FONT_SIZE_NORMAL, AlignEnum.CENTER, false)

        printer.appendPrnStr("\n", FONT_SIZE_NORMAL, AlignEnum.CENTER, false)

    }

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
        val merchantId = sessionManager.getMerchantID()

        printer.initPrinter() //init printer
        printer.setTypeface(Typeface.MONOSPACE) //change print type
        printer.setLetterSpacing(2) //change the line space between each line
        printer.setGray(GrayLevelEnum.LEVEL_1) //change print gray



        printer.appendImage(defaultLogo, AlignEnum.CENTER)
        printer.appendPrnStr("FUND TRANSFER", FONT_SIZE_NORMAL, AlignEnum.CENTER, false)
        printer.appendPrnStr("DUPLICATE COPY", FONT_SIZE_NORMAL, AlignEnum.CENTER, false)
        printer.appendPrnStr("WAYAPOS", FONT_SIZE_NORMAL, AlignEnum.CENTER, false)
        printer.appendPrnStr("---X---X---X---X---X--X--X--X--X--X", FONT_SIZE_NORMAL, AlignEnum.CENTER, false)

        printer.appendPrnStr(
            "Terminal ID:",
            terminalId,
            FONT_SIZE_NORMAL,
            false
        )

        printer.appendPrnStr(
            "Merchant ID:",
            merchantId,
            FONT_SIZE_NORMAL,
            false
        )

        printer.appendPrnStr(
            "DATE:",
            date.take(10),
            FONT_SIZE_NORMAL,
            false
        )

        printer.appendPrnStr(
            "TIME:",
            date.takeLast(9),
            FONT_SIZE_NORMAL,
            false
        )


        printer.appendPrnStr(
            "DATE:",
            date.take(10),
            FONT_SIZE_NORMAL,
            false
        )

        printer.appendPrnStr(
            "TIME:",
            date.takeLast(9),
            FONT_SIZE_NORMAL,
            false
        )

        printer.appendPrnStr(
            "Acct Name:",
            accountName,
            FONT_SIZE_NORMAL,
            false
        )

        printer.appendPrnStr(
            "Acct No:",
            receiverAccountNumber,
            FONT_SIZE_NORMAL,
            false
        )

        printer.appendPrnStr(
            "Bank:",
            receiverBank,
            FONT_SIZE_NORMAL,
            false
        )

        printer.appendPrnStr("-------------------------------------------", FONT_SIZE_NORMAL, AlignEnum.CENTER, false)

        printer.appendPrnStr(
            if (responseCode == "00" ) "TRANSACTION APPROVED" else "TRANSACTION DECLINED",
            FONT_SIZE_NORMAL,
            AlignEnum.CENTER,
            false
        )

        printer.appendPrnStr("-------------------------------------------", FONT_SIZE_NORMAL, AlignEnum.CENTER, false)

        printer.appendPrnStr(
            "RESPONSE CODE:",
            responseCode,
            FONT_SIZE_NORMAL,
            false
        )

        printer.appendPrnStr(
            "REF:",
            reference,
            FONT_SIZE_NORMAL,
            false
        )

        printer.appendPrnStr(
            "Narration:",
            narration,
            FONT_SIZE_NORMAL,
            false
        )

        printer.appendPrnStr("-------------------------------------------", FONT_SIZE_NORMAL, AlignEnum.CENTER, false)

        printer.appendPrnStr(
            "AMOUNT:",
            "N ${formatAmount(amount.toDouble())}",
            FONT_SIZE_NORMAL,
            false
        )

        printer.appendPrnStr("-------------------------------------------", FONT_SIZE_NORMAL, AlignEnum.CENTER, false)
        printer.appendPrnStr("THANKS FOR COMING", FONT_SIZE_NORMAL, AlignEnum.CENTER, false)
        printer.appendPrnStr("POWERED BY WAYAPOS", FONT_SIZE_NORMAL, AlignEnum.CENTER, false)
        printer.appendPrnStr("-------------------------------------------", FONT_SIZE_NORMAL, AlignEnum.CENTER, false)
        printer.appendPrnStr("\n", FONT_SIZE_NORMAL, AlignEnum.CENTER, false)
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
        val merchantId = sessionManager.getMerchantID()

        printer.initPrinter() //init printer
        printer.setTypeface(Typeface.MONOSPACE) //change print type
        printer.setLetterSpacing(2) //change the line space between each line
        printer.setGray(GrayLevelEnum.LEVEL_1) //change print gray


        printer.appendImage(defaultLogo, AlignEnum.CENTER)
        printer.appendPrnStr(transactionType, FONT_SIZE_NORMAL, AlignEnum.CENTER, false)
        printer.appendPrnStr("DUPLICATE COPY", FONT_SIZE_NORMAL, AlignEnum.CENTER, false)
        printer.appendPrnStr("WAYAPOS", FONT_SIZE_NORMAL, AlignEnum.CENTER, false)
        printer.appendPrnStr("---X---X---X---X---X--X--X--X--X--X", FONT_SIZE_NORMAL, AlignEnum.CENTER, false)

        printer.appendPrnStr(
            "Terminal ID:",
            terminalId,
            FONT_SIZE_NORMAL,
            false
        )

        printer.appendPrnStr(
            "Merchant ID:",
            merchantId,
            FONT_SIZE_NORMAL,
            false
        )

        printer.appendPrnStr(
            "DATE:",
            date.take(10),
            FONT_SIZE_NORMAL,
            false
        )

        printer.appendPrnStr(
            "TIME:",
            date.takeLast(9),
            FONT_SIZE_NORMAL,
            false
        )


        when(transactionType) {
            "airtime" -> {
                printer.appendPrnStr("AIRTIME", FONT_SIZE_NORMAL, AlignEnum.CENTER, false)

                printer.appendPrnStr(
                    "Provider:",
                    network,
                    FONT_SIZE_NORMAL,
                    false
                )

                printer.appendPrnStr(
                    "Number:",
                    phoneNumber,
                    FONT_SIZE_NORMAL,
                    false
                )

                printer.appendPrnStr(
                    "Cus Name:",
                    customerName,
                    FONT_SIZE_NORMAL,
                    false
                )

                printer.appendPrnStr(
                    "Cus Email:",
                    email,
                    FONT_SIZE_NORMAL,
                    false
                )

            }
            "data" -> {
                printer.appendPrnStr("DATA", FONT_SIZE_NORMAL, AlignEnum.CENTER, false)

                printer.appendPrnStr(
                    "Provider:",
                    provider,
                    FONT_SIZE_NORMAL,
                    false
                )

                printer.appendPrnStr(
                    "Bundle:",
                    dataPlan,
                    FONT_SIZE_NORMAL,
                    false
                )

                printer.appendPrnStr(
                    "Phone Number:",
                    phoneNumber,
                    FONT_SIZE_NORMAL,
                    false
                )

                printer.appendPrnStr(
                    "Cus Name:",
                    customerName,
                    FONT_SIZE_NORMAL,
                    false
                )

            }
            "electricity" -> {
                printer.appendPrnStr("ELECTRICITY", FONT_SIZE_NORMAL, AlignEnum.CENTER, false)

                printer.appendPrnStr(
                    "Provider:",
                    provider,
                    FONT_SIZE_NORMAL,
                    false
                )

                printer.appendPrnStr(
                    "Meter No:",
                    meterNumber,
                    FONT_SIZE_NORMAL,
                    false
                )

                printer.appendPrnStr(
                    "Address:",
                    address,
                    FONT_SIZE_NORMAL,
                    false
                )

                printer.appendPrnStr(
                    "Cus Name:",
                    customerName,
                    FONT_SIZE_NORMAL,
                    false
                )

                printer.appendPrnStr("TOKEN", FONT_SIZE_NORMAL, AlignEnum.CENTER, false)
                printer.appendPrnStr(tokenCode, FONT_SIZE_BIG, AlignEnum.CENTER, false)
            }
            "cable" -> {
                printer.appendPrnStr("CABLE", FONT_SIZE_NORMAL, AlignEnum.CENTER, false)

                printer.appendPrnStr(
                    "Provider:",
                    provider,
                    FONT_SIZE_NORMAL,
                    false
                )

                printer.appendPrnStr(
                    "Bouquet:",
                    bouquet,
                    FONT_SIZE_NORMAL,
                    false
                )

                printer.appendPrnStr(
                    "IUC/SM No:",
                    smartCardNumber,
                    FONT_SIZE_NORMAL,
                    false
                )

                printer.appendPrnStr(
                    "Cus Name:",
                    accountName,
                    FONT_SIZE_NORMAL,
                    false
                )
            }
            "betting" -> {
                printer.appendPrnStr("BETTING", FONT_SIZE_NORMAL, AlignEnum.CENTER, false)

                printer.appendPrnStr(
                    "Provider:",
                    provider,
                    FONT_SIZE_NORMAL,
                    false
                )

                printer.appendPrnStr(
                    "Acct No:",
                    accountNumber,
                    FONT_SIZE_NORMAL,
                    false
                )

                printer.appendPrnStr(
                    "Name:",
                    accountName,
                    FONT_SIZE_NORMAL,
                    false
                )

            }
            "epin" -> {
                printer.appendPrnStr("E-PIN", FONT_SIZE_NORMAL, AlignEnum.CENTER, false)

                printer.appendPrnStr(
                    "Provider:",
                    provider,
                    FONT_SIZE_NORMAL,
                    false
                )

                printer.appendPrnStr(
                    "Bundle:",
                    bundle,
                    FONT_SIZE_NORMAL,
                    false
                )

                if (pinDataList.isNotEmpty()) {
                    val pinData = json.decodeFromString<List<Pin>>(genericTransaction.transactionData["pinDataList"] ?: "")
                    pinData.forEach { pin ->
                        printer.appendPrnStr("PIN", FONT_SIZE_BIG, AlignEnum.CENTER, false)
                        printer.appendPrnStr(pin.pin, FONT_SIZE_NORMAL, AlignEnum.CENTER, false)
                        printer.appendPrnStr(" ", FONT_SIZE_NORMAL, AlignEnum.CENTER, false)
                        printer.appendPrnStr("Serial Number", FONT_SIZE_BIG, AlignEnum.CENTER, false)
                        printer.appendPrnStr(pin.serialNumber, FONT_SIZE_NORMAL, AlignEnum.CENTER, false)
                    }
                }
            }
        }


        printer.appendPrnStr("-------------------------------------------", FONT_SIZE_NORMAL, AlignEnum.CENTER, false)


        printer.appendPrnStr(
            if (isSuccessful) "TRANSACTION APPROVED" else "TRANSACTION DECLINED",
            FONT_SIZE_NORMAL,
            AlignEnum.CENTER,
            false
        )

        printer.appendPrnStr("-------------------------------------------", FONT_SIZE_NORMAL, AlignEnum.CENTER, false)

        printer.appendPrnStr(
            "RESPONSE CODE:",
            responseCode,
            FONT_SIZE_NORMAL,
            false
        )

        printer.appendPrnStr(
            "REF:",
            reference,
            FONT_SIZE_NORMAL,
            false
        )


        printer.appendPrnStr("-------------------------------------------", FONT_SIZE_NORMAL, AlignEnum.CENTER, false)

        printer.appendPrnStr(
            "AMOUNT:",
            "N $amount",
            FONT_SIZE_NORMAL,
            false
        )

        printer.appendPrnStr("-------------------------------------------", FONT_SIZE_NORMAL, AlignEnum.CENTER, false)
        printer.appendPrnStr("THANKS FOR COMING", FONT_SIZE_NORMAL, AlignEnum.CENTER, false)
        printer.appendPrnStr("POWERED BY WAYAPOS", FONT_SIZE_NORMAL, AlignEnum.CENTER, false)
        printer.appendPrnStr("-------------------------------------------", FONT_SIZE_NORMAL, AlignEnum.CENTER, false)
        printer.appendPrnStr("\n", FONT_SIZE_NORMAL, AlignEnum.CENTER, false)
    }

    private fun handleEndOfDayReceipt(transactions: List<GenericTransaction>) {
        val defaultLogo by lazy { BitmapFactory.decodeResource(context.resources, R.drawable.waya) }

        val terminalId = transactions.first().terminalId
        val merchantId = transactions.first().merchantId
        val date = EXTERNAL_DATE_FORMATTER.format(Date())

        printer.initPrinter() //init printer
        printer.setTypeface(Typeface.MONOSPACE) //change print type
        printer.setLetterSpacing(2) //change the line space between each line
        printer.setGray(GrayLevelEnum.LEVEL_1) //change print gray

        printer.appendImage(defaultLogo, AlignEnum.CENTER)
        printer.appendPrnStr("END OF DAY", FONT_SIZE_NORMAL, AlignEnum.CENTER, false)

        printer.appendPrnStr("WAYAPOS", FONT_SIZE_NORMAL, AlignEnum.CENTER, false)

        printer.appendPrnStr(
            "Terminal ID:",
            terminalId,
            FONT_SIZE_NORMAL,
            false
        )

        printer.appendPrnStr(
            "Merchant ID:",
            merchantId,
            FONT_SIZE_NORMAL,
            false
        )

        printer.appendPrnStr(
            "DATE:",
            date,
            FONT_SIZE_NORMAL,
            false
        )

        printer.appendPrnStr("-------------------------------------------", FONT_SIZE_SMALL, AlignEnum.CENTER, false)

        val headerPrint = String.format("%-10.10s %-2.2s %-5.5s %-12.12s %1.1s", "  TIME    ", "TT", "REF  ", "   AMOUNT   ", "S")

        printer.appendPrnStr(headerPrint, FONT_SIZE_NORMAL, AlignEnum.CENTER, false)

        printer.appendPrnStr("-------------------------------------------", FONT_SIZE_SMALL, AlignEnum.CENTER, false)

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

            printer.appendPrnStr(data, FONT_SIZE_NORMAL, AlignEnum.CENTER, false)

            if (transactions.lastIndex != index) {
                printer.appendPrnStr("-------------------------------------------", FONT_SIZE_SMALL, AlignEnum.CENTER, false)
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

        printer.appendPrnStr("-------------------------------------------", FONT_SIZE_SMALL, AlignEnum.CENTER, false)
        printer.appendPrnStr("SUMMARY", FONT_SIZE_NORMAL, AlignEnum.CENTER, false)
        printer.appendPrnStr("-------------------------------------------", FONT_SIZE_SMALL, AlignEnum.CENTER, false)

        printer.appendPrnStr(
            "TOTAL APPROVED:",
            totalApprovedTransactions.toString(),
            FONT_SIZE_NORMAL,
            false
        )

        printer.appendPrnStr(
            "TOTAL DECLINED:",
            totalDeclinedTransaction.toString(),
            FONT_SIZE_NORMAL,
            false
        )

        printer.appendPrnStr(
            "TOTAL TRANSACTION:",
            allTransactionsCount.toString(),
            FONT_SIZE_NORMAL,
            false
        )

        printer.appendPrnStr(
            "APPR. AMOUNT:",
            formatAmount(totalApprovedAmount),
            FONT_SIZE_NORMAL,
            false
        )

        printer.appendPrnStr("-------------------------------------------", FONT_SIZE_NORMAL, AlignEnum.CENTER, false)
        printer.appendPrnStr("\n", FONT_SIZE_NORMAL, AlignEnum.CENTER, false)
    }

}