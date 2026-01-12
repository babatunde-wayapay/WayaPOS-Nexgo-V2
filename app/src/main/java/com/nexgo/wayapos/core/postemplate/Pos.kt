package com.nexgo.wayapos.core.postemplate

import com.nexgo.oaf.apiv3.emv.AidEntity
import com.nexgo.oaf.apiv3.emv.CapkEntity
import com.nexgo.wayapos.core.postemplate.emv.CardReaderState
import com.nexgo.wayapos.core.postemplate.emv.EMVProcess
import com.nexgo.wayapos.core.postemplate.models.CardSlotType
import com.nexgo.wayapos.core.postemplate.models.TerminalKeyType
import com.nexgo.wayapos.core.postemplate.models.TransactionInfo
import kotlinx.coroutines.flow.Flow

interface Pos {
    val cardReaderStateFlow: Flow<CardReaderState>
    fun initialize(): Boolean
    fun loadCAPKs(pks: List<CapkEntity>): Boolean
    fun loadAIDs(aids: List<AidEntity>): Boolean
    suspend fun readCard(cardSlotTypes: List<CardSlotType>)
    fun stopCardReading()
    fun startEmvProcess(transactionInfo: TransactionInfo)
    fun printReceipt()
    fun selectApplicationPosition(index: Int)
    fun getIccData(): String
    fun getAppLabel(): String
    fun getTagValue(tag: String): String
    fun injectKey(key: String, terminalKeyType: TerminalKeyType, index: Int): Boolean
    fun addEMVProcessListener(listener: (EMVProcess) -> Unit)
    fun abortEMVProcess()
    fun generateSecondAC(rspF55: String, isApproved: Boolean)
}