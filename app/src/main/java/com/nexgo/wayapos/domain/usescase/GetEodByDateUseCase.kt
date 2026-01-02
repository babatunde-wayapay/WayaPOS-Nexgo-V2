package com.nexgo.wayapos.domain.usescase

import com.nexgo.wayapos.data.local.entity.GenericTransaction
import com.nexgo.wayapos.data.repositories.TransactionRepository
import jakarta.inject.Inject
import timber.log.Timber

class GetEodByDateUseCase @Inject constructor(
    private val transactionRepository: TransactionRepository
): BaseUseCase<GetEodByDateUseCase.EodDateRange, List<GenericTransaction>> {

    override suspend fun invoke(input: EodDateRange): List<GenericTransaction> {
        return try {
            transactionRepository.getEODByDate(input.startDate, input.endDate)
        } catch (ex: Exception) {
            Timber.e(ex)
            emptyList()
        }
    }

    data class EodDateRange(
        val startDate: String,
        val endDate: String
    )

}