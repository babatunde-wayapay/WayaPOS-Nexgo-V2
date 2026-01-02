package com.nexgo.wayapos.service

import android.Manifest
import android.annotation.SuppressLint
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.Intent
import android.content.pm.PackageManager
import android.content.pm.ServiceInfo
import android.os.Build
import android.os.IBinder
import androidx.core.app.ActivityCompat
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import com.hivemq.client.mqtt.MqttClientState
import com.hivemq.client.mqtt.mqtt3.Mqtt3AsyncClient
import com.nexgo.wayapos.MainActivity
import com.nexgo.wayapos.R
import com.nexgo.wayapos.data.local.SessionManager
import dagger.hilt.android.AndroidEntryPoint
import jakarta.inject.Inject
import kotlinx.coroutines.CoroutineExceptionHandler
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.launch
import kotlinx.serialization.json.Json
import timber.log.Timber
import java.nio.charset.Charset

@AndroidEntryPoint
class MqttTransactionService: Service() {

    @Inject
    lateinit var client: Mqtt3AsyncClient

    @Inject
    lateinit var json: Json

    @Inject
    lateinit var sessionManager: SessionManager


    private val coroutineExceptionHandler =
        CoroutineExceptionHandler { coroutineContext, throwable ->
            Timber.e("Caught in $coroutineContext", throwable)
        }


    private val job = SupervisorJob()
    private val serviceScope = CoroutineScope(Dispatchers.IO + job + coroutineExceptionHandler)


    override fun onCreate() {
        super.onCreate()
        createNotificationChannel()
    }


