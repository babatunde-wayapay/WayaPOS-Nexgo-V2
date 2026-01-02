package com.nexgo.wayapos.domain.usescase.accountUseCases

import com.nexgo.wayapos.domain.usescase.BaseUseCase
import com.nexgo.wayapos.data.remote.model.fundtransfer.accounthistory.AccountTransactionHistoryResponse
import com.nexgo.wayapos.data.remote.model.fundtransfer.transfer.AccountHistoryQuery
import com.nexgo.wayapos.data.repositories.AccountRepository
import javax.inject.Inject

class GetAccountTransactionHistoryUseCase @Inject constructor(
    private val accountRepository: AccountRepository
): BaseUseCase<AccountHistoryQuery, Result<AccountTransactionHistoryResponse>> {
    override suspend fun invoke(input: AccountHistoryQuery): Result<AccountTransactionHistoryResponse> {
        return accountRepository.getAccountTransactionHistory(
            fromDate = input.fromDate,
            toDate = input.toDate
        )
    }
}