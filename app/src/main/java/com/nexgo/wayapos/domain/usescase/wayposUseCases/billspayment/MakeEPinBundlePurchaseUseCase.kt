package com.nexgo.wayapos.domain.usescase.wayposUseCases.billspayment

import com.nexgo.wayapos.domain.usescase.BaseUseCase
import com.nexgo.wayapos.data.remote.model.InnerDataResponse
import com.nexgo.wayapos.data.remote.model.InnerResponse
import com.nexgo.wayapos.data.remote.model.billpayment.EpinPurchaseRequest
import com.nexgo.wayapos.data.remote.model.billpayment.responses.EPinPurchaseResponse
import com.nexgo.wayapos.data.repositories.BillsPaymentRepository
import javax.inject.Inject

class MakeEPinBundlePurchaseUseCase @Inject constructor(
    private val billsPaymentRepository: BillsPaymentRepository
): BaseUseCase<EpinPurchaseRequest, Result<InnerResponse<InnerDataResponse<EPinPurchaseResponse>>?>> {
    override suspend fun invoke(input: EpinPurchaseRequest): Result<InnerResponse<InnerDataResponse<EPinPurchaseResponse>>?>{
        return billsPaymentRepository.makeEPinPurchase(input)
    }
}