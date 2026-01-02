package com.nexgo.wayapos.data.remote.model.fundtransfer.accountbalance


import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class AccountBalanceData(
    @SerialName("AccountType")
    val accountType: String?,
    @SerialName("AvailableBalance")
    val availableBalance: String?,
    @SerialName("LedgerBalance")
    val ledgerBalance: String?,
    @SerialName("WithdrawableBalance")
    val withdrawableBalance: String?
)