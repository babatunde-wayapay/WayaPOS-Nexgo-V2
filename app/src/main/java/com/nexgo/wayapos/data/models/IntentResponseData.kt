package com.nexgo.wayapos.data.models

data class IntentResponseData<T>(
    val status: BaseAppStatus,
    val data: T? = null,
)