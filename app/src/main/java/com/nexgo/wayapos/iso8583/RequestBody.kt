package com.nexgo.wayapos.iso8583



import com.nexgo.wayapos.core.postemplate.models.CardSlotType
import com.nexgo.wayapos.core.postemplate.models.TerminalInfo
import com.nexgo.wayapos.core.postemplate.models.TransactionInfo
import com.nexgo.wayapos.core.postemplate.models.TransactionType
import com.nexgo.wayapos.data.local.SessionManager
import com.nexgo.wayapos.utils.fromHexString
import com.nexgo.wayapos.utils.generateRandomNumber
import com.nexgo.wayapos.utils.isoAmountFromAmount
import org.jpos.iso.ISODate
import org.jpos.iso.ISOMsg
import java.util.*

object RequestBody {

    fun getDefaultBody(): ISOMsg {
        val date = Date()
        return ISOMsg().apply {
            set(7, ISODate.getDateTime(date))
            set(12, ISODate.getTime(date))
            set(13, ISODate.getDate(date))
        }
    }
//    fun createCallHomeRequestBody(sessionManager: SessionManager): ISOMsg {
//        return getDefaultBody().apply {
//            mti = CallHomeRepositoryImpl.MTI
//            set(3, CallHomeRepositoryImpl.processingCode)
//            set(11, getStan())
//            set(37, generateRandomNumber(12))
//            set(41, sessionManager.getTerminalID())
//            set(62, buildField62(sessionManager, BuildConfig.VERSION_NAME))
//        }
//    }
//
//    fun buildField62(sessionManager: SessionManager, appVersion: String): String {
//        val serialNo: String = sessionManager.getTerminalSerialNumber()
//        val paymentChannelMode = ""
//        val imsi = ""
//
//        val tags: MutableMap<String, String> = LinkedHashMap()
//        tags["01"] = serialNo
//        tags["09"] = appVersion
//        tags["10"] = paymentChannelMode
//        tags["11"] = appVersion
//        if (!TextUtils.isEmpty(imsi)) {
//            tags["12"] = imsi
//        }
//        return callHomeTlv(tags.toMap())
//    }
//
    fun getRequest(transactionInfo: TransactionInfo, sessionManager: SessionManager): ISOMsg {
        return ISOMsg().apply {
            mti = transactionInfo.transactionType.mti
            set(2, transactionInfo.cardInfo?.pan)
            set(3, transactionInfo.processingCodeFromInfo)
            set(4, isoAmountFromAmount(transactionInfo.amount))
            set(7, transactionInfo.dateTime)
            set(11, transactionInfo.stan)
            set(12, transactionInfo.transTimeHHmmss)
            set(13, transactionInfo.transDateDDMM)
            set(14, transactionInfo.cardInfo?.expiry?.take(4))
            set(22, transactionInfo.terminalInfo.posEntryMode)
            set(23, transactionInfo.cardInfo?.sequenceNumber?.padStart(3, '0'))
            set(25, transactionInfo.terminalInfo.posConditionCode)
            set(26, transactionInfo.terminalInfo.posPinCaptureCode)
            set(28, "C00000000")
            set(32, "111129")
            set(35, transactionInfo.cardInfo?.track2)
            set(37, transactionInfo.rrn)
            set(49, transactionInfo.terminalInfo.currencyCode)
            transactionInfo.cardInfo?.pinData?.takeIf { it.isNotBlank() }?.let { pinData ->
                set(52, pinData.trim().fromHexString())
            }
            set(55, transactionInfo.cardInfo?.iccData)
            set(59, "${transactionInfo.terminalInfo.terminalId}-${transactionInfo.terminalInfo.terminalSerialNumber}-${transactionInfo.rrn}")

            when (transactionInfo.cardInfo?.cardSlotType) {
                CardSlotType.ICC -> {
                    set(123, "510101511344101")
                }

                CardSlotType.RF -> {
                    set(123, "A11101713344101")
                }

                else -> Unit
            }

            setTerminalInfo(transactionInfo.terminalInfo)

            when (transactionInfo.transactionType) {
                TransactionType.PURCHASE -> {

                }
                TransactionType.PURCHASEWITHCB -> {
                    val field54 =
                        transactionInfo.accountType.codeAsString + "40" + transactionInfo.terminalInfo.currencyCode +
                                "D" + isoAmountFromAmount(transactionInfo.cashbackAmount)
                    set(54, field54)
                }
                TransactionType.REVERSAL -> {
                    set(3, "000000")
                    set(38, transactionInfo.responseInfo?.authCode)
                    set(56, "4021")
                    set(90, "0200${transactionInfo.stan}${transactionInfo.dateTime}${"111129".padStart(11, '0')}${"380011".padStart(11,'0')}")
                    set(95, isoAmountFromAmount(transactionInfo.amount) + "000000000000" + "D00000000D00000000")
                }
                TransactionType.REFUND -> {
                    set(56, "4000")
                }
                TransactionType.PREAUTH -> {
                    set(3, "600000")
                }
                TransactionType.PREAUTHCOMPLETE -> {
                    set(40, transactionInfo.cardInfo?.serviceCode)
                    set(90, "0200${transactionInfo.stan}${transactionInfo.dateTime}${"111129".padStart(11, '0')}${"380011".padStart(11,'0')}")
                }
                TransactionType.CASHADVANCE -> {
                    set(3, "010000")
                    set(40, transactionInfo.cardInfo?.serviceCode)
                }

                TransactionType.BALANCE -> Unit
            }

        }
    }

    private fun buildPOSData(transactionInfo: TransactionInfo): String {
        return PosData.fromTransactionInfo(transactionInfo).value
    }

    private fun getRRN(): String {
        return generateRandomNumber(12)
    }

    private fun ISOMsg.setTerminalInfo(terminalInfo: TerminalInfo) {
        set(18, terminalInfo.mcc)
        set(41, terminalInfo.terminalId)
        set(42, terminalInfo.merchantId)
        set(43, terminalInfo.merchantNameAndLocation)
        set(49, terminalInfo.currencyCode)
    }
}