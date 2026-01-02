package com.nexgo.wayapos.di

import android.content.Context
import androidx.room.Room
import com.hivemq.client.mqtt.MqttClient
import com.hivemq.client.mqtt.MqttClientBuilder
import com.nexgo.wayapos.data.local.SessionManager
import com.nexgo.wayapos.data.local.TransactionDataConverters
import com.nexgo.wayapos.data.local.WayaPosDatabase
import com.nexgo.wayapos.data.local.dao.NonCardTransactionDao
import com.nexgo.wayapos.data.local.dao.TransactionDao
import com.nexgo.wayapos.data.remote.api.AuthInterceptor
import com.nexgo.wayapos.data.remote.api.WayaPOSApi
import com.nexgo.wayapos.utils.Constants.STAGING_BASE_URL
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import kotlinx.serialization.json.Json
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.kotlinx.serialization.asConverterFactory
import timber.log.Timber
import java.util.UUID
import java.util.concurrent.TimeUnit
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object DataModule {

    @Singleton
    @Provides
    fun providesTransactionDataConverters(json: Json): TransactionDataConverters {
        return TransactionDataConverters(json)
    }

    @Singleton
    @Provides
    fun providesDb(@ApplicationContext appContext: Context, transactionDataConverters: TransactionDataConverters): WayaPosDatabase {
        return Room.databaseBuilder(
            appContext,
            WayaPosDatabase::class.java,
            "wayapos-nexgo-db"
        )
            .addTypeConverter(transactionDataConverters)
            .build()
    }

    @Singleton
    @Provides
    fun providesTransactionDao(db: WayaPosDatabase): TransactionDao {
        return db.transactionDao()
    }

    @Singleton
    @Provides
    fun providesNonCardTransactionDao(db: WayaPosDatabase): NonCardTransactionDao {
        return db.nonCardTransactionDao()
    }

    @Provides
    @Singleton
    fun provideOkHttpClient(sessionManager: SessionManager): OkHttpClient {
        val interceptor = HttpLoggingInterceptor().also {
            it.setLevel(HttpLoggingInterceptor.Level.BODY)
        }

        return OkHttpClient.Builder()
            .connectTimeout(60, TimeUnit.SECONDS)
            .readTimeout(60, TimeUnit.SECONDS)
            .addInterceptor(interceptor)
            .addInterceptor(AuthInterceptor(sessionManager = sessionManager))
            .build()
    }

    @Provides
    @Singleton
    fun provideRetrofit(okHttpClient: OkHttpClient): Retrofit {
        val networkJson = Json { ignoreUnknownKeys = true }
        return Retrofit.Builder()
            .baseUrl(STAGING_BASE_URL)
            .client(okHttpClient)
            .addConverterFactory(networkJson.asConverterFactory("application/json".toMediaType())) // should add it at last
            .build()
    }

    @Provides
    @Singleton
    fun provideWayaPosApi(retrofit: Retrofit): WayaPOSApi {
        return retrofit.create(WayaPOSApi::class.java)
    }

    @Provides
    fun providesHiveBuilder(): MqttClientBuilder {
        return MqttClient.builder()
            .identifier(UUID.randomUUID().toString())
            .serverHost("mqtt.wayapos.ng")
            .serverPort(1883)
    }

    @Provides
    fun provideQTT3AsyncHiveClient(clientBuilder: MqttClientBuilder) =
        clientBuilder
            .useMqttVersion3()
            .automaticReconnectWithDefaultConfig()
            .addConnectedListener {
                Timber.d("MQTT connected")
            }
            .addDisconnectedListener {
                Timber.d("MQTT disconnected")
            }
            .buildAsync()

}