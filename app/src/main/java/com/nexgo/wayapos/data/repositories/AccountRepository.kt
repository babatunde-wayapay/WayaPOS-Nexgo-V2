package com.nexgo.wayapos.data.repositories

import com.nexgo.wayapos.data.remote.model.fundtransfer.accountbalance.AccountBalanceResponse
import com.nexgo.wayapos.data.remote.model.fundtransfer.accounthistory.AccountTransactionHistoryResponse

interface AccountRepository {
    suspend fun getAccountBalance(): Result<AccountBalanceResponse>

    suspend fun getAccountTransactionHistory( fromDate: String, toDate: String): Result<AccountTransactionHistoryResponse>


}