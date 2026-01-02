package com.nexgo.wayapos.data


import com.nexgo.wayapos.BuildConfig
import com.nexgo.wayapos.core.postemplate.models.CardInfo
import com.nexgo.wayapos.core.postemplate.models.TerminalInfo
import com.nexgo.wayapos.data.local.SessionManager
import com.nexgo.wayapos.data.local.entity.GenericTransaction
import com.nexgo.wayapos.data.local.entity.NonCardTransactionEntity
import com.nexgo.wayapos.data.local.entity.TransactionEntity
import com.nexgo.wayapos.data.models.TransactionStatus

import com.nexgo.wayapos.core.postemplate.models.TransactionInfo
import com.nexgo.wayapos.core.postemplate.models.TransactionResponseInfo
import com.nexgo.wayapos.core.postemplate.models.TxState
import com.nexgo.wayapos.domain.model.BillsPayment
import com.nexgo.wayapos.domain.model.FundTransfer
import com.nexgo.wayapos.emv.TerminalCapability
import com.nexgo.wayapos.emv.TerminalType
import com.nexgo.wayapos.iso8583.getResponseMessage
import com.nexgo.wayapos.utils.PaymentChannelKey
import com.nexgo.wayapos.utils.maskCardSerial
import com.nexgo.wayapos.utils.safeGet
import org.joda.money.Money
import org.json.JSONObject
import timber.log.Timber
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

val QUERY_DATE_FORMATTER = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
val INTERNAL_DATE_FORMATTER = SimpleDateFormat("yyyyMMddHHmmss", Locale.getDefault())
val EXTERNAL_DATE_FORMATTER = SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault())

fun TransactionInfo.toTransactionEntity(): TransactionEntity {
    val extraDataJson = JSONObject()
    extraDataJson.put("appLabel", cardInfo?.cardLabel)
    extraDataJson.put("isOnline", cardInfo?.isOnlinePin)
    return TransactionEntity(
        amount = amount,
        cashbackAmount = cashbackAmount,
        transactionType = transactionType,
        rrn = rrn,
        stan = stan,
        terminalId = terminalInfo.terminalId,
        merchantId = terminalInfo.merchantId,
        merchantNameAndLocation = terminalInfo.merchantNameAndLocation,
        mcc = terminalInfo.mcc,
        currencyCode = terminalInfo.currencyCode,
        countryCode = terminalInfo.countryCode,
        panEntryMode = terminalInfo.panEntryMode,
        pinEntryCapability = terminalInfo.pinEntryCapability,
        posPinCaptureCode = terminalInfo.posPinCaptureCode,
        posConditionCode = terminalInfo.posConditionCode,
        pan = cardInfo?.pan ?: "",
        expiry = cardInfo?.expiry ?: "",
        track2 = cardInfo?.track2 ?: "",
        aid = cardInfo?.aid ?: "",
        cardHolderName = cardInfo?.cardHolderName ?: "",
        sequenceNumber = cardInfo?.sequenceNumber ?: "",
        iccData = cardInfo?.iccData ?: "",
        cardSlotType = cardInfo?.cardSlotType,
        pinData = cardInfo?.pinData,
        isFallback = isFallback,
        responseCode = responseInfo?.responseCode ?: "",
        authCode = responseInfo?.authCode ?: "",
        dateTime = dateTime,
        terminalTransactionDateTime = terminalTransactionDateTime,
        processingCode = processingCode ?: "",
        transactionState = transactionState.name,
        isTransactionNotified = isTransactionNotified,
        appVersion = appVersion,
        isApproved = isTransactionApproved,
        extraData = extraDataJson.toString()
    )
}

fun TransactionEntity.toTransactionInfo(): TransactionInfo {
    val extraDataJson = JSONObject(extraData)
    return TransactionInfo(
        amount = amount,
        cashbackAmount = cashbackAmount,
        transactionType = transactionType,
        rrn = rrn,
        stan = stan,
        dateTime = dateTime,
        terminalTransactionDateTime = terminalTransactionDateTime,
        processingCode = processingCode,
        terminalInfo = TerminalInfo(
            terminalId = terminalId,
            merchantId = merchantId,
            tmsMerchantNameAndLocation = "",
            merchantNameAndLocation = merchantNameAndLocation,
            mcc = mcc,
            currencyCode = currencyCode,
            countryCode = countryCode,
            panEntryMode = panEntryMode,
            pinEntryCapability = pinEntryCapability,
            posPinCaptureCode = posPinCaptureCode,
            posConditionCode = posConditionCode,
            terminalCapability = TerminalCapability.TERMINAL_CAPABILITY_CVM,
            terminalType = TerminalType.ATTENDED_ONLINE_ONLY,
            terminalSerialNumber = ""
        ),
        cardInfo = CardInfo(
            pan = pan,
            expiry = expiry,
            track2 = track2,
            aid = aid,
            cardHolderName = cardHolderName,
            sequenceNumber = sequenceNumber,
            iccData = iccData,
            cardSlotType = cardSlotType,
            pinData = pinData
        ),
        isFallback = isFallback,
        transactionState = TxState.entries.firstOrNull { it.name == transactionState }
            ?: TxState.NORMAL,
        responseInfo = TransactionResponseInfo(
            responseCode = responseCode,
            authCode = authCode,
            stan = stan,
            isApproved = isApproved
        ),
        isTransactionNotified = isTransactionNotified,
        appVersion = BuildConfig.VERSION_NAME,
    )
}

