package com.nexgo.wayapos.data.models

import kotlinx.serialization.Serializable

@Serializable
data class RequestData(
    val amount: String? = null,
    val cashBackAmount: String? = null,
    val tipAmount: String? = null,
    val transType: String? = null,
    val transactionReference: String? = null,
    val schemeType: String? = null,
    val action: String? = null,
    val print: String? = null,
    val stan: String? = null,
    val rrn: String? = null,
    var callingApp: String = "",
)

sealed interface RequestDataFields {
    @Serializable
    data class CardRequestData(
        val amount: String? = null,
        val cashBackAmount: String? = null,
        val tipAmount: String? = null,
        val transType: String? = null,
        val transactionReference: String? = null,
        val schemeType: String? = null,
        val action: String? = null,
        val print: String? = null,
        val stan: String? = null,
        val rrn: String? = null,
        var callingApp: String = "",
    ) : RequestDataFields

    @Serializable
    data class NqrRequestData(
        val amount: Double,
        val reference: String? = null,
        val callingApp: String = "",
    ): RequestDataFields

}