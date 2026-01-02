package com.nexgo.wayapos.presentation.home.model

sealed class HomeScreenUiState {
    data object Loading: HomeScreenUiState()
    data class AccountDetails(val accountBalance: String): HomeScreenUiState()
}