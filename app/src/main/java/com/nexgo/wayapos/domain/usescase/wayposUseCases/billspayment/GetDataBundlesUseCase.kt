package com.nexgo.wayapos.domain.usescase.wayposUseCases.billspayment

import com.nexgo.wayapos.domain.usescase.BaseUseCase
import com.nexgo.wayapos.data.remote.model.billpayment.DataBundlesResponse
import com.nexgo.wayapos.data.repositories.BillsPaymentRepository
import javax.inject.Inject

class GetDataBundlesUseCase @Inject constructor(
    private val billsPaymentRepository: BillsPaymentRepository
): BaseUseCase<String, Result<DataBundlesResponse?> > {
    override suspend fun invoke(input: String): Result<DataBundlesResponse?> {
        return billsPaymentRepository.getDataBundles(input)
    }

}