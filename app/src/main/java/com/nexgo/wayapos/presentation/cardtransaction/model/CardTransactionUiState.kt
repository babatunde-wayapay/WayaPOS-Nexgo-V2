package com.nexgo.wayapos.presentation.cardtransaction.model

import com.nexgo.wayapos.presentation.screens.StatusAction

sealed class CardTransactionUiState {
    object OnEnterAmount: CardTransactionUiState()
    data object InitializeTransaction: CardTransactionUiState()
    data object RequestCard: CardTransactionUiState()
    data class AccountSelection(val accountType: List<String>): CardTransactionUiState()
    data class ShowApplications(val applications: List<String>): CardTransactionUiState()
    data class Loading(val title: String, val message: String): CardTransactionUiState()
    data class RequestPin(val isOnlinePin: Boolean, val trialsLeft: Int): CardTransactionUiState()
    data class Status(val isSuccessful: Boolean, val title: String, val message: String): CardTransactionUiState()
    data class StatusWithTimer(
        val isSuccessful: Boolean,
        val title: String,
        val message: String,
        val timeInSeconds: Int,
        val timedAction: () -> Unit,
    ): CardTransactionUiState()

    data class StatusWithSingleAction(
        val isSuccessful: Boolean,
        val title: String,
        val message: String,
        val positiveAction: StatusAction,
    ): CardTransactionUiState()

    data class StatusWithDualAction(
        val isSuccessful: Boolean,
        val title: String,
        val message: String,
        val positiveAction: StatusAction,
        val negativeAction: StatusAction,
    ): CardTransactionUiState()


}