    private fun createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                FOREGROUND_SERVICE_CHANNEL_ID,
                "MQTT Background Service",
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = "Keeps the POS terminal connected to the broker"
            }
            val manager = getSystemService(NotificationManager::class.java)
            manager.createNotificationChannel(channel)
        }
    }

    private fun createForegroundService() {
        // 2. Build and start foreground immediately
        val notification = NotificationCompat.Builder(this, FOREGROUND_SERVICE_CHANNEL_ID)
            .setContentTitle("POS Active")
            .setSilent(true)
            .setContentText("Listening for transactions...")
            .setSmallIcon(R.drawable.wayaposlogoend) // Use a standard system icon for testing
            .setPriority(NotificationCompat.PRIORITY_LOW)
            .build()

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            // Include foregroundServiceType for Android 10+ (and especially 14+)
            startForeground(FOREGROUND_SERVICE_NOTIFICATION_ID, notification, ServiceInfo.FOREGROUND_SERVICE_TYPE_DATA_SYNC)
        } else {
            startForeground(FOREGROUND_SERVICE_NOTIFICATION_ID, notification)
        }
    }
    @SuppressLint("NewApi")
    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        Timber.d("Starting Remote Command Service")


        createForegroundService()

        serviceScope.launch {
            try {
                if (client.state == MqttClientState.DISCONNECTED)
                {
                    Timber.d("Connecting to MQTT current state: ${client.state}")
                    client
                        .connectWith()
                        .cleanSession(false)
                        .keepAlive(60)
                        .send().whenComplete { mptt3Ack, connectionError ->
                            if (connectionError != null) {
                                Timber.e(connectionError)
                                //showAndUpdateForegroundServiceNotification("Connection Error", true)
                            } else {
                                Timber.d("MQTT conn OK: $mptt3Ack")
                                subscribeToTerminalTopic(client)
                                //showAndUpdateForegroundServiceNotification("Running", true)
                            }
                        }
                } else if (client.state == MqttClientState.CONNECTED) {
                    showAndUpdateForegroundServiceNotification("Running", true)
                }
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }

        return START_STICKY
    }

    @SuppressLint("NewApi")
    private fun subscribeToTerminalTopic(client: Mqtt3AsyncClient) {
        val topic = "pos/notifications/${sessionManager.getTerminalIDFromLogin()}"
        Timber.d(topic)
        client.subscribeWith()
            .topicFilter(topic)
            .callback{ publish ->
                val transactionPayload = publish.payloadAsBytes.toString(Charset.defaultCharset())
                Timber.d(
                    "Topic: ${publish.topic} Payload: $transactionPayload"
                )

                sendNotification(
                    ACTION_NOTIFICATION_ID,
                    transactionPayload,
                )
            }.send()
            .whenComplete { mqtt3SubAck, throwable ->
                if (throwable != null) {
                    Timber.e(throwable)
                } else {
                    Timber.d("Subscription success $mqtt3SubAck")
                }
            }
    }



    private fun showAndUpdateForegroundServiceNotification(
        contentText: String = "",
        isNotificationUpdate: Boolean = false
    ) {

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val notificationIntent = Intent(this, MainActivity::class.java).apply {
                flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
            }
            val pendingIntent = PendingIntent.getActivity(
                this,
                0,
                notificationIntent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
            )

            val builder = NotificationCompat.Builder(this, FOREGROUND_SERVICE_CHANNEL_ID)
                .setContentTitle("Transaction Service")
                .setSmallIcon(R.drawable.wayaposlogoend)
                .setContentIntent(pendingIntent)
                .setSilent(true)
                .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            if (contentText.isNotEmpty()) {
                builder.setContentText(contentText)
            }

            if (isNotificationUpdate) {
                val notificationManager = getSystemService(NOTIFICATION_SERVICE) as NotificationManager
                notificationManager.notify(FOREGROUND_SERVICE_NOTIFICATION_ID, builder.build())
            } else {
                createForegroundService()
            }
        }

    }

    private fun sendNotification(
        notificationId: Int,
        content: String,
        allowOnGoing: Boolean = false
    ) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            // Create the NotificationChannel.
            val name = "Transaction Service Notification"
            val descriptionText = "Notification for incoming transfers"
            val importance = NotificationManager.IMPORTANCE_DEFAULT
            val mChannel = NotificationChannel(CHANNEL_ID, name, importance)
            mChannel.description = descriptionText
            val notificationManager = getSystemService(NOTIFICATION_SERVICE) as NotificationManager
            notificationManager.createNotificationChannel(mChannel)
        }

        val builder = NotificationCompat.Builder(this, CHANNEL_ID)
            .setSmallIcon(R.drawable.wayaposlogo)
            .setContentTitle("Transaction Service")
            .setSilent(true)
            .setContentText(content)
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .setOngoing(allowOnGoing)

        with(NotificationManagerCompat.from(this)) {
            if (ActivityCompat.checkSelfPermission(
                    this@MqttTransactionService,
                    Manifest.permission.POST_NOTIFICATIONS
                ) != PackageManager.PERMISSION_GRANTED
            ) {
                val mainActivityIntent = Intent(applicationContext, MainActivity::class.java)
                applicationContext.startActivity(mainActivityIntent)
                return
            }
            notify(notificationId, builder.build())
        }
    }

    private fun createForegroundServiceNotificationChannel() {
        val name = "Transaction Service Notification"
        val descriptionText = "Notification for incoming transfers"
        val importance = NotificationManager.IMPORTANCE_DEFAULT
        val mChannel = NotificationChannel(CHANNEL_ID, name, importance)
        mChannel.description = descriptionText
        val notificationManager = getSystemService(NOTIFICATION_SERVICE) as NotificationManager
        notificationManager.createNotificationChannel(mChannel)
    }


    override fun onBind(p0: Intent?): IBinder? = null

    @SuppressLint("NewApi")
    override fun onDestroy() {
        Timber.d("Remote Command service Destroyed")
        serviceScope.cancel()
        val disconnectFuture = client.disconnect()
        disconnectFuture.whenComplete { _, disconnectError ->
            if (disconnectError != null) {
                Timber.d("MQTT client disconnect successful")
            } else {
                Timber.d("MQTT client disconnect failed")
            }
        }
    }

    companion object {
        const val CHANNEL_ID = "TRANSACTION_NOTIFICATION_CHANNEL"
        const val FOREGROUND_SERVICE_CHANNEL_ID = "FOREGROUND_SERVICE_CHANNEL"
        const val FOREGROUND_SERVICE_NOTIFICATION_ID = 110
        const val ACTION_NOTIFICATION_ID = 100
    }

}