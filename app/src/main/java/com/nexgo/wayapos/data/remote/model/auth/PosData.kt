package com.nexgo.wayapos.data.remote.model.auth


import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class PosData(
    @SerialName("accessToken")
    val accessToken: String?,
    @SerialName("canTransact")
    val canTransact: Boolean?,
    @SerialName("customerId")
    val customerId: String?,
    @SerialName("dailyTransactionLimit")
    val dailyTransactionLimit: Double?,
    @SerialName("expiresIn")
    val expiresIn: Int?,
    @SerialName("lastLoginAt")
    val lastLoginAt: String?,
    @SerialName("maxTransactionAmount")
    val maxTransactionAmount: Double?,
    @SerialName("merchantId")
    val merchantId: String?,
    @SerialName("refreshToken")
    val refreshToken: String?,
    @SerialName("serialNumber")
    val serialNumber: String?,
    @SerialName("status")
    val status: String?,
    @SerialName("terminalId")
    val terminalId: String?,
    @SerialName("terminalIdentifier")
    val terminalIdentifier: String?,
    @SerialName("terminalName")
    val terminalName: String?,
    @SerialName("tokenIssuedAt")
    val tokenIssuedAt: String?,
    @SerialName("tokenType")
    val tokenType: String?,
    @SerialName("userEmail")
    val userEmail: String?,
    @SerialName("userId")
    val userId: Int?,
    @SerialName("userName")
    val userName: String?
)