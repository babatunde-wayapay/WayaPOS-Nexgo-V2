package com.nexgo.wayapos.core.postemplate.transaction

import android.util.Log
import com.nexgo.oaf.apiv3.emv.AidEntity
import com.nexgo.oaf.apiv3.emv.CapkEntity
import com.nexgo.wayapos.core.postemplate.Pos
import com.nexgo.wayapos.core.postemplate.emv.CardReaderState
import com.nexgo.wayapos.core.postemplate.emv.EMVProcess
import com.nexgo.wayapos.core.postemplate.models.CardSlotType
import com.nexgo.wayapos.core.postemplate.models.TransactionInfo
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.withContext
import timber.log.Timber

class TransactionProcessorImpl(private val pos: Pos) : TransactionProcessor {
    private val _transactionStateFlow: MutableStateFlow<TransactionState> = MutableStateFlow(TransactionState.Init)
    override val transactionStateFlow: StateFlow<TransactionState> = _transactionStateFlow
    private val _pinLengthEnteredStateFlow: MutableStateFlow<Int> = MutableStateFlow(0)
    override val pinLengthEnteredStateFlow: StateFlow<Int> = _pinLengthEnteredStateFlow

    override fun initializeTerminal(aidList: List<AidEntity>, capkList: List<CapkEntity>) {
        pos.initialize()
            if (aidList.isNotEmpty()) {
                val isAidLoaded = pos.loadAIDs(aidList)
                if (isAidLoaded.not()) {
                    _transactionStateFlow.value = TransactionState.Error("Failed to load AIDs")
                    return
                }
            }
        if (capkList.isNotEmpty()) {
            val isCAPKLoaded = pos.loadCAPKs(capkList)

            if (isCAPKLoaded.not()) {
                _transactionStateFlow.value = TransactionState.Error("Failed to load CAPKs")
                return
            }
        }
        _transactionStateFlow.value = TransactionState.TerminalReady
    }

    override suspend fun startCardReading(cardSlotTypes: List<CardSlotType>) {
        pos.cardReaderStateFlow.collectLatest { state ->
            Timber.d("XXXXX CARD INFO TP $state")
            when (state) {
                CardReaderState.Searching -> {
                    pos.readCard(cardSlotTypes)
                }

                is CardReaderState.CardFound -> {
                    _transactionStateFlow.value = TransactionState.CardReady(state.cardInfo)
                }

                is CardReaderState.OnError -> {
                    _transactionStateFlow.value = TransactionState.Error(state.error.message ?: "Failed to read card")
                }
            }
        }
    }

    override suspend fun startEMVProcess(transactionInfo: TransactionInfo) = withContext(Dispatchers.IO) {
        pos.addEMVProcessListener { emvProcess ->
            Log.d("XXXXX EMVPROCESS", "TP $emvProcess")
            when (emvProcess) {
            EMVProcess.Init -> {
                pos.startEmvProcess(transactionInfo)
            }

            is EMVProcess.OnAppSelected -> {

            }
            is EMVProcess.OnApplicationsReady -> {
                _transactionStateFlow.value = TransactionState.CardApplicationSelection(emvProcess.applications)
            }

            EMVProcess.OnBeforeGPO -> {

            }
            is EMVProcess.OnCardHolderInputPinRequired -> {
                resetPinLength()
                transactionInfo.cardInfo?.isOnlinePin = emvProcess.isOnlinePin
                        _transactionStateFlow.update {
                    TransactionState.CardPinRequest(
                        emvProcess.isOnlinePin,
                        emvProcess.pinTrialsLeft
                    )
                }
            }

            is EMVProcess.OnPinEntered -> {
                transactionInfo.cardInfo?.pinData = emvProcess.pinData
            }

            is EMVProcess.OnlineProcessRequired -> {
                _transactionStateFlow.value = TransactionState.OnlineRequired(transactionInfo)
            }

            EMVProcess.OnCtlsTapAgain -> TODO()

            is EMVProcess.OnError-> {
                _pinLengthEnteredStateFlow.value = 0
                pos.abortEMVProcess()
                _transactionStateFlow.value = TransactionState.Error(emvProcess.error.message ?: "")
            }

            EMVProcess.OnFinish -> TODO()
            EMVProcess.OnGPO -> TODO()
            EMVProcess.OnRemoveCard -> TODO()
            is EMVProcess.OnInfo -> {

            }
            is EMVProcess.OnPinValueUpdated -> {
                _pinLengthEnteredStateFlow.value = emvProcess.length
            }
        }
        }
    }

    private fun resetPinLength() {
        _pinLengthEnteredStateFlow.value = 0
    }

    override fun selectApplication(index: Int) {
        pos.selectApplicationPosition(index)
    }

    override fun getAppLabel(): String {
        return pos.getAppLabel()
    }

    override fun getICCData(): String {
        return pos.getIccData()
    }

    override fun generateSecondAC(rspF55: String, isApproved: Boolean) {
        pos.generateSecondAC(rspF55, isApproved)
    }

    override fun endTransaction() {
        _transactionStateFlow.value = TransactionState.Init
        _pinLengthEnteredStateFlow.value = 0
        pos.abortEMVProcess()
    }
}