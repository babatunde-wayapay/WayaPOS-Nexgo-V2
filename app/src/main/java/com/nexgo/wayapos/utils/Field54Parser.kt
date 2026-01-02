package com.nexgo.wayapos.utils

import timber.log.Timber

class Field54Parser(private val field54: String) {

    fun parse(): Map<String, String> {
        val map = mutableMapOf<String, String>()
        var s = field54
        var accType: String
        var amountType: String
        var currencyCode: String
        var amountPrefix: String
        var amount: String
        try {
            while (s.isNotEmpty()) {
                accType = s.take(2)
                s = s.substring(2)
                amountType = s.take(2)
                s = s.substring(2)
                currencyCode = s.take(3)
                s = s.substring(3)
                amountPrefix = s.take(1)
                s = s.substring(1)
                amount = s.take(12)
                s = s.substring(12)
                map[amountType] = amountPrefix + amount
            }
        } catch (e: Exception) {
            Timber.e(e)
        }
        return map
    }

    private fun getAccountBalance(): String {
        return parse()["02"] ?: "C000000000000"
    }

    fun getAccountBalanceIn2dp(): String {
        val balance = getAccountBalance()
        val isNegative = balance.startsWith('D', true)
        val amount = balance.takeLast(12)
        val twoDpAmount = amountFromIsoAmount(amount)
        return buildString {
            if (isNegative){
                append('-')
            }
            append(twoDpAmount)
        }
    }
}