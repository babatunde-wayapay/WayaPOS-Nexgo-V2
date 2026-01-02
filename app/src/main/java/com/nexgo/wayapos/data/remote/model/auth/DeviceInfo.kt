package com.nexgo.wayapos.data.remote.model.auth


import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class DeviceInfo(
    @SerialName("deviceId")
    val deviceId: String?,
    @SerialName("deviceName")
    val deviceName: String?,
    @SerialName("deviceType")
    val deviceType: String?,
    @SerialName("ipAddress")
    val ipAddress: String?,
    @SerialName("os")
    val os: String?,
    @SerialName("version")
    val version: String?
)