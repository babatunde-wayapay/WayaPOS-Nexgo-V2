package com.nexgo.wayapos.presentation.components.model

import com.nexgo.wayapos.data.remote.model.billpayment.AirtimeProvider
import com.nexgo.wayapos.data.remote.model.billpayment.AvailablePricingOption
import com.nexgo.wayapos.data.remote.model.billpayment.BettingProvider
import com.nexgo.wayapos.data.remote.model.billpayment.CableTvBouquet
import com.nexgo.wayapos.data.remote.model.billpayment.CableTvProvider
import com.nexgo.wayapos.data.remote.model.billpayment.DataBundle
import com.nexgo.wayapos.data.remote.model.billpayment.DataProvider
import com.nexgo.wayapos.data.remote.model.billpayment.EPinBundle
import com.nexgo.wayapos.data.remote.model.billpayment.EPinProvider
import com.nexgo.wayapos.data.remote.model.billpayment.ElectricityProvider
import com.nexgo.wayapos.data.remote.model.fundtransfer.transfer.CommercialBank


sealed class WaysDialogModel {
    data class CommercialBanksDialog(val banks: List<CommercialBank>): WaysDialogModel()
    data class AirtimeProvidersDialog(val providers: List<AirtimeProvider>): WaysDialogModel()
    data class DataProvidersDialog(val providers: List<DataProvider>): WaysDialogModel()
    data class DataBundlesDialog(val providers: List<DataBundle>): WaysDialogModel()
    data class ElectricityProvidersDialog(val providers: List<ElectricityProvider>): WaysDialogModel()
    data class CableProvidersDialog(val providers: List<CableTvProvider>): WaysDialogModel()
    data class CableBouquetDialog(val bouquets: List<CableTvBouquet>): WaysDialogModel()
    data class CableBouquetPriceDialog(val prices: List<AvailablePricingOption>): WaysDialogModel()
    data class BettingProvidersDialog(val providers: List<BettingProvider>): WaysDialogModel()
    data class EPinProvidersDialog(val providers: List<EPinProvider>): WaysDialogModel()
    data class EPinBundlesDialog(val providers: List<EPinBundle>): WaysDialogModel()

}