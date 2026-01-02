package com.nexgo.wayapos.domain.usescase.wayposUseCases.billspayment

import com.nexgo.wayapos.domain.usescase.BaseUseCase
import com.nexgo.wayapos.data.remote.model.InnerResponse
import com.nexgo.wayapos.data.remote.model.billpayment.validation.BillPaymentValidationRequest
import com.nexgo.wayapos.data.remote.model.billpayment.validation.BillPaymentValidationResponse
import com.nexgo.wayapos.data.repositories.BillsPaymentRepository
import javax.inject.Inject

class ValidateCustomerUseCase @Inject constructor(
    private val billsPaymentRepository: BillsPaymentRepository
): BaseUseCase<BillPaymentValidationRequest, Result<InnerResponse<BillPaymentValidationResponse>?> > {
    override suspend fun invoke(input: BillPaymentValidationRequest): Result<InnerResponse<BillPaymentValidationResponse>?>  {
        return billsPaymentRepository.validateCustomerDetails(input)
    }
}