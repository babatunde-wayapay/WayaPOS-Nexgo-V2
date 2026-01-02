package com.nexgo.wayapos.domain.usescase.wayposUseCases.billspayment

import com.nexgo.wayapos.domain.usescase.BaseUseCase
import com.nexgo.wayapos.data.remote.model.InnerResponse
import com.nexgo.wayapos.data.remote.model.billpayment.DataPurchaseRequest
import com.nexgo.wayapos.data.remote.model.billpayment.responses.DataPurchaseResponse
import com.nexgo.wayapos.data.repositories.BillsPaymentRepository
import javax.inject.Inject

class MakeDataPurchaseUseCase @Inject constructor(
    private val billsPaymentRepository: BillsPaymentRepository
): BaseUseCase<DataPurchaseRequest, Result<InnerResponse<DataPurchaseResponse>?>> {
    override suspend fun invoke(input: DataPurchaseRequest): Result<InnerResponse<DataPurchaseResponse>?> {
        return billsPaymentRepository.makeDataBundlePurchase(input)
    }
}