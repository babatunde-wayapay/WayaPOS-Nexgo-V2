package com.nexgo.wayapos.utils

import android.os.BatteryManager
import javax.inject.Inject

class BatteryUtil @Inject constructor(
    private val batteryManager: BatteryManager
){

    fun getBatteryPercentage(): String {
        return batteryManager.getIntProperty(BatteryManager.BATTERY_PROPERTY_CAPACITY).toString()
    }

    fun isCharging(): Boolean {
        return batteryManager.isCharging
    }


}