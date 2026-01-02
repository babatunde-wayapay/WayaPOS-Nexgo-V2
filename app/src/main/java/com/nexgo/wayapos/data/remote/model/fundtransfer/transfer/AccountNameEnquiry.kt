package com.nexgo.wayapos.data.remote.model.fundtransfer.transfer

import kotlinx.serialization.Serializable

@Serializable
data class AccountNameEnquiry(
    val accountNumber: String,
    val bankCode: String = ""
)
