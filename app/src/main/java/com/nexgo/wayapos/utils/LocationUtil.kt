package com.nexgo.wayapos.utils

import android.location.Location
import android.location.LocationManager
import androidx.annotation.RequiresPermission
import javax.inject.Inject

class LocationUtil @Inject constructor(
    private val locationService: LocationManager,
) {

    private val TIME = 30000L
    private val DISTANCE = 20f

    @RequiresPermission(anyOf = ["android.permission.ACCESS_COARSE_LOCATION", "android.permission.ACCESS_FINE_LOCATION"])
    fun getLocationUpdates(liveLocation: (Double?, Double?) -> Unit) {
        try {
            if (!locationService.isProviderEnabled(LocationManager.GPS_PROVIDER)) throw Exception("GPS is not enabled on this device")
            locationService.requestLocationUpdates(LocationManager.GPS_PROVIDER, TIME, DISTANCE) { location ->
                liveLocation(location.latitude, location.longitude)
            }
        } catch (ex: Exception) {
            ex.printStackTrace()
            liveLocation(null, null)
        }
    }

    @RequiresPermission(anyOf = ["android.permission.ACCESS_COARSE_LOCATION", "android.permission.ACCESS_FINE_LOCATION"])
    fun getLastKnownLocation(): Location? {
        return try {
            if (!locationService.isProviderEnabled(LocationManager.GPS_PROVIDER)) throw Exception("GPS is not enabled on this device")
            locationService.getLastKnownLocation(LocationManager.GPS_PROVIDER)
        } catch (ex: Exception) {
            ex.printStackTrace()
            null
        }
    }



}