package com.nexgo.wayapos.data.remote.model.billpayment.validation


import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class BillPaymentValidationRequest(
    @SerialName("account_number")
    val accountNumber: String?,
    @SerialName("service_type")
    val serviceType: String?
)