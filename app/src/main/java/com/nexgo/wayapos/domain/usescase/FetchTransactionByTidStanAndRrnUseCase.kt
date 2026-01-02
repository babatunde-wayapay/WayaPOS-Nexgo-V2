package com.nexgo.wayapos.domain.usescase

import com.nexgo.wayapos.core.postemplate.models.TransactionInfo
import com.nexgo.wayapos.data.repositories.TransactionRepository
import com.nexgo.wayapos.data.toTransactionInfo
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import javax.inject.Inject

class FetchTransactionByTidStanAndRrnUseCase @Inject constructor(
    private val transactionRepository: TransactionRepository
) {
    suspend fun invoke(tid: String, stan: String, rrn: String): TransactionInfo? =
        withContext(Dispatchers.IO) {
            transactionRepository.getTransactionEntityByTidRrnAndStan(tid, rrn, stan)
                ?.toTransactionInfo()
    }
}