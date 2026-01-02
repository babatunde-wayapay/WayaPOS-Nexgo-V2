package com.nexgo.wayapos.domain.usescase.wayposUseCases

import com.nexgo.wayapos.domain.usescase.BaseUseCase
import com.nexgo.wayapos.data.local.SessionManager
import com.nexgo.wayapos.data.remote.model.InnerResponse
import com.nexgo.wayapos.data.remote.model.fundtransfer.transfer.WayaBankFundTransferRequest
import com.nexgo.wayapos.data.remote.model.fundtransfer.transfer.WayaBankTransferFundResponse
import com.nexgo.wayapos.data.repositories.FundTransferRepository
import javax.inject.Inject
import kotlin.time.ExperimentalTime

class WayaBankTransferFundUseCase @Inject constructor(
    private val fundTransferRepository: FundTransferRepository,
    private val persistNonCardTransactionUseCase: PersistNonCardTransactionUseCase,
    private val sessionManager: SessionManager,
): BaseUseCase<WayaBankFundTransferRequest, Result<InnerResponse<WayaBankTransferFundResponse?>?>> {
    @OptIn(ExperimentalTime::class)
    override suspend fun invoke(input: WayaBankFundTransferRequest): Result<InnerResponse<WayaBankTransferFundResponse?>?> {
        val response = fundTransferRepository.wayaBankFundTransfer(input)
        return response
    }

}