package com.nexgo.wayapos.core.postemplate.transaction

import com.nexgo.wayapos.core.postemplate.models.CardSlotType
import com.nexgo.wayapos.core.postemplate.models.TransactionInfo
import kotlinx.coroutines.flow.StateFlow

interface TransactionProcessor {
    val transactionStateFlow: StateFlow<TransactionState>
    val pinLengthEnteredStateFlow: StateFlow<Int>
    fun initializeTerminal(aidList: List<String>, capkList: List<String>)
    suspend fun startCardReading(cardSlotTypes: List<CardSlotType>)
    suspend fun startEMVProcess(transactionInfo: TransactionInfo)
    fun selectApplication(index: Int)
    fun getAppLabel(): String
    fun getICCData(): String
    fun generateSecondAC(rspF55: String, isApproved: Boolean)
    fun endTransaction()
}