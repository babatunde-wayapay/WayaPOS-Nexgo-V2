package com.nexgo.wayapos.domain.usescase.wayposUseCases.billspayment

import com.nexgo.wayapos.domain.usescase.BaseUseCase
import com.nexgo.wayapos.data.remote.model.InnerResponse
import com.nexgo.wayapos.data.remote.model.billpayment.AirtimePurchaseRequest
import com.nexgo.wayapos.data.remote.model.billpayment.responses.AirtimePurchaseResponse
import com.nexgo.wayapos.data.repositories.BillsPaymentRepository
import javax.inject.Inject

class MakeAirtimePurchaseUseCase @Inject constructor(
    private val billsPaymentRepository: BillsPaymentRepository
): BaseUseCase<AirtimePurchaseRequest, Result<InnerResponse<AirtimePurchaseResponse>?>> {
    override suspend fun invoke(input: AirtimePurchaseRequest): Result<InnerResponse<AirtimePurchaseResponse>?> {
        return billsPaymentRepository.makeAirtimePurchase(input)
    }
}