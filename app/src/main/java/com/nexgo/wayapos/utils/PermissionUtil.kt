package com.nexgo.wayapos.utils

import android.app.Activity
import android.content.Context
import android.content.pm.PackageManager
import androidx.core.app.ActivityCompat
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject

class PermissionUtil @Inject constructor(
    @ApplicationContext private val applicationContext: Context
) {

    fun checkPermission(permission: String): Boolean {
        return applicationContext.checkSelfPermission(permission) == PackageManager.PERMISSION_GRANTED
    }

    fun checkPermission(permission: String, work: () -> Unit) {
        if (applicationContext.checkSelfPermission(permission) == PackageManager.PERMISSION_GRANTED) {
            work()
        }
    }

    fun checkIfAny(permission: String): Boolean {
        return applicationContext.checkSelfPermission(permission) == PackageManager.PERMISSION_GRANTED
    }

    fun checkIfAll(vararg permissions: String): Boolean {
        permissions.forEach { permission ->
            if (applicationContext.checkSelfPermission(permission) != PackageManager.PERMISSION_GRANTED) {
                return false
            }
        }

        return true
    }

    fun shouldShowPermissionRationaleForAny(activity: Activity, vararg permissions: String): Boolean {
        permissions.forEach { permission ->
            if (ActivityCompat.shouldShowRequestPermissionRationale(activity, permission)) return true
        }

        return false
    }


}