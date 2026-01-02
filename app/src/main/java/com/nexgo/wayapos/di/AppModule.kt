package com.nexgo.wayapos.di

import android.content.Context
import android.content.SharedPreferences
import android.location.LocationManager
import android.net.ConnectivityManager
import android.os.BatteryManager
import android.telephony.TelephonyManager
import com.nexgo.wayapos.core.postemplate.Pos
import com.nexgo.wayapos.core.postemplate.transaction.TransactionProcessor
import com.nexgo.wayapos.core.postemplate.transaction.TransactionProcessorImpl
import com.nexgo.wayapos.utils.AesCryptor
import com.nexgo.wayapos.utils.DesCryptor
import com.nexgo.wayapos.utils.ResourceManager
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import kotlinx.serialization.json.Json
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object AppModule {
    @Provides
    fun providesTransactionProcessor(pos: Pos): TransactionProcessor {
        return TransactionProcessorImpl(pos)
    }

    @Provides
    fun providesJson(): Json {
        return Json {
            isLenient = true
            ignoreUnknownKeys = true
        }
    }

    @Provides
    fun providesPreferences(@ApplicationContext context: Context): SharedPreferences {
        return context.getSharedPreferences("nexgo-prefs", Context.MODE_PRIVATE)
    }

    @Provides
    fun providesCryptor(): DesCryptor = DesCryptor()

    @Provides
    fun providesAesCryptor(): AesCryptor = AesCryptor()

    @Singleton
    @Provides
    fun providesTelephonyManager(@ApplicationContext context: Context): TelephonyManager {
        return context.getSystemService(Context.TELEPHONY_SERVICE) as TelephonyManager
    }

    @Singleton
    @Provides
    fun providesLocationManager(@ApplicationContext context: Context): LocationManager {
        return context.getSystemService(Context.LOCATION_SERVICE) as LocationManager
    }

    @Singleton
    @Provides
    fun providesConnectivityManager(@ApplicationContext context: Context): ConnectivityManager {
        return context.getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager
    }

    @Singleton
    @Provides
    fun providesBatteryManager(@ApplicationContext context: Context): BatteryManager {
        return context.getSystemService(Context.BATTERY_SERVICE) as BatteryManager
    }

    @Singleton
    @Provides
    fun providesResourceManager(@ApplicationContext context: Context): ResourceManager {
        return ResourceManager(context)
    }

}