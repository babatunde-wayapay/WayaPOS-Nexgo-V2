package com.nexgo.wayapos.core.postemplate.transaction

import com.nexgo.wayapos.core.postemplate.models.CardApplication
import com.nexgo.wayapos.core.postemplate.models.CardInfo
import com.nexgo.wayapos.core.postemplate.models.TransactionInfo

sealed class TransactionState {
    object Init : TransactionState()
    object TerminalReady : TransactionState()
    data class CardReady(val cardInfo: CardInfo) : TransactionState()
    data class CardApplicationSelection(val applications: List<CardApplication>) : TransactionState()
    data class CardPinRequest(val isOnlinePin: Boolean, val pinTrialsLeft: Int) : TransactionState()
    data class OnlineRequired(val transactionInfo: TransactionInfo) : TransactionState()
    object OnFallback : TransactionState()
    data class Error(val errorMessage: String) : TransactionState()
}