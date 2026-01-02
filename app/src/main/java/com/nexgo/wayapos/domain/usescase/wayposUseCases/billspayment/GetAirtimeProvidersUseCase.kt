package com.nexgo.wayapos.domain.usescase.wayposUseCases.billspayment

import com.nexgo.wayapos.data.remote.model.billpayment.AirtimeProviders
import com.nexgo.wayapos.data.repositories.BillsPaymentRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import javax.inject.Inject


class GetAirtimeProvidersUseCase @Inject constructor(
    private val billsPaymentRepository: BillsPaymentRepository
) {
    suspend fun invoke(): Result<AirtimeProviders?> =
        withContext(Dispatchers.IO) {
            billsPaymentRepository.getAirtimeProviders()
        }
}