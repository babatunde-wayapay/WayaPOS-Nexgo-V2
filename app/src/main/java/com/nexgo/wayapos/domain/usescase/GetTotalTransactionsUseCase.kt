package com.nexgo.wayapos.domain.usescase

import com.nexgo.wayapos.data.local.entity.GenericTransaction
import com.nexgo.wayapos.data.repositories.TransactionRepository
import timber.log.Timber
import javax.inject.Inject

class GetTotalTransactionsUseCase @Inject constructor(
    private val transactionRepository: TransactionRepository
): BaseUseCase<Unit, List<GenericTransaction>> {

    override suspend fun invoke(input: Unit): List<GenericTransaction> {
        return try {
            transactionRepository.getTotal()
        } catch (ex: Exception) {
            Timber.e(ex)
            emptyList()
        }
    }

}