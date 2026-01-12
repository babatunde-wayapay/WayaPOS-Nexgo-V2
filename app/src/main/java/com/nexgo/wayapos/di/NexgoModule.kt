package com.nexgo.wayapos.di

import com.nexgo.oaf.apiv3.DeviceEngine
import com.nexgo.oaf.apiv3.device.printer.Printer
import com.nexgo.oaf.apiv3.emv.EmvHandler2
import com.nexgo.wayapos.WayaPosApplication
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object NexgoModule {
    @Provides
    @Singleton
    fun provideDeviceEngine(): DeviceEngine {
        return checkNotNull( WayaPosApplication.getInstance().deviceEngine) {
            "DeviceServiceEngine is null — ensure DeviceManager is initialized first."
        }
    }

    @Provides
    @Singleton
    fun provideEmvHandler(deviceEngine: DeviceEngine): EmvHandler2 {
        return deviceEngine.getEmvHandler2("app2")
    }

    @Provides
    @Singleton
    fun providePrinter(deviceEngine: DeviceEngine): Printer {
        return deviceEngine.printer
    }
}