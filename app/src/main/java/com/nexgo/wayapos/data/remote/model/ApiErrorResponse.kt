package com.nexgo.wayapos.data.remote.model


import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class ApiErrorResponse(
    @SerialName("error")
    val error: Error?,
    @SerialName("message")
    val message: String?,
    @SerialName("requestId")
    val requestId: String?,
    @SerialName("success")
    val success: Boolean?,
    @SerialName("timestamp")
    val timestamp: String?
)