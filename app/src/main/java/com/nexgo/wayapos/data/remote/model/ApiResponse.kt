package com.nexgo.wayapos.data.remote.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class ApiResponse<T>(
    val success: Boolean,
    @SerialName("data")
    val data: T?, // T is the generic type for the InnerResponse<AccountDetails>
    val message: String,
    val timestamp: String,
    val requestId: String
)

@Serializable
data class InnerResponse<T>(
    val success: Boolean,
    val message: String,
    @SerialName("data")
    val innerResponseData: T?, // T is the generic type for the actual payload (e.g., AccountDetails)
    val timestamp: String,
    val error: Error? // Use Any? or String? depending on expected error type
)


@Serializable
data class InnerDataResponse<T>(
    val status: String,
    val code: String?,
    val message: String?,
    @SerialName("data")
    val responseData: T? = null, // T is the generic type for the actual payload (e.g., AccountDetails)
)