fun List<TransactionEntity>.toTransactionInfoList(): List<TransactionInfo> {
    return map {
        it.toTransactionInfo()
    }
}

fun TransactionEntity.toGenericTransactionEntity(sessionManager: SessionManager): GenericTransaction {
    val formattedDateTime = EXTERNAL_DATE_FORMATTER
        .format(INTERNAL_DATE_FORMATTER.parse(terminalTransactionDateTime) ?: Date())

    val internalDate = INTERNAL_DATE_FORMATTER.parse(terminalTransactionDateTime) ?: Date()
    val externalDate = EXTERNAL_DATE_FORMATTER.format(internalDate)

    val appLabel = JSONObject(extraData).safeGet<String>("appLabel") ?: ""
    val isPinOnline = JSONObject(extraData).safeGet<Boolean>("isOnline") ?: false


    val transactionData = mutableMapOf<String, String>(
        Pair("amount", amount.toString()),
        Pair("rrn", rrn),
        Pair("transdate", formattedDateTime),
        Pair("respcode", responseCode),
        Pair("statuscode", responseCode),
        Pair("transactionType", transactionType.name),
        Pair("pan", pan.maskCardSerial()),
        Pair("stan", stan),
        Pair("cardholdername", cardHolderName),
        Pair("respdata", ""),
        Pair("status", TransactionStatus.getStatus(responseCode)!!.name),
        Pair("fwd_inst_id_code", ""),
        Pair("authorization_code", authCode),
        Pair("host_ip_address", ""),
        Pair("host_port", ""),
        Pair("is_approved", if (isApproved) "1" else "0"),
        Pair("bankName", ""),
        Pair("message", getResponseMessage(responseCode)),
        Pair("nuban", ""),
        Pair("authcode", authCode),
        Pair("datetime", externalDate),
        Pair("pinType", ""),
        Pair("isPinOnline", if (isPinOnline) "1" else "0"),
        Pair("appLabel", appLabel),
        Pair("ptsp", "WayaBank"),
        Pair("merchantCategoryCode", mcc),
        Pair("cardExpireDate", expiry),
        Pair("cashBackAmount", cashbackAmount.toString()),
        Pair("posEntryMode", panEntryMode),
        Pair("currency", "NGN"),
        Pair("aid", aid),
        Pair("merchantId", sessionManager?.getMerchantID() ?: ""),
        Pair("merchantName", merchantNameAndLocation),
        Pair("merchantAddress", ""),
        Pair("appVersion", appVersion),
    )

    return GenericTransaction(
        id = id,
        amount = amount,
        reference = rrn,
        date = formattedDateTime,
        transactionStatus = TransactionStatus.getStatus(responseCode)
            ?: throw RuntimeException("Cannot determine the TransactionStatus"),
        paymentChannelKey = "Card",
        transactionData = transactionData,
        terminalId = terminalId,
        merchantId = merchantId,
        merchantName = merchantNameAndLocation,
        merchantLocation = merchantNameAndLocation,
        appVersion = BuildConfig.VERSION_NAME,
        printStatus = true
    )
}

fun NonCardTransactionEntity.toGenericTransactionEntity(): GenericTransaction {
    Timber.d("Transaction datetime: $date")
    Timber.d("Transaction print status: $printStatus")
    val formattedDateTime = EXTERNAL_DATE_FORMATTER.format(date)

    return GenericTransaction(
        id = id,
        amount = amount.amount.toDouble(),
        reference = reference,
        date = formattedDateTime,
        transactionStatus = transactionStatus,
        paymentChannelKey = paymentChannelKey,
        transactionData = transactionData,
        terminalId = terminalId,
        merchantId = merchantId,
        merchantName = merchantName,
        merchantLocation = merchantLocation,
        appVersion = appVersion,
        printStatus = printStatus
    )
}

