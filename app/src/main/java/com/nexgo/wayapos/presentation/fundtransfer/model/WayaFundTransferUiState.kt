package com.nexgo.wayapos.presentation.fundtransfer.model

import com.nexgo.wayapos.presentation.screens.StatusAction

sealed class WayaFundTransferUiState {
    data object AccountValidation: WayaFundTransferUiState()
    data class Loading(val message: String): WayaFundTransferUiState()
    data class AccountValidated(
        val accountName: String,
        val accountNumber: String,
        val accountType: String,
        val accountStatus: String
    ): WayaFundTransferUiState()
    data class StatusWithDualAction(
        val isSuccessful: Boolean,
        val title: String,
        val message: String,
        val positiveAction: StatusAction,
        val negativeAction: StatusAction,
    ): WayaFundTransferUiState()
}