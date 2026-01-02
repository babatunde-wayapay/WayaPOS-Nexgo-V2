package com.nexgo.wayapos.presentation.billpayment.electricity

import com.nexgo.wayapos.presentation.screens.StatusAction

sealed class ElectricityPaymentUiState {
    data object Initialized: ElectricityPaymentUiState()
    data class Loading(val message: String): ElectricityPaymentUiState()
    data class MeterNumberValidated(
        val name: String,
        val address: String,
        val meterNumber: String
    ): ElectricityPaymentUiState()
    data class ConfirmElectricityPaymentDetails(
        val electricityProvider: String,
        val name: String,
        val address: String,
        val meterNumber: String,
        val amount: String,
        val customerEmail: String,
        val customerPhone: String,
    ): ElectricityPaymentUiState()
    data class StatusWithDualAction(
        val isSuccessful: Boolean,
        val title: String,
        val message: String,
        val positiveAction: StatusAction,
        val negativeAction: StatusAction,
    ): ElectricityPaymentUiState()
}