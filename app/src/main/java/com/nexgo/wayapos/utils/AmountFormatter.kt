package com.nexgo.wayapos.utils

import org.jpos.iso.ISOCurrency
import java.text.DecimalFormat

object AmountFormatter {

    private const val DEFAULT_CURRENCY_CODE = "566"

    fun formatIsoAmount(amount: String?): String {
        if (amount.isNullOrEmpty()) {
            return "";
        }
        val amt = ISOCurrency.convertFromIsoMsg(amount, DEFAULT_CURRENCY_CODE);
        val decimalFormat = DecimalFormat("0.00");
        return decimalFormat.format(amt);
    }

    fun format(amount: String): String {
        val doubleMinAmount = amount.toDoubleOrNull() ?: 0.0
        val bigAmount = doubleMinAmount / 100.00
        return String.format("%,.2f", bigAmount)
    }

    fun roundOff(amount: Double): String {
        return String.format("%,.2f", amount)
    }
}