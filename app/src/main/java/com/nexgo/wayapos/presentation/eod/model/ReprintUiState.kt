package com.nexgo.wayapos.presentation.eod.model

sealed class ReprintUiState {
    data object Loading: ReprintUiState()
    data object NoTransactions: ReprintUiState()
    data class Success(val transactions: List<TransactionListItemModel>): ReprintUiState()
}
