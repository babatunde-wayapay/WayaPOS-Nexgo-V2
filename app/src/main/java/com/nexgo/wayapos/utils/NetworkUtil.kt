package com.nexgo.wayapos.utils

import android.net.ConnectivityManager
import android.os.Build
import android.telephony.TelephonyManager
import javax.inject.Inject

class NetworkUtil @Inject constructor(
    private val connectivityManager: ConnectivityManager,
    private val telephonyManager: TelephonyManager
) {

    fun getImsiFromNetworkType(): String {

        val networkInfo = connectivityManager.activeNetworkInfo

        if (networkInfo == null || !networkInfo.isConnected()) {
            return "unknown"
        }

        return when (networkInfo.getType()) {
            ConnectivityManager.TYPE_MOBILE -> "mobile" // return IMSI
            ConnectivityManager.TYPE_ETHERNET -> "ethernet"
            ConnectivityManager.TYPE_WIFI -> "wifi"
            else -> "unknown"
        }

    }

    fun getSignalStrength(): String {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
            telephonyManager.signalStrength?.cellSignalStrengths?.first()?.dbm.toString()
        } else {
            "NA"
        }
    }


}