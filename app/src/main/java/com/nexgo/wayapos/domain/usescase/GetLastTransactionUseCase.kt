package com.nexgo.wayapos.domain.usescase

import com.nexgo.wayapos.data.local.entity.GenericTransaction
import com.nexgo.wayapos.data.repositories.TransactionRepository
import jakarta.inject.Inject
import timber.log.Timber

class GetLastTransactionUseCase @Inject constructor(
    private val transactionRepository: TransactionRepository
) : BaseUseCase<Unit, GenericTransaction?> {

    override suspend fun invoke(input: Unit): GenericTransaction? {
        return try {
            transactionRepository.getLastTransaction()
        } catch (ex: Exception) {
            Timber.e(ex)
            null
        }
    }

}