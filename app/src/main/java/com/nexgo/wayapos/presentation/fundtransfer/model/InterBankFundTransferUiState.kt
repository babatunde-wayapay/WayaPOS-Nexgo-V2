package com.nexgo.wayapos.presentation.fundtransfer.model

import com.nexgo.wayapos.presentation.screens.StatusAction

sealed class InterBankFundTransferUiState {
    data object AccountValidation: InterBankFundTransferUiState()
    data class Loading(val message: String): InterBankFundTransferUiState()
    data class AccountValidated(
        val accountName: String,
        val accountNumber: String,
    ): InterBankFundTransferUiState()
    data class StatusWithDualAction(
        val isSuccessful: Boolean,
        val title: String,
        val message: String,
        val positiveAction: StatusAction,
        val negativeAction: StatusAction,
    ): InterBankFundTransferUiState()
}