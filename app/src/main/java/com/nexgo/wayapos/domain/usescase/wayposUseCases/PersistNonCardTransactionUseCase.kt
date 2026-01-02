package com.nexgo.wayapos.domain.usescase.wayposUseCases

import com.nexgo.wayapos.domain.usescase.BaseUseCase
import com.nexgo.wayapos.data.local.entity.NonCardTransactionEntity
import com.nexgo.wayapos.data.repositories.TransactionRepository
import jakarta.inject.Inject

class PersistNonCardTransactionUseCase @Inject constructor(
    private val transactionRepository: TransactionRepository
): BaseUseCase<NonCardTransactionEntity, Boolean>  {
    override suspend fun invoke(input: NonCardTransactionEntity): Boolean {
        return transactionRepository.saveNonCardTransaction(input)
    }

}