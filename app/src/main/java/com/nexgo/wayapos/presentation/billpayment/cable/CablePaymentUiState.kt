package com.nexgo.wayapos.presentation.billpayment.cable

import com.nexgo.wayapos.presentation.screens.StatusAction

sealed class CablePaymentUiState {
    data object Initialized: CablePaymentUiState()
    data class Loading(val message: String): CablePaymentUiState()
    data class CustomerValidated(
        val customerName: String,
        val smartCardNumber: String,
        val accountStatus: String,
    ): CablePaymentUiState()
    data class ConfirmPaymentDetails(
        val customerName: String,
        val smartCardNumber: String,
        val accountStatus: String,
        val customerEmail: String,
        val serviceProvider: String,
        val serviceType: String,
        val bouquet: String,
        val priceOption: String
    ): CablePaymentUiState()
    data class StatusWithDualAction(
        val isSuccessful: Boolean,
        val title: String,
        val message: String,
        val positiveAction: StatusAction,
        val negativeAction: StatusAction,
    ): CablePaymentUiState()
}