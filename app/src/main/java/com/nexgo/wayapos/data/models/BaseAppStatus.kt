package com.nexgo.wayapos.data.models

enum class BaseAppStatus(val code: String) {
    SUCCESS("00"),
    FAILED("02"),
    CANCEL("03"),
    INVALID_FORMAT("04"),
    WRONG_PARAMETER("05"),
    TIMEOUT("06")
}