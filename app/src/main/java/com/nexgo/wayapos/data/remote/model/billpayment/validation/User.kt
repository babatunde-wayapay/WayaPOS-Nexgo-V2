package com.nexgo.wayapos.data.remote.model.billpayment.validation


import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class User(
    @SerialName("accountNumber")
    val accountNumber: String?,
    @SerialName("address")
    val address: String?,
    @SerialName("currentBouquet")
    val currentBouquet: String?,
    @SerialName("currentBouquetRaw")
    val currentBouquetRaw: CurrentBouquetRaw?,
    @SerialName("district")
    val district: String?,
    @SerialName("dueDate")
    val dueDate: String?,
    @SerialName("errorMessage")
    val errorMessage: String?,
    @SerialName("minimumAmount")
    val minimumAmount: Double?,
    @SerialName("name")
    val name: String?,
    @SerialName("outstandingBalance")
    val outstandingBalance: Int?,
    @SerialName("rawOutput")
    val rawOutput: RawOutput?
)