fun FundTransfer.toNonCardTransactionEntity(): NonCardTransactionEntity {
    val formattedDateTime = EXTERNAL_DATE_FORMATTER.format(this.date)

    val transactionData = mutableMapOf<String, String>(
        Pair("amount", amount),
        Pair("reference", this.reference),
        Pair("toAccount", this.toAccount),
        Pair("accountName", this.accountName),
        Pair("date", formattedDateTime),
        Pair("appVersion", appVersion),
        Pair("responseCode", this.responseCode),
        Pair("narration", this.narration),
        Pair("paymentChannelKey", this.paymentChannelKey),
        Pair("agentId", this.agentId),
        Pair("receiverBank", this.receiverBank),
        Pair("bankCode", this.receiverBankCode),
        Pair("sessionId", this.sessionID),
    )

    return NonCardTransactionEntity(
        amount = Money.parse("NGN ${amount}"),
        reference = this.reference,
        paymentChannelKey = "FUND_TRANSFER",
        date = date,
        terminalId = this.terminalId,
        merchantId = this.merchantId,
        merchantName = this.merchantName,
        merchantLocation = this.merchantLocation,
        transactionStatus = TransactionStatus.getStatus(this.responseCode) ?: TransactionStatus.Declined,
        transactionData = transactionData,
        appVersion = this.appVersion
    )
}

fun BillsPayment.toNonCardTransactionEntity(): NonCardTransactionEntity {

    val formattedDateTime = EXTERNAL_DATE_FORMATTER.format(this.date)

    val transactionData = mutableMapOf<String, String>(
        Pair("amount", amount),
        Pair("reference", this.reference),
        Pair("customerName", this.customerName),
        Pair("customerEmail", this.customerEmail),
        Pair("phoneNumber", this.customerPhone),
        Pair("date", formattedDateTime),
        Pair("appVersion", appVersion),
        Pair("responseCode", this.responseCode),
        Pair("paymentChannelKey", this.paymentChannelKey),
        Pair("agentId", this.agentId),
        Pair("responseMessage", this.responseMessage),
        Pair("responseCode", this.responseCode),
        Pair("serviceType", this.serviceType),
    )
    this.airtimeInfoData?.let {
        transactionData.put("provider", it.network)
        transactionData.put("customerPhoneNumber", it.phoneNumber)
        transactionData.put("name", it.customerName)
        transactionData.put("email", it.customerEmail)
        transactionData.put("transactionType", "airtime")
    }

    this.dataInfo?.let {
        transactionData.put("transactionType", "data")
        transactionData.put("provider", it.provider)
        transactionData.put("dataPlan", it.dataPlan)
        transactionData.put("customerPhoneNumber", it.phoneNumber)
        transactionData.put("name", it.customerName)
    }

    this.electricityInfoData?.let {
        transactionData.put("transactionType", "electricity")
        transactionData.put("provider", this.serviceProvider)
        transactionData.put("tokenAmount", it.tokenAmount)
        transactionData.put("meterNumber", it.meterNumber)
        transactionData.put("address", it.address)
        transactionData.put("powerUnits", it.amountOfPower)
        transactionData.put("tokenCode", it.tokenValue)
        transactionData.put("name", it.customerName)
        transactionData.put("email", it.customerEmail)
    }

    this.cableTvInfoData?.let {
        transactionData.put("transactionType", "cable")
        transactionData.put("provider", it.provider)
        transactionData.put("bouquet", it.bouquet)
        transactionData.put("totalAmount", it.totalAmount)
        transactionData.put("priceOption", it.priceOption)
        transactionData.put("accountName", it.accountName)
        transactionData.put("smartCardNumber", it.smartCardNumber)
        transactionData.put("email", it.customerEmail)
    }

    this.bettingInfo?.let {
        transactionData.put("transactionType", "betting")
        transactionData.put("provider", it.provider)
        transactionData.put("accountName", it.accountName)
        transactionData.put("accountNumber", it.accountNumber)
        transactionData.put("email", it.customerEmail)
    }

    this.ePinInfo?.let {
        transactionData.put("transactionType", "epin")
        transactionData.put("provider", it.provider)
        transactionData.put("bundle", it.bundle)
        transactionData.put("name", it.customerName)
        transactionData.put("email", it.customerEmail)
        transactionData.put("pinDataList", it.pinDataList)
    }




    return NonCardTransactionEntity(
        amount = Money.parse("NGN ${amount}"),
        reference = this.reference,
        paymentChannelKey = PaymentChannelKey.BILLS_PAYMENT,
        date = date,
        terminalId = this.terminalId,
        merchantId = this.merchantId,
        merchantName = "",
        merchantLocation = "",
        transactionStatus = TransactionStatus.getStatus(this.responseCode) ?: TransactionStatus.Declined,
        transactionData = transactionData,
        appVersion = this.appVersion
    )




}