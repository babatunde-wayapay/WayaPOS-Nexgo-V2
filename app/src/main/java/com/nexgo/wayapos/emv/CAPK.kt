package com.nexgo.wayapos.emv


import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class CAPK(
    @SerialName("arithInd")
    val arithInd: Int?,
    @SerialName("capkIdx")
    val capkIdx: Int?,
    @SerialName("checkSum")
    val checkSum: String?,
    @SerialName("expireDate")
    val expireDate: String?,
    @SerialName("exponent")
    val exponent: String?,
    @SerialName("hashInd")
    val hashInd: Int?,
    @SerialName("modulus")
    val modulus: String?,
    @SerialName("rid")
    val rid: String?
)