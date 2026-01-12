package com.nexgo.wayapos.utils

import android.Manifest
import android.app.Activity
import android.content.Context
import android.content.pm.PackageManager
import android.telephony.CellInfoGsm
import android.telephony.CellInfoLte
import android.telephony.CellInfoWcdma
import android.telephony.TelephonyManager
import com.nexgo.wayapos.core.postemplate.models.TerminalInfo
import com.nexgo.wayapos.data.models.GSMInfo
import com.nexgo.wayapos.iso8583.RequestPackager
import org.jpos.iso.ISOCurrency
import org.jpos.iso.ISODate
import org.jpos.iso.ISOException
import org.jpos.iso.ISOMsg
import org.json.JSONObject
import timber.log.Timber
import java.io.IOException
import java.security.MessageDigest
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.math.pow

val TRANSFER_DATE_FORMATTER = SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault())

fun isoAmountFromAmount(amount: Double, minUnit: Int = 2): String {
    val minAmount = (amount * 10.0.pow(minUnit)).toLong()
    return "$minAmount".padStart(12, '0')
}

fun amountFromIsoAmount(amount: String): String {
    return amount.padStart(12, '0').let {
        it.take(10) + "." + it.takeLast(2)
    }.trimStart('0')
}

fun ByteArray.toHexString(): String {
    var str = ""
    for (element in this) {
        str += String.format("%02x", element)
    }
    return str.uppercase()
}

fun String.fromHexString(): ByteArray {
    val byteArray = ByteArray(length / 2)
    var s: String
    for (i in 0 until length / 2) {
        s = substring(i * 2, (i * 2) + 2)
        byteArray[i] = s.toInt(16).toByte()
    }
    return byteArray
}

fun String.toAscii(): String {
    var output = ""
    var s: String
    for (i in 0 until length / 2) {
        s = substring(i * 2, (i * 2) + 2)
        output += s.toInt(16).toChar()
    }
    return output
}

fun String.fromAscii(): String {
    var output = ""
    var s: String

    forEach { c ->
        s = c.code.toByte().toString(16)
        output += s
    }

    return output
}

fun ISOMsg.isApprovedCompletely(): Boolean = getValue(39) == "00"

/**
 * extracts the date and time from the iso msg and builds datetime in the format of yyyyMMddhhmmss
 * */
fun ISOMsg.getDateTime(): String {
    val date = Date()
    val yyyy = SimpleDateFormat("yyyy", Locale.getDefault()).format(date)
    val hhmmss = getString(12)
    val mMdd = getString(13)
    return yyyy + mMdd + hhmmss
}

fun getStan(): String {
    return SimpleDateFormat("HHmmss", Locale.getDefault()).format(Date())
}

fun binaryToDecimal(binary: Long): Int {
    var bin = binary
    var decimalNumber = 0
    var i = 0
    while (bin > 0) {
        decimalNumber += (2.0.pow(i++.toDouble()) * (bin % 10)).toInt()
        bin /= 10
    }
    return decimalNumber
}

fun binaryStringToHex(binary: String): String {
    return binary
        .reversed()
        .chunked(4)
        .map { it.padEnd(4, '0') }
        .reversed().joinToString("") { binaryToHex(it.reversed().toLong()) }
}

fun binaryToHex(binary: Long): String {
    val decimalNumber = binaryToDecimal(binary)
    var hexNumber = Integer.toHexString(decimalNumber)
    hexNumber = hexNumber.uppercase(Locale.getDefault())
    return hexNumber
}

fun Map<String, String>.toTerminalInfo(): TerminalInfo {
    Timber.d("xxxxxx terminal info map $this")

    return TerminalInfo(
        merchantId = get("03") ?: "",
        terminalId = "",
        currencyCode = get("05") ?: "",
        countryCode = get("06") ?: "",
        merchantNameAndLocation = get("52").orEmpty().padEnd(40),
        mcc = get("08") ?: "",
        pinEntryCapability = "",
        posConditionCode = "",
        posPinCaptureCode = "",
        panEntryMode = "",
        terminalCapability = "",
        terminalType = "",
        terminalSerialNumber = "",
        tmsMerchantNameAndLocation = ""
    )
}
//fun Map<String, String>.toTerminalParams(): TerminalParams {
//    return TerminalParams(
//        merchantId = get("03") ?: "",
//        terminalId = get("01") ?: "",
//        currencyCode = get("05") ?: "",
//        countryCode = get("06") ?: "",
//        merchantNameAndLocation = get("52") ?: "",
//        mcc = get("08") ?: ""
//    )
//}

