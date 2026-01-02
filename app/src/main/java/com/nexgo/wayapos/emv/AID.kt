package com.nexgo.wayapos.emv

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class AID(
    @SerialName("aid")
    val aid: String?,
    @SerialName("appVerNum")
    val appVerNum: String?,
    @SerialName("asi")
    val asi: Int?,
    @SerialName("contactlessCvmLimit")
    val contactlessCvmLimit: Long?,
    @SerialName("contactlessFloorLimit")
    val contactlessFloorLimit: Long?,
    @SerialName("contactlessTransLimit")
    val contactlessTransLimit: Long?,
    @SerialName("ddol")
    val dDOL: String?,
    @SerialName("floorLimit")
    val floorLimit: Long?,
    @SerialName("maxTargetPercent")
    val maxTargetPercent: Int?,
    @SerialName("onlinePinCap")
    val onlinePinCap: Int?,
    @SerialName("tacDefault")
    val tacDefault: String?,
    @SerialName("tacDenial")
    val tacDenial: String?,
    @SerialName("tacOnline")
    val tacOnline: String?,
    @SerialName("targetPercent")
    val targetPercent: Int?,
    @SerialName("threshold")
    val threshold: Long?,
    @SerialName("transLimit")
    val transLimit: Long?
)
