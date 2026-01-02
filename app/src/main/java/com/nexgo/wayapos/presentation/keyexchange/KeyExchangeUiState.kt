package com.nexgo.wayapos.presentation.keyexchange

import com.nexgo.wayapos.presentation.screens.StatusAction

sealed interface KeyExchangeUiState {
    data class Loading(val title: String, val message: String) : KeyExchangeUiState
    data class Status(
        val isSuccessful: Boolean,
        val title: String,
        val message: String
    ) : KeyExchangeUiState

    data class StatusWithDualAction(
        val isSuccessful: Boolean,
        val title: String,
        val message: String,
        val positiveAction: StatusAction,
        val negativeAction: StatusAction,
    ): KeyExchangeUiState
}