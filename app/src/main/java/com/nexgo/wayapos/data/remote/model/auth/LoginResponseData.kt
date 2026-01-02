package com.nexgo.wayapos.data.remote.model.auth


import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class LoginResponseData(
    @SerialName("data")
    val `data`: UserData?,
    @SerialName("message")
    val message: String?,
    @SerialName("success")
    val success: Boolean?,
    @SerialName("terminal")
    val terminal: String? = null,
    @SerialName("timestamp")
    val timestamp: String?
)