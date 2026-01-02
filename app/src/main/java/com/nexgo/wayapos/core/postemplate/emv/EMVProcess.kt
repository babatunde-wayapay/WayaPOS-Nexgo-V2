package com.nexgo.wayapos.core.postemplate.emv

import com.nexgo.wayapos.core.postemplate.models.CardApplication
import com.nexgo.wayapos.core.postemplate.models.CardInfo
import com.nexgo.wayapos.core.postemplate.models.TransactionInfo

sealed class EMVProcess {
    object Init : EMVProcess()
    data class OnApplicationsReady(val applications: List<CardApplication>) : EMVProcess()
    data class OnAppSelected(val application: CardInfo) : EMVProcess()
    object OnBeforeGPO : EMVProcess()
    object OnGPO : EMVProcess()
    data class OnCardHolderInputPinRequired(val isOnlinePin: Boolean, val pinTrialsLeft: Int) : EMVProcess()
    data class OnPinValueUpdated(val length: Int) : EMVProcess()
    data class OnPinEntered(val pinData: String) : EMVProcess()
    object OnCtlsTapAgain : EMVProcess()
    data class OnlineProcessRequired(val transactionInfo: TransactionInfo) : EMVProcess()
    object OnRemoveCard : EMVProcess()
    object OnFinish : EMVProcess()
    data class OnInfo(val message: String) : EMVProcess()
    data class OnError(val error: Throwable) : EMVProcess()
}