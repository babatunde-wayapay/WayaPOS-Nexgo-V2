package com.nexgo.wayapos.domain.usescase.wayposUseCases.billspayment

import com.nexgo.wayapos.domain.usescase.BaseUseCase
import com.nexgo.wayapos.data.remote.model.InnerResponse
import com.nexgo.wayapos.data.remote.model.billpayment.BettingPurchaseRequest
import com.nexgo.wayapos.data.remote.model.billpayment.responses.BettingPaymentResponse
import com.nexgo.wayapos.data.repositories.BillsPaymentRepository
import javax.inject.Inject

class MakeBettingPurchaseUseCase @Inject constructor(
    private val billsPaymentRepository: BillsPaymentRepository
): BaseUseCase<BettingPurchaseRequest, Result<InnerResponse<BettingPaymentResponse>?>> {
    override suspend fun invoke(input: BettingPurchaseRequest): Result<InnerResponse<BettingPaymentResponse>?> {
        return billsPaymentRepository.makeBettingPurchase(input)
    }
}