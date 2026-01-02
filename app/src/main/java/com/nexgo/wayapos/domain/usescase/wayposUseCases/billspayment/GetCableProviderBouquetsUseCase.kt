package com.nexgo.wayapos.domain.usescase.wayposUseCases.billspayment

import com.nexgo.wayapos.domain.usescase.BaseUseCase
import com.nexgo.wayapos.data.remote.model.InnerDataResponse
import com.nexgo.wayapos.data.remote.model.billpayment.CableTvBouquet
import com.nexgo.wayapos.data.repositories.BillsPaymentRepository
import javax.inject.Inject

class GetCableProviderBouquetsUseCase @Inject constructor(
    private val billsPaymentRepository: BillsPaymentRepository
): BaseUseCase<String, Result<InnerDataResponse<List<CableTvBouquet>>?>> {
    override suspend fun invoke(input: String): Result<InnerDataResponse<List<CableTvBouquet>>?>  {
        return billsPaymentRepository.getCableProviderBouquets(input)
    }

}