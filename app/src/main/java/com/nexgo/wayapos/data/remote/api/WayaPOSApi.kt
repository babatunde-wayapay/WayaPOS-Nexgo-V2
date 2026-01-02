package com.nexgo.wayapos.data.remote.api

import com.nexgo.wayapos.data.remote.model.auth.PosLoginResponse
import com.nexgo.wayapos.data.remote.model.auth.TerminalLoginRequest
import com.nexgo.wayapos.data.remote.model.ApiResponse
import com.nexgo.wayapos.data.remote.model.InnerDataResponse
import com.nexgo.wayapos.data.remote.model.InnerResponse
import com.nexgo.wayapos.data.remote.model.billpayment.AirtimeProviders
import com.nexgo.wayapos.data.remote.model.billpayment.AirtimePurchaseRequest
import com.nexgo.wayapos.data.remote.model.billpayment.BettingProviders
import com.nexgo.wayapos.data.remote.model.billpayment.BettingPurchaseRequest
import com.nexgo.wayapos.data.remote.model.billpayment.CablePurchaseRequest
import com.nexgo.wayapos.data.remote.model.billpayment.CableTvBouquet
import com.nexgo.wayapos.data.remote.model.billpayment.CableTvProviders
import com.nexgo.wayapos.data.remote.model.billpayment.DataBundlesResponse
import com.nexgo.wayapos.data.remote.model.billpayment.DataProviders
import com.nexgo.wayapos.data.remote.model.billpayment.DataPurchaseRequest
import com.nexgo.wayapos.data.remote.model.billpayment.EPinBundle
import com.nexgo.wayapos.data.remote.model.billpayment.EPinProviders
import com.nexgo.wayapos.data.remote.model.billpayment.ElectricityProvider
import com.nexgo.wayapos.data.remote.model.billpayment.ElectricityPurchaseRequest
import com.nexgo.wayapos.data.remote.model.billpayment.EpinPurchaseRequest
import com.nexgo.wayapos.data.remote.model.billpayment.responses.AirtimePurchaseResponse
import com.nexgo.wayapos.data.remote.model.billpayment.responses.BettingPaymentResponse
import com.nexgo.wayapos.data.remote.model.billpayment.responses.CableTvPurchaseResponse
import com.nexgo.wayapos.data.remote.model.billpayment.responses.DataPurchaseResponse
import com.nexgo.wayapos.data.remote.model.billpayment.responses.EPinPurchaseResponse
import com.nexgo.wayapos.data.remote.model.billpayment.responses.ElectricityPurchaseResponse
import com.nexgo.wayapos.data.remote.model.billpayment.validation.BillPaymentValidationRequest
import com.nexgo.wayapos.data.remote.model.billpayment.validation.BillPaymentValidationResponse
import com.nexgo.wayapos.data.remote.model.fundtransfer.WayaNameEnquiryResponse
import com.nexgo.wayapos.data.remote.model.fundtransfer.accountbalance.AccountBalanceResponse
import com.nexgo.wayapos.data.remote.model.fundtransfer.accounthistory.AccountTransactionHistoryResponse
import com.nexgo.wayapos.data.remote.model.fundtransfer.transfer.AccountNameEnquiry
import com.nexgo.wayapos.data.remote.model.fundtransfer.transfer.InterBankFundTransferRequest
import com.nexgo.wayapos.data.remote.model.fundtransfer.transfer.CommercialBank
import com.nexgo.wayapos.data.remote.model.fundtransfer.transfer.WayaBankFundTransferRequest
import com.nexgo.wayapos.data.remote.model.fundtransfer.transfer.FundTransferCompleteRequest
import com.nexgo.wayapos.data.remote.model.fundtransfer.transfer.InterBankNameEnquiry
import com.nexgo.wayapos.data.remote.model.fundtransfer.transfer.InterBankTransferFundResponse
import com.nexgo.wayapos.data.remote.model.fundtransfer.transfer.WayaBankTransferFundResponse
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.Path
import retrofit2.http.Query

interface WayaPOSApi {

    @POST("auth/login")
    suspend fun terminalLogin(@Body terminalLoginRequest: TerminalLoginRequest): PosLoginResponse

    @GET("fund-transfer/account-balance/{accountNumber}")
    suspend fun getAccountBalance(
        @Path(value = "accountNumber") accountNumber: String
    ): AccountBalanceResponse

    @GET("fund-transfer/commercial-banks")
    suspend fun getCommercialBanks(): ApiResponse<InnerResponse<List<CommercialBank>>>

    @POST("fund-transfer/name-enquiry")
    suspend fun commercialBankNameEnquiry(
        @Body accountNameEnquiry: AccountNameEnquiry
    ): ApiResponse<InnerResponse<InterBankNameEnquiry>>

