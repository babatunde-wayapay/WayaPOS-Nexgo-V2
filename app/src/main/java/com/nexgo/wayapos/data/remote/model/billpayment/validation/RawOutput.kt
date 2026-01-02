package com.nexgo.wayapos.data.remote.model.billpayment.validation


import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class RawOutput(
    @SerialName("accountStatus")
    val accountStatus: String?,
    @SerialName("customerNumber")
    val customerNumber: Int?,
    @SerialName("customerType")
    val customerType: String?,
    @SerialName("dueDate")
    val dueDate: String?,
    @SerialName("firstName")
    val firstName: String?,
    @SerialName("invoicePeriod")
    val invoicePeriod: Int?,
    @SerialName("lastName")
    val lastName: String?
)