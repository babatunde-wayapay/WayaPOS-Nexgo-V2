package com.nexgo.wayapos.data.repositories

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

interface BillsPaymentRepository {
    suspend fun validateCustomerDetails(validationRequest: BillPaymentValidationRequest): Result<InnerResponse<BillPaymentValidationResponse>?>
    suspend fun getAirtimeProviders(): Result<AirtimeProviders?>
    suspend fun getDataProviders(): Result<DataProviders?>
    suspend fun getCableProviders(): Result<CableTvProviders?>
    suspend fun getBettingProviders(): Result<BettingProviders?>
    suspend fun getElectricityProviders(): Result<List<ElectricityProvider>?>
    suspend fun getEPinProviders(): Result<InnerDataResponse<EPinProviders>?>
    suspend fun makeAirtimePurchase(airtimePurchaseRequest: AirtimePurchaseRequest): Result<InnerResponse<AirtimePurchaseResponse>?>
    suspend fun makeDataBundlePurchase(dataPurchaseRequest: DataPurchaseRequest): Result<InnerResponse<DataPurchaseResponse>?>
    suspend fun makeElectricityPurchase(electricityPurchaseRequest: ElectricityPurchaseRequest): Result<InnerResponse<ElectricityPurchaseResponse>?>
    suspend fun makeCablePurchase(cablePurchaseRequest: CablePurchaseRequest): Result<InnerResponse<CableTvPurchaseResponse>?>
    suspend fun makeBettingPurchase(bettingPurchaseRequest: BettingPurchaseRequest): Result<InnerResponse<BettingPaymentResponse>?>
    suspend fun makeEPinPurchase(ePinPurchaseRequest: EpinPurchaseRequest): Result<InnerResponse<InnerDataResponse<EPinPurchaseResponse>>?>

    suspend fun getDataBundles(serviceType: String): Result<DataBundlesResponse?>
    suspend fun getCableProviderBouquets(serviceType: String): Result<InnerDataResponse<List<CableTvBouquet>>?>
    suspend fun getEPinProviderBundles(serviceType: String): Result<InnerDataResponse<List<EPinBundle>>?>

}