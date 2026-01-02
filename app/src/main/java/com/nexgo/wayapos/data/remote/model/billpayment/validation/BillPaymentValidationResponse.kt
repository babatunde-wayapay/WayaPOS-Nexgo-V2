package com.nexgo.wayapos.data.remote.model.billpayment.validation


import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class BillPaymentValidationResponse(
    @SerialName("code")
    val code: String?,
    @SerialName("data")
    val validationData: ValidationData? = null,
    @SerialName("message")
    val message: String?,
    @SerialName("status")
    val status: String?
)