fun parseParams(tlv: String): Map<String, String> {
    val hashMap = HashMap<String, String>()
    var str = tlv
    while (str.isNotEmpty()) {
        val tag = str.take(2)
        str = str.substring(2)
        val length = str.take(3).toInt()
        str = str.substring(3)
        val value = str.take(length)
        str = str.substring(length)
        hashMap[tag] = value
    }

    Timber.d("xxxxxx parseParams info map $hashMap")
    return hashMap
}

fun generateRandomHexNumber(length: Int): String {
    val max = "F".repeat(length).toLong(16)
    val random = (0..max).random()
    return random.toString(16).uppercase()
}

fun generateRandomNumber(length: Int): String {
    val max = "9".repeat(length).toLong()
    val random = (0..max).random()
    return "$random".padStart(length, '0')
}

fun Date.yyyyMMdd() = SimpleDateFormat("yyyyMMdd", Locale.getDefault()).format(Date())

fun Date.yyyyMMddHHmmss() = SimpleDateFormat("yyMMddHHmmss", Locale.getDefault()).format(Date())

fun buildClearPinBlock(pan: String, pin: String): String {
    val pt1 = ("0" + pin.length + pin).padEnd(16, 'F')
    val pt2 = pan.substring(3, pan.length - 1).padStart(16, '0')
    return xorHex(pt1, pt2)
}

fun xorHex(a: String, b: String): String {
    val chars = CharArray(a.length)
    for (i in chars.indices) {
        chars[i] = toHex(fromHex(a[i]) xor fromHex(b[i]))
    }
    return String(chars)
}

private fun fromHex(c: Char): Int {
    if (c in '0'..'9') {
        return c.code - '0'.code
    }
    if (c in 'A'..'F') {
        return c.code - 'A'.code + 10
    }
    if (c in 'a'..'f') {
        return c.code - 'a'.code + 10
    }
    throw IllegalArgumentException()
}

private fun toHex(nybble: Int): Char {
    require(!(nybble < 0 || nybble > 15))
    return "0123456789ABCDEF"[nybble]
}

fun callHomeTlv(tags: Map<String?, String?>): String {
    val stringBuilder = StringBuilder()
    var tlvData = ""
    for ((key, value) in tags) {
        if (value == null || value === "") { // check if value is null or empty
            continue
        }
        val lenValue = value.toString().length
        val len = String.format(Locale.US, "%03d", lenValue)
        tlvData = stringBuilder.append(key).append(len).append(value).toString()
    }
    return tlvData.uppercase(Locale.getDefault())
}

fun String?.maskCardSerial(): String {
    return this?.let {
        if (isNotBlank()) {
            val newValue = trim().replace(" ", "")
            val numOfAsterisks = newValue.length - 6 - 4
            val endIndex = newValue.length - 4
            newValue.replaceRange(startIndex = 6, endIndex = endIndex, "*".repeat(numOfAsterisks))
        } else {
            ""
        }
    } ?: ""
}

private fun convertDateToString(dateTime: String): String {
    val date = ISODate.parseISODate(dateTime)
    val dateFormat =
        SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault())
    return dateFormat.format(date)
}

fun convertISODateToDateyyyyMMddHHmmss(de7: String): String {
    val date = ISODate.parseISODate(de7)
    val dateFormat =
        SimpleDateFormat("yyyyMMddHHmmss", Locale.getDefault())
    return dateFormat.format(date)
}

fun getISOCurrencyCode(terminalInfo: TerminalInfo): String {
    return ISOCurrency.getCurrency(terminalInfo.currencyCode).alphaCode
}

