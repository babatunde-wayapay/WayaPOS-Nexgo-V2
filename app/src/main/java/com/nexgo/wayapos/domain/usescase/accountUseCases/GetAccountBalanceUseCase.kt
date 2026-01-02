package com.nexgo.wayapos.domain.usescase.accountUseCases

import com.nexgo.wayapos.data.remote.model.fundtransfer.accountbalance.AccountBalanceResponse
import com.nexgo.wayapos.data.repositories.AccountRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import javax.inject.Inject

class GetAccountBalanceUseCase @Inject constructor(
    private val accountRepository: AccountRepository
) {
    suspend fun invoke(): Result<AccountBalanceResponse> =
        withContext(Dispatchers.IO) { accountRepository.getAccountBalance() }
}