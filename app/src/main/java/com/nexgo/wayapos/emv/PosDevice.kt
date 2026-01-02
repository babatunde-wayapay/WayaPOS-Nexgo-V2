package com.nexgo.wayapos.emv

import android.os.Bundle
import android.os.Handler
import android.os.Looper
import com.nexgo.oaf.apiv3.DeviceEngine
import com.nexgo.wayapos.core.postemplate.Pos
import com.nexgo.wayapos.core.postemplate.emv.CardReaderState
import com.nexgo.wayapos.core.postemplate.emv.EMVProcess
import com.nexgo.wayapos.core.postemplate.models.CardInfo
import com.nexgo.wayapos.core.postemplate.models.CardSlotType
import com.nexgo.wayapos.core.postemplate.models.TerminalKeyType
import com.nexgo.wayapos.core.postemplate.models.TransactionInfo
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.serialization.json.Json
import timber.log.Timber
import javax.inject.Inject

class PosDevice @Inject constructor(
    private val json: Json,
    private val deviceEngine: DeviceEngine,
): Pos {

    private val _cardReaderStateFlow: MutableStateFlow<CardReaderState> = MutableStateFlow(CardReaderState.Searching)
    override val cardReaderStateFlow: StateFlow<CardReaderState> = _cardReaderStateFlow

    companion object {
        const val CARD_RESPONSE = 0
        const val PIN_REQD = 1
        const val PIN_UPDATED = 2
        const val ONLINE_REQUIRED = 3
        const val ERROR = -1
    }

    private var cardReaderThread: Thread? = null
    private var emvProcessThread: Thread? = null

    private lateinit var emvProcessListener: (EMVProcess) -> Unit

    private var posTransactionInfo: TransactionInfo? = null

    val processHandler = Handler(Looper.getMainLooper()) { msg ->
        when (msg.what) {
            PIN_REQD -> {
                emvProcessListener(
                    EMVProcess.OnCardHolderInputPinRequired(
                        msg.arg1 == 1,
                        msg.arg2
                    )
                )
            }

            PIN_UPDATED -> {
                emvProcessListener(EMVProcess.OnPinValueUpdated(msg.arg1))
            }

            CARD_RESPONSE -> {
                val bundle = msg.obj as Bundle
                val retCode = msg.arg1
                if (retCode == 1) {
                    val cardInfo = CardInfo(
                        pan = "",
                        expiry = "",
                        track2 = "",
                        cardSlotType = CardSlotType.ICC,
                        cardHolderName = "",
                        sequenceNumber = "",
                        iccData = ""
                    )
                    posTransactionInfo = posTransactionInfo?.copy(cardInfo = cardInfo)
                    Timber.d("Card Response: ${json.encodeToString(posTransactionInfo)}")
                    _cardReaderStateFlow.value = CardReaderState.CardFound(cardInfo)
                } else {
                    _cardReaderStateFlow.value =  CardReaderState.OnError(Throwable("Could not read card"))
                }
            }

            ONLINE_REQUIRED -> {
                val transactionInfo = msg.obj as TransactionInfo
                emvProcessListener(EMVProcess.OnlineProcessRequired(transactionInfo))
            }

            ERROR -> {
                emvProcessListener(EMVProcess.OnError(Throwable(msg.obj.toString())))
            }

        }
        true
    }


    override fun initialize(): Boolean {
        TODO("Not yet implemented")
    }

    override fun loadCAPKs(pks: List<String>): Boolean {
        TODO("Not yet implemented")
    }

    override fun loadAIDs(aids: List<String>): Boolean {
        TODO("Not yet implemented")
    }

    override suspend fun readCard(cardSlotTypes: List<CardSlotType>) {
        TODO("Not yet implemented")
    }

    override fun stopCardReading() {
        TODO("Not yet implemented")
    }

    override fun startEmvProcess(transactionInfo: TransactionInfo) {
        TODO("Not yet implemented")
    }

    override fun printReceipt() {
        TODO("Not yet implemented")
    }

    override fun selectApplicationPosition(index: Int) {
        TODO("Not yet implemented")
    }

    override fun getIccData(): String {
        TODO("Not yet implemented")
    }

    override fun getAppLabel(): String {
        TODO("Not yet implemented")
    }

    override fun getTagValue(tag: String): String {
        TODO("Not yet implemented")
    }

    override fun injectKey(
        key: String,
        terminalKeyType: TerminalKeyType,
        index: Int
    ): Boolean {
        TODO("Not yet implemented")
    }

    override fun addEMVProcessListener(listener: (EMVProcess) -> Unit) {
        TODO("Not yet implemented")
    }

    override fun abortEMVProcess() {
        TODO("Not yet implemented")
    }

    override fun generateSecondAC(rspF55: String, isApproved: Boolean) {
        TODO("Not yet implemented")
    }

}