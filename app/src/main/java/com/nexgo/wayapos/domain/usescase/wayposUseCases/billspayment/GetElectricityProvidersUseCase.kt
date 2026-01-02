package com.nexgo.wayapos.domain.usescase.wayposUseCases.billspayment

import com.nexgo.wayapos.data.remote.model.billpayment.ElectricityProvider
import com.nexgo.wayapos.data.repositories.BillsPaymentRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import javax.inject.Inject

class GetElectricityProvidersUseCase @Inject constructor(
    private val billsPaymentRepository: BillsPaymentRepository
) {
    suspend fun invoke(): Result<List<ElectricityProvider>?> =
        withContext(Dispatchers.IO) {
            billsPaymentRepository.getElectricityProviders()
        }
}