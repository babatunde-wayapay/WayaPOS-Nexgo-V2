package com.nexgo.wayapos.domain.usescase.wayposUseCases

import com.nexgo.wayapos.domain.usescase.BaseUseCase
import com.nexgo.wayapos.data.remote.model.fundtransfer.transfer.AccountNameEnquiry
import com.nexgo.wayapos.data.remote.model.fundtransfer.transfer.InterBankNameEnquiry
import com.nexgo.wayapos.data.repositories.FundTransferRepository
import javax.inject.Inject

class InterBankNameEnquiryUseCase @Inject constructor(
    private val fundTransferRepository: FundTransferRepository
): BaseUseCase<AccountNameEnquiry, Result<InterBankNameEnquiry?>> {
    override suspend fun invoke(input: AccountNameEnquiry): Result<InterBankNameEnquiry?> {
        return fundTransferRepository.interbankNameEnquiry(input)
    }
}