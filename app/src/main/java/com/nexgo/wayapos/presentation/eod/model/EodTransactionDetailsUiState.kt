package com.nexgo.wayapos.presentation.eod.model

sealed class EodTransactionDetailsUiState {
    data object Init: EodTransactionDetailsUiState()
    data class CardTransaction(val cardTransactionDetails: CardTransactionDetails): EodTransactionDetailsUiState()
    data class FundTransfer(val fundTransferDetails: FundTransferDetails): EodTransactionDetailsUiState()
    data class BillsPayment(
        val airtimeDetails: AirtimeDetails? = null,
        val dataBillDetails: DataBillDetails? = null,
        val cableTvDetails: CableTvDetails? = null,
        val electricityDetails: ElectricityDetails? = null,
        val bettingDetails: BettingDetails? = null,
        val epinDetails: EpinDetails? = null
    ): EodTransactionDetailsUiState()

}