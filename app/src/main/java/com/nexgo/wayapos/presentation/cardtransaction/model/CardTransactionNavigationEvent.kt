package com.nexgo.wayapos.presentation.cardtransaction.model

sealed class CardTransactionNavigationEvent {
    data object GoHome: CardTransactionNavigationEvent()
}