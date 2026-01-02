package com.nexgo.wayapos.domain.usescase.wayposUseCases

import com.nexgo.wayapos.domain.usescase.BaseUseCase
import com.nexgo.wayapos.data.remote.model.fundtransfer.WayaNameEnquiryResponse
import com.nexgo.wayapos.data.remote.model.fundtransfer.transfer.AccountNameEnquiry
import com.nexgo.wayapos.data.repositories.FundTransferRepository
import javax.inject.Inject

class WayaBankNameEnquiryUseCase @Inject constructor(
    private val fundTransferRepository: FundTransferRepository
):BaseUseCase<AccountNameEnquiry, Result<WayaNameEnquiryResponse?>>  {
    override suspend fun invoke(input: AccountNameEnquiry): Result<WayaNameEnquiryResponse?> {
        return fundTransferRepository.wayaBankNameEnquiry(input)
    }
}