package com.nexgo.wayapos.data.remote.model.billpayment.validation


import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class ValidationData(
    @SerialName("user")
    val user: User?
)