    @POST("fund-transfer/intra-bank-name-enquiry")
    suspend fun wayaBankNameEnquiry(
        @Body accountNameEnquiry: AccountNameEnquiry
    ): ApiResponse<InnerResponse<WayaNameEnquiryResponse>>

    @POST("fund-transfer/intra-bank-transfer")
    suspend fun wayaBankFundTransfer(
        @Body wayaBankFundTransferRequest: WayaBankFundTransferRequest
    ): ApiResponse<InnerResponse<WayaBankTransferFundResponse?>?>

    @POST("fund-transfer/intra-bank-transfer/complete")
    suspend fun wayaBankFundTransferComplete(
        @Body fundTransferCompleteRequest: FundTransferCompleteRequest
    )

    @POST("fund-transfer/inter-bank-transfer")
    suspend fun interBankFundTransfer(
        @Body interBankFundTransferRequest: InterBankFundTransferRequest
    ): ApiResponse<InnerResponse<InterBankTransferFundResponse>>

    @POST("fund-transfer/inter-bank-transfer/complete")
    suspend fun bankFundTransferComplete(
        @Body fundTransferCompleteRequest: FundTransferCompleteRequest
    )

    @GET("bill-payment/airtime/providers")
    suspend fun getAirtimeProviders(): ApiResponse<InnerResponse<InnerDataResponse<AirtimeProviders>>>

    @GET("bill-payment/data/providers")
    suspend fun getDataProviders(): ApiResponse<InnerResponse<InnerDataResponse<DataProviders>>>

    @GET("bill-payment/electricity/providers")
    suspend fun getElectricityProviders(): ApiResponse<InnerResponse<InnerDataResponse<List<ElectricityProvider>>>>

    @GET("bill-payment/cable/providers")
    suspend fun getCableProviders(): ApiResponse<InnerResponse<InnerDataResponse<CableTvProviders>>>

    @GET("bill-payment/betting/providers")
    suspend fun getBettingProviders(): ApiResponse<InnerResponse<InnerDataResponse<BettingProviders>>>

    @GET("bill-payment/epin/providers")
    suspend fun getEPinProviders(): ApiResponse<InnerResponse<InnerDataResponse<EPinProviders>>>

    @GET("bill-payment/data/bundles")
    suspend fun getDataBundles(
        @Query(value = "serviceType") serviceType: String
    ): ApiResponse<InnerResponse<DataBundlesResponse>>

    @GET("bill-payment/cable/bouquets")
    suspend fun getCableBouquets(
        @Query(value = "serviceType") serviceType: String
    ): ApiResponse<InnerResponse<InnerDataResponse<List<CableTvBouquet>>>>

    @GET("bill-payment/epin/bundles")
    suspend fun getEPinBundles(
        @Query(value = "serviceType") serviceType: String
    ): ApiResponse<InnerResponse<InnerDataResponse<List<EPinBundle>>>>

    @POST("bill-payment/airtime-purchase")
    suspend fun makeAirtimePurchase(
        @Body airtimePurchaseRequest: AirtimePurchaseRequest
    ): ApiResponse<InnerResponse<AirtimePurchaseResponse>>

    @POST("bill-payment/data-purchase")
    suspend fun makeDataPurchase(
        @Body dataPurchaseRequest: DataPurchaseRequest
    ): ApiResponse<InnerResponse<DataPurchaseResponse>>


    @POST("bill-payment/cable-purchase")
    suspend fun makeCablePurchase(
        @Body cableTvPurchaseRequest: CablePurchaseRequest
    ): ApiResponse<InnerResponse<CableTvPurchaseResponse>>

    @POST("bill-payment/electricity-purchase")
    suspend fun makeElectricityPurchase(
        @Body electricityPurchaseRequest: ElectricityPurchaseRequest
    ): ApiResponse<InnerResponse<ElectricityPurchaseResponse>>

    @POST("bill-payment/betting-purchase")
    suspend fun makeBettingPayment(
        @Body bettingPurchaseRequest: BettingPurchaseRequest
    ): ApiResponse<InnerResponse<BettingPaymentResponse>>

    @POST("bill-payment/epin-purchase")
    suspend fun makeEPinPayment(
        @Body ePinPurchaseRequest: EpinPurchaseRequest
    ): ApiResponse<InnerResponse<InnerDataResponse<EPinPurchaseResponse>>>

    @POST("bill-payment/validate")
    suspend fun validateBillsPayment(
        @Body billPaymentValidationRequest: BillPaymentValidationRequest
    ): ApiResponse<InnerResponse<BillPaymentValidationResponse>>

    @GET("fund-transfer/account-transactions/{accountNumber}")
    suspend fun getAccountTransactionHistory(
        @Path(value = "accountNumber") accountNumber: String,
        @Query(value = "fromDate") fromDate: String,
        @Query(value = "toDate") toDate: String
    ): AccountTransactionHistoryResponse



}