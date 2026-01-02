package com.nexgo.wayapos.presentation.billpayment.airtime

import com.nexgo.wayapos.presentation.screens.StatusAction

sealed class AirtimePaymentUiState {
    data object Initialized: AirtimePaymentUiState()
    data class Loading(val message: String): AirtimePaymentUiState()
    data class ConfirmationDetails(
        val selectedNetworkProvider: String,
        val phoneNumber: String,
        val customerName: String,
        val serviceType: String,
        val amount: String
    ): AirtimePaymentUiState()
    data class StatusWithDualAction(
        val isSuccessful: Boolean,
        val title: String,
        val message: String,
        val positiveAction: StatusAction,
        val negativeAction: StatusAction,
    ): AirtimePaymentUiState()
}