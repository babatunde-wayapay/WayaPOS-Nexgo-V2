package com.nexgo.wayapos.presentation.login.model

import com.nexgo.wayapos.presentation.screens.StatusAction

sealed class LoginUiState {
    data object Initialized: LoginUiState()
    data object Loading: LoginUiState()
    data object Success: LoginUiState()
    data class StatusWithDualAction(
        val isSuccessful: Boolean,
        val title: String,
        val message: String,
        val positiveAction: StatusAction,
        val negativeAction: StatusAction,
    ): LoginUiState()
}