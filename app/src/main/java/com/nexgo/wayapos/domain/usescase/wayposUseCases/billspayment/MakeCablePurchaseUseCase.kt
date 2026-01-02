package com.nexgo.wayapos.domain.usescase.wayposUseCases.billspayment

import com.nexgo.wayapos.domain.usescase.BaseUseCase
import com.nexgo.wayapos.data.remote.model.InnerResponse
import com.nexgo.wayapos.data.remote.model.billpayment.CablePurchaseRequest
import com.nexgo.wayapos.data.remote.model.billpayment.responses.CableTvPurchaseResponse
import com.nexgo.wayapos.data.repositories.BillsPaymentRepository
import javax.inject.Inject

class MakeCablePurchaseUseCase @Inject constructor(
    private val billsPaymentRepository: BillsPaymentRepository
): BaseUseCase<CablePurchaseRequest, Result<InnerResponse<CableTvPurchaseResponse>?>> {
    override suspend fun invoke(input: CablePurchaseRequest): Result<InnerResponse<CableTvPurchaseResponse>?> {
        return billsPaymentRepository.makeCablePurchase(input)
    }
}