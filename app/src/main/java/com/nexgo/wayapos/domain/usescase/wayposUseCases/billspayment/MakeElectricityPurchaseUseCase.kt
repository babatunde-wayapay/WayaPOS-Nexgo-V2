package com.nexgo.wayapos.domain.usescase.wayposUseCases.billspayment

import com.nexgo.wayapos.domain.usescase.BaseUseCase
import com.nexgo.wayapos.data.remote.model.InnerResponse
import com.nexgo.wayapos.data.remote.model.billpayment.ElectricityPurchaseRequest
import com.nexgo.wayapos.data.remote.model.billpayment.responses.ElectricityPurchaseResponse
import com.nexgo.wayapos.data.repositories.BillsPaymentRepository
import javax.inject.Inject

class MakeElectricityPurchaseUseCase @Inject constructor(
    private val billsPaymentRepository: BillsPaymentRepository
): BaseUseCase<ElectricityPurchaseRequest, Result<InnerResponse<ElectricityPurchaseResponse>?>> {
    override suspend fun invoke(input: ElectricityPurchaseRequest): Result<InnerResponse<ElectricityPurchaseResponse>?> {
        return billsPaymentRepository.makeElectricityPurchase(input)
    }
}