package com.nexgo.wayapos.presentation.transactionhistory.model

import com.nexgo.wayapos.data.remote.model.fundtransfer.accounthistory.TransactionHistoryData
import com.nexgo.wayapos.presentation.screens.StatusAction

sealed class TransactionHistoryUiState {
    data object Initialized: TransactionHistoryUiState()
    data class Loading(val title: String, val message: String): TransactionHistoryUiState()
    data class AccountTransaction(val transactions: List<TransactionHistoryData>): TransactionHistoryUiState()
    data class NoTransaction(val message: String): TransactionHistoryUiState()
    data class StatusWithDualAction(
        val isSuccessful: Boolean,
        val title: String,
        val message: String,
        val positiveAction: StatusAction,
        val negativeAction: StatusAction,
    ): TransactionHistoryUiState()
}