package com.nexgo.wayapos

import android.app.Application
import com.nexgo.common.LogUtils
import com.nexgo.oaf.apiv3.APIProxy
import com.nexgo.oaf.apiv3.DeviceEngine
import dagger.hilt.android.HiltAndroidApp
import kotlinx.coroutines.flow.MutableStateFlow
import timber.log.Timber

@HiltAndroidApp
class WayaPosApplication: Application() {

    companion object {
        private lateinit var instance: WayaPosApplication

        fun getInstance(): WayaPosApplication = instance

    }

    @Volatile
    private var _deviceEngine: DeviceEngine? = null
    val deviceEngine: DeviceEngine? get() = _deviceEngine

    override fun onCreate() {
        super.onCreate()
        instance = this
        _deviceEngine = APIProxy.getDeviceEngine(this)

        if (BuildConfig.DEBUG) {
            Timber.plant(
                Timber.DebugTree()
            )

            try {
                //enable below lines to capture the EMV logs
                _deviceEngine?.getEmvHandler2("app2")?.emvDebugLog(true)
                LogUtils.setDebugEnable(true)
            } catch (e: Exception) {
                Timber.e(e)
            }
        }
    }

}

object MoreFunState {
    val isInitialized: MutableStateFlow<Boolean?> = MutableStateFlow(null)
}