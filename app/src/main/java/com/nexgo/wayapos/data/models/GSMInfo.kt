package com.nexgo.wayapos.data.models

data class GSMInfo(
    val timeStamp: Long,
    val active: Boolean,
    val networkType: Int,
    val mcc: Int?,
    val mnc: Int?,
    val lac: Int?,
    val cid: Int?,
    val psc: Int?,
    val rssi: Int?
)
