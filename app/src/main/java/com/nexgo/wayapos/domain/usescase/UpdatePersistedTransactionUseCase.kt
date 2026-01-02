package com.nexgo.wayapos.domain.usescase


import com.nexgo.wayapos.core.postemplate.models.TransactionInfo
import com.nexgo.wayapos.data.repositories.TransactionRepository
import com.nexgo.wayapos.data.toTransactionEntity
import javax.inject.Inject

class UpdatePersistedTransactionUseCase @Inject constructor(
    private val transactionRepository: TransactionRepository,
): BaseUseCase<TransactionInfo, Boolean> {

    override suspend fun invoke(input: TransactionInfo): Boolean {
        val persistedTransaction = transactionRepository.getTransactionEntityByTidRrnAndStan(
            rrn = input.rrn,
            stan = input.stan,
            tid = input.terminalInfo.terminalId
        )

        return transactionRepository.updateTransaction(input.toTransactionEntity().copy(id = persistedTransaction?.id ?: return false))
    }


}