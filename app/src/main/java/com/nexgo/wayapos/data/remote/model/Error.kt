package com.nexgo.wayapos.data.remote.model


import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class Error(
    @SerialName("code")
    val code: String?,
    @SerialName("details")
    val details: String?,
    @SerialName("field")
    val `field`: String?,
    @SerialName("message")
    val message: String?,
    @SerialName("suggestion")
    val suggestion: String?
)