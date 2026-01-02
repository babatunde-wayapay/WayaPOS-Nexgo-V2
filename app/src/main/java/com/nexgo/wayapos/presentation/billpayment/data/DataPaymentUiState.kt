package com.nexgo.wayapos.presentation.billpayment.data

import com.nexgo.wayapos.presentation.screens.StatusAction

sealed class DataPaymentUiState {
    data object Initialized: DataPaymentUiState()
    data class Loading(val message: String): DataPaymentUiState()
    data object DataProviderSelected: DataPaymentUiState()
    data class ConfirmationDetails(
        val selectedNetwork: String,
        val selectedDataBundle: String,
        val selectedDataBundlePrice: String,
        val phoneNumber: String,
        val customerName: String
    ): DataPaymentUiState()
    data class StatusWithDualAction(
        val isSuccessful: Boolean,
        val title: String,
        val message: String,
        val positiveAction: StatusAction,
        val negativeAction: StatusAction,
    ): DataPaymentUiState()
}