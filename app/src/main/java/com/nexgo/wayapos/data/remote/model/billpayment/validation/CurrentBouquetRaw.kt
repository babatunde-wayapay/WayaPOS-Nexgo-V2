package com.nexgo.wayapos.data.remote.model.billpayment.validation


import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class CurrentBouquetRaw(
    @SerialName("amount")
    val amount: Int?,
    @SerialName("items")
    val items: List<Item?>?
)