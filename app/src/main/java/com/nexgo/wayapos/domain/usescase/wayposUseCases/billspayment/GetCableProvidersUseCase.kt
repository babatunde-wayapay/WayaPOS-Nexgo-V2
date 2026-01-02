package com.nexgo.wayapos.domain.usescase.wayposUseCases.billspayment

import com.nexgo.wayapos.data.remote.model.billpayment.CableTvProviders
import com.nexgo.wayapos.data.repositories.BillsPaymentRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import javax.inject.Inject

class GetCableProvidersUseCase @Inject constructor(
    private val billsPaymentRepository: BillsPaymentRepository
) {
    suspend fun invoke(): Result<CableTvProviders?> =
        withContext(Dispatchers.IO) {
            billsPaymentRepository.getCableProviders()
        }
}