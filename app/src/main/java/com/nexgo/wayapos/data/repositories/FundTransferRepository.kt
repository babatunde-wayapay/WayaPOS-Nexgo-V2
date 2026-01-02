package com.nexgo.wayapos.data.repositories

import com.nexgo.wayapos.data.remote.model.InnerResponse
import com.nexgo.wayapos.data.remote.model.fundtransfer.WayaNameEnquiryResponse
import com.nexgo.wayapos.data.remote.model.fundtransfer.transfer.AccountNameEnquiry
import com.nexgo.wayapos.data.remote.model.fundtransfer.transfer.InterBankFundTransferRequest
import com.nexgo.wayapos.data.remote.model.fundtransfer.transfer.CommercialBank
import com.nexgo.wayapos.data.remote.model.fundtransfer.transfer.InterBankNameEnquiry
import com.nexgo.wayapos.data.remote.model.fundtransfer.transfer.InterBankTransferFundResponse
import com.nexgo.wayapos.data.remote.model.fundtransfer.transfer.WayaBankFundTransferRequest
import com.nexgo.wayapos.data.remote.model.fundtransfer.transfer.WayaBankTransferFundResponse

interface FundTransferRepository {
    suspend fun wayaBankNameEnquiry(nameEnquiry: AccountNameEnquiry): Result<WayaNameEnquiryResponse?>
    suspend fun wayaBankFundTransfer(wayaBankFundTransferRequest: WayaBankFundTransferRequest):
            Result<InnerResponse<WayaBankTransferFundResponse?>?>

    suspend fun getCommercialBanks(): Result<List<CommercialBank>?>

    suspend fun interbankNameEnquiry(nameEnquiry: AccountNameEnquiry): Result<InterBankNameEnquiry?>

    suspend fun interBankTransferFund(interBankFundTransferRequest: InterBankFundTransferRequest): Result<InnerResponse<InterBankTransferFundResponse>?>
}