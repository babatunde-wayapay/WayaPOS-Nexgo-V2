package com.nexgo.wayapos.domain.usescase.wayposUseCases.billspayment

import com.nexgo.wayapos.data.remote.model.InnerDataResponse
import com.nexgo.wayapos.data.remote.model.billpayment.EPinProviders
import com.nexgo.wayapos.data.repositories.BillsPaymentRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import javax.inject.Inject

class GetEPinProvidersUseCase @Inject constructor(
    private val billsPaymentRepository: BillsPaymentRepository
) {
    suspend fun invoke(): Result<InnerDataResponse<EPinProviders>?>  =
        withContext(Dispatchers.IO) {
            billsPaymentRepository.getEPinProviders()
        }
}