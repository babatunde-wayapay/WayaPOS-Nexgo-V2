package com.nexgo.wayapos.data.remote.model.auth


import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class UserData(
    @SerialName("accessToken")
    val accessToken: String?,
    @SerialName("customerId")
    val customerId: String?,
    @SerialName("email")
    val email: String?,
    @SerialName("error")
    val error: String?,
    @SerialName("expiresIn")
    val expiresIn: Int?,
    @SerialName("firstName")
    val firstName: String?,
    @SerialName("lastName")
    val lastName: String?,
    @SerialName("message")
    val message: String?,
    @SerialName("refreshToken")
    val refreshToken: String?,
    @SerialName("requiresOtp")
    val requiresOtp: Boolean?,
    @SerialName("roles")
    val roles: List<String?>?,
    @SerialName("tokenType")
    val tokenType: String?,
    @SerialName("twoFactorEnabled")
    val twoFactorEnabled: Boolean?,
    @SerialName("userId")
    val userId: Int?,
    @SerialName("userType")
    val userType: String?
)