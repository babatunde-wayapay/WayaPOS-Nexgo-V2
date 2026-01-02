package com.nexgo.wayapos.core.postemplate.models

import android.annotation.SuppressLint
import kotlinx.serialization.Serializable
import org.jpos.iso.ISOCurrency

@SuppressLint("UnsafeOptInUsageError")
@Serializable
data class TerminalInfo(
    var terminalId: String,
    var merchantId: String,
    var merchantNameAndLocation: String,
    var tmsMerchantNameAndLocation: String,
    var mcc: String,
    var currencyCode: String,
    var countryCode: String,
    var panEntryMode: String,
    var pinEntryCapability: String,
    var posPinCaptureCode: String,
    var posConditionCode: String,
    var terminalCapability: String?,
    var terminalType: String?,
    val terminalSerialNumber: String
) {
    val posEntryMode get() = panEntryMode + pinEntryCapability
    val currency get() = ISOCurrency.getCurrency(currencyCode).alphaCode
}