//fun TransactionInfo.toCardTransactionResponse(): CardTransactionResponse {
//    return CardTransactionResponse(
//        statuscode = responseInfo?.responseCode,
//        message = getResponseMessage(responseInfo?.responseCode ?: ""),
//        terminalID = terminalInfo.terminalId,
//        rrn = rrn,
//        stan = stan,
//        amount = amount.toString(),
//        tipAmount = "0.0",
//        datetime = convertDateToString(dateTime),
//        authcode = responseInfo?.authCode,
//        cardHolderName = cardInfo?.cardHolderName,
//        maskedPan = cardInfo?.pan?.maskCardSerial(),
//        cardExpireDate = cardInfo?.expiry,
//        appLabel = cardInfo?.cardLabel,
//        aid = cardInfo?.aid,
//        posEntryMode = terminalInfo.posEntryMode,
//        nuban = accountType.codeAsString,
//        pinType = null,
//        cashBackAmount = cashbackAmount.toString(),
//        transactionType = transactionType.displayName,
//        merchantName = terminalInfo.tmsMerchantNameAndLocation.substringBefore("\n"),
//        merchantId = terminalInfo.merchantId,
//        merchantAddress = terminalInfo.tmsMerchantNameAndLocation.substringAfter("\n"),
//        merchantCategoryCode = terminalInfo.mcc,
//        bankName = null,
//        bankLogo = null,
//        ptsp = PTSP,
//        ptspContact = "",
//        footerMessage = "",
//        deviceSerialNumber = null,
//        baseAppVersion = null,
//        currency = getISOCurrencyCode(terminalInfo),
//    )
//}

//fun List<AccountType>.toSingleSelectionMenuItem(): List<SingleSelectionMenuItem> {
//    return map {
//        SingleSelectionMenuItem(
//            icon = R.drawable.ic_card,
//            title = it.displayName
//        )
//    }
//}

/**
 * Parse a packed ISOMsg into a Map<String, String>
 * */
fun parseResponse(data: String): Map<String, String> {
    val hashMap = hashMapOf<String, String>()
    try {
        val msg = ISOMsg()
        msg.packager = RequestPackager()
        msg.unpack(data.toByteArray())
        Timber.d("----ISO MESSAGE-----")
        hashMap["0"] = msg.mti
        Timber.d("  MTI : %s", msg.mti)
        for (i in 1..msg.maxField) {
            if (msg.hasField(i)) {
                hashMap[i.toString()] = msg.getString(i)
                Timber.d("    Field-" + i + " : " + msg.getString(i))
            }
        }
    } catch (e: ISOException) {
        Timber.w("Error: %s", e.message)
    } finally {
        Timber.d("--------------------")
    }

    Timber.d("Unpacked ISOMsg: $hashMap")

    return hashMap
}

fun getCellInfoFromTelephonyManager(
    telephonyManager: TelephonyManager,
    permissionUtil: PermissionUtil
): GSMInfo? {
    return if (permissionUtil.checkPermission(Manifest.permission.READ_PHONE_STATE)) {
        if (telephonyManager.allCellInfo.isNotEmpty()) {
            telephonyManager.allCellInfo.first()?.let { cellInfo ->
                when(cellInfo){
                    is CellInfoWcdma ->{
                        val cellInfoWcdmaIdentity = cellInfo.cellIdentity
                        cellInfo.cellIdentity

                        GSMInfo(
                            cellInfo.timeStamp,
                            cellInfo.isRegistered(),
                            telephonyManager.dataNetworkType,
                            cellInfoWcdmaIdentity.mcc,
                            cellInfoWcdmaIdentity.mnc,
                            cellInfoWcdmaIdentity
                                .lac,
                            cellInfoWcdmaIdentity.cid,
                            cellInfoWcdmaIdentity.psc,
                            cellInfo.cellSignalStrength.dbm
                        )
                    }
                    is CellInfoLte ->{
                        val cellInfoLteIdentity = cellInfo.cellIdentity
                        GSMInfo(
                            cellInfo.timeStamp,
                            cellInfo.isRegistered(),
                            telephonyManager.dataNetworkType,
                            cellInfoLteIdentity.mcc,
                            cellInfoLteIdentity.mnc,
                            cellInfoLteIdentity.tac,
                            cellInfoLteIdentity.ci,
                            cellInfoLteIdentity.pci,
                            cellInfo.cellSignalStrength.dbm
                        )
                    }
                    is CellInfoGsm ->{
                        val cellInfoGsmIdentity = cellInfo.cellIdentity
                        GSMInfo(
                            cellInfo.timeStamp,
                            cellInfo.isRegistered(),
                            telephonyManager.dataNetworkType,
                            cellInfoGsmIdentity.mcc,
                            cellInfoGsmIdentity.mnc,
                            cellInfoGsmIdentity.lac,
                            cellInfoGsmIdentity.cid,
                            cellInfoGsmIdentity.psc,
                            cellInfo.cellSignalStrength.dbm
                        )
                    }
                    else ->{
                        null
                    }
                }
            }
        } else {
            null
        }
    } else {
        null
    }
}

