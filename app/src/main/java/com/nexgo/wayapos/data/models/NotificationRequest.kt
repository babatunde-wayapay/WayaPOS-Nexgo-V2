package com.nexgo.wayapos.data.models

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable


@Serializable
data class NotificationRequest(

    @SerialName("notification_code")
    private val notificationCode: String?,

    @SerialName("upstream")
    private val upstream: List<String>? = null,

    @SerialName("destination")
    private val destination: String?,

    @SerialName("synchronous")
    private val synchronous: String?,

    @SerialName("data")
    private val data: NotificationData?,

    @SerialName("extraInfo")
    private val extraInfo: ExtraInfo?,

    @SerialName("payment_type")
    private var paymentType: String = "CARD"

    ) {

    @Serializable
    data class NotificationData(
        @SerialName("trans_ref")
        private val transRef: String? = null,

        @SerialName("de1")
        private val de1: String? = null,

        @SerialName("de2")
        private val de2: String? = null,

        @SerialName("de3")
        private val de3: String? = null,

        @SerialName("de4")
        private val de4: String? = null,

        @SerialName("de7")
        private val de7: String? = null,

        @SerialName("de11")
        private val de11: String? = null,

        @SerialName("de12")
        private val de12: String? = null,

        @SerialName("de13")
        private val de13: String? = null,

        @SerialName("de14")
        private val de14: String? = null,

        @SerialName("de32")
        private val de32: String? = null,

        @SerialName("de37")
        private val de37: String? = null,

        @SerialName("de38")
        private val de38: String? = null,

        @SerialName("de39")
        private val de39: String? = null,

        @SerialName("de41")
        private val de41: String? = null,

        @SerialName("de42")
        private val de42: String? = null,

        @SerialName("de43")
        private val de43: String? = null,

        @SerialName("de59")
        private val de59: String? = null,

        @SerialName("de62")
        private val de62: String? = null,

        @SerialName("de102")
        private val de102: String? = null,

        @SerialName("cardholder")
        private val cardholder: String? = null,

        @SerialName("card_hash")
        private val cardHash: String? = null,

        @SerialName("app_version")
        private val appVersion: String? = null,

        @SerialName("currency")
        private val currency: String? = null,

        @SerialName("card_scheme")
        private val cardScheme: String? = null,

        @SerialName("request_type")
        private val requestType: String? = null,

        @SerialName("serial_number")
        private val serialNumber: String? = null,

        @SerialName("reversal_reason")
        private val reversalReason: String? = null,

        @SerialName("host_ip")
        private val hostIp: String? = null,

        @SerialName("host_port")
        private val hostPort: String? = null,

        private val processingTime: Long
    )

    @Serializable
    data class ExtraInfo(
        @SerialName("serial_number")
        private val serialNumber: String? = null,

        @SerialName("app_version")
        private val appVersion: String? = null,

        @SerialName("battery")
        private val battery: String? = null,

        @SerialName("paper")
        private val paper: String? = null,

        @SerialName("imsi")
        private val imsi: String? = null,

        @SerialName("latitude")
        private val latitude: String? = null,

        @SerialName("longitude")
        private val longitude: String? = null,

        @SerialName("cell_id")
        private val cellId: String? = null,

        @SerialName("lac")
        private val lac: String? = null,

        @SerialName("mcc")
        private val mcc: String? = null,

        @SerialName("mnc")
        private val mnc: String? = null,

        @SerialName("csq")
        private val csq: String? = null,
    )
}
