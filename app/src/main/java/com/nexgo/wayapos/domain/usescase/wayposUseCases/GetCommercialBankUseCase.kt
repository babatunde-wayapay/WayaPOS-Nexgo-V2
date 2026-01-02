package com.nexgo.wayapos.domain.usescase.wayposUseCases

import com.nexgo.wayapos.data.remote.model.fundtransfer.transfer.CommercialBank
import com.nexgo.wayapos.data.repositories.FundTransferRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import javax.inject.Inject

class GetCommercialBankUseCase @Inject constructor(
    private val fundTransferRepository: FundTransferRepository
) {
    suspend fun invoke(): Result<List<CommercialBank>?> =
        withContext(Dispatchers.IO) {
            fundTransferRepository.getCommercialBanks()
        }
}