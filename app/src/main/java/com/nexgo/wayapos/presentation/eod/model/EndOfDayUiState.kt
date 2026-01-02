package com.nexgo.wayapos.presentation.eod.model

sealed class EndOfDayUiState {
    data object Loading: EndOfDayUiState()
    data object NoTransactions: EndOfDayUiState()
    data class Success(val transactions: List<TransactionListItemModel>): EndOfDayUiState()

}