package com.nexgo.wayapos.presentation.billpayment.epin

import com.nexgo.wayapos.presentation.screens.StatusAction

sealed class EPinPaymentUiState {
    data object Initialized: EPinPaymentUiState()
    data class Loading(val message: String): EPinPaymentUiState()
    data class ConfirmPaymentDetails(
        val selectedEPinProvider: String,
        val selectedEPinBundle: String,
        val amount: String,
        val customerName: String,
        val customerEmail: String
    ): EPinPaymentUiState()
    data class StatusWithDualAction(
        val isSuccessful: Boolean,
        val title: String,
        val message: String,
        val positiveAction: StatusAction,
        val negativeAction: StatusAction,
    ): EPinPaymentUiState()
}