fun String?.convertToBoolean(defaultValue: Boolean = true): Boolean {
    if (isNullOrBlank()) {
        return defaultValue
    }

    return equals("1") || equals("true", ignoreCase = true)
}

fun String.convertToHashSet(filter: (String) -> Boolean = { true }): HashSet<String>? {
    if (isNullOrBlank()) {
        return null
    }

    trim()
    return split(",")
        .map { it.trim() }
        .filter(filter)
        .toHashSet()
}

fun String?.convertToFloat(): Float? {
    return this?.toFloatOrNull()
}

//fun isAutoReversalAdvised(sessionManager: SessionManager, responseCode: String?): Boolean {
//    if (sessionManager.getReversalCodes().isNullOrEmpty()) {
//        return IsoResponseConstants.DEFAULT_REVERSAL_CODES.contains(responseCode)
//    }
//
//    return sessionManager.getReversalCodes()?.contains(responseCode) ?: false
//}

fun Activity.getCallingAppName(): String {
    if (callingActivity == null) {
        Timber.w("No calling activity found for save call")
        return ""
    }
    val packageName = callingActivity?.packageName ?: ""
    Timber.d("Package Name {}%s", packageName)
    return try {
        val packageManager = packageManager
        val appInfo = packageManager.getApplicationInfo(packageName, PackageManager.GET_META_DATA)
        val packageInfo = packageManager.getPackageInfo(packageName, PackageManager.GET_META_DATA)
        val versionName = packageInfo.versionName

        Timber.d("VersionName{}%s", versionName)
        val appName = packageManager.getApplicationLabel(appInfo).toString()
        Timber.d("AppName{}%s", appName)

        "$appName $versionName"
    } catch (e: PackageManager.NameNotFoundException) {
        Timber.e(e)
        ""
    }
}

fun getStartOfToday(): String {
    return SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date())
}

fun getStartOfTodayInYyyyMmDd(): String {
    return SimpleDateFormat("yyyyMMdd000000", Locale.getDefault()).format(Date())
}

fun getEndOfTodayInYyyyMmDd(): String {
    return SimpleDateFormat("yyyyMMddHHmmss", Locale.getDefault()).format(Date())
}

fun Date.datetimeYyyyMmDdHhMmSs(): String {
    val dateFormat = SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault())
    return dateFormat.format(this)
}

/**
 * Gets the start of today's date and time in the format yyyy-MM-ddT00:00:00.000Z
 * */
fun Date.startOfDayInServerTime(): String {
    val dateFormat = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
    return dateFormat.format(this) + "T00:00:00.000Z"
}

/**
 * Gets the end of today's date and time in the format yyyy-MM-ddT23:59:59.000Z
 * */
fun Date.endOfDayInServerTime(): String {
    val dateFormat = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
    return dateFormat.format(this) + "T23:59:59.000Z"
}

@Suppress("UNCHECKED_CAST")
fun <T> JSONObject.safeGet(key: String): T? {
    return if (this.has(key)){
        get(key) as? T
    } else {
        null
    }
}

//fun HttpResponse.isSuccessful(): Boolean {
//    return status >= HttpStatusCode.OK && status <= HttpStatusCode.MultiStatus
//}

fun String.sha256(): String {
    val messageDigest = MessageDigest.getInstance("SHA-256")
    val hashBytes = messageDigest.digest(this.toByteArray())
    return hashBytes.joinToString("") { String.format("%02x", it) }
}

fun getJsonFromAssets(context: Context, fileName: String): String? {
    return try {
        context.assets.open(fileName).bufferedReader().use { it.readText() }
    } catch (ioException: IOException) {
        ioException.printStackTrace()
        null
    }
}