package com.nexgo.wayapos.domain.usescase.wayposUseCases.billspayment

import com.nexgo.wayapos.data.remote.model.billpayment.BettingProviders
import com.nexgo.wayapos.data.repositories.BillsPaymentRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import javax.inject.Inject

class GetBettingProvidersUseCase @Inject constructor(
    private val billsPaymentRepository: BillsPaymentRepository
) {
    suspend fun invoke(): Result<BettingProviders?> =
        withContext(Dispatchers.IO) {
            billsPaymentRepository.getBettingProviders()
        }
}