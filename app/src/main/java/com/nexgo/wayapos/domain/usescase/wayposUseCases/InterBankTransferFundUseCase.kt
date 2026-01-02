package com.nexgo.wayapos.domain.usescase.wayposUseCases

import com.nexgo.wayapos.domain.usescase.BaseUseCase
import com.nexgo.wayapos.data.remote.model.InnerResponse
import com.nexgo.wayapos.data.remote.model.fundtransfer.transfer.InterBankFundTransferRequest
import com.nexgo.wayapos.data.remote.model.fundtransfer.transfer.InterBankTransferFundResponse
import com.nexgo.wayapos.data.repositories.FundTransferRepository
import javax.inject.Inject

class InterBankTransferFundUseCase @Inject constructor(
    private val fundTransactionRepository: FundTransferRepository
): BaseUseCase<InterBankFundTransferRequest, Result<InnerResponse<InterBankTransferFundResponse>?>> {
    override suspend fun invoke(input: InterBankFundTransferRequest): Result<InnerResponse<InterBankTransferFundResponse>?> {
        return fundTransactionRepository.interBankTransferFund(input)
    }
}