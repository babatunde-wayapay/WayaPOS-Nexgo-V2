package com.nexgo.wayapos.presentation.billpayment.betting

import com.nexgo.wayapos.presentation.screens.StatusAction

sealed class BettingPaymentUiState {
    data object Initialized: BettingPaymentUiState()
    data class Loading(val message: String): BettingPaymentUiState()
    data class AccountValidated(val accountName: String, val bettingAccountNumber: String): BettingPaymentUiState()
    data class ConfirmPaymentDetails(
        val bettingProvider: String,
        val accountName: String,
        val accountNumber: String,
        val amount: String,
        val customerEmail: String
    ): BettingPaymentUiState()
    data class StatusWithDualAction(
        val isSuccessful: Boolean,
        val title: String,
        val message: String,
        val positiveAction: StatusAction,
        val negativeAction: StatusAction,
    ): BettingPaymentUiState()
}