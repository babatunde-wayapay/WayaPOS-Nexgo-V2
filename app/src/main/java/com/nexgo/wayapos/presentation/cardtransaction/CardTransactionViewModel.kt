package com.nexgo.wayapos.presentation.cardtransaction

import android.content.Context
import androidx.compose.runtime.MutableState
import androidx.compose.runtime.State
import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.nexgo.oaf.apiv3.emv.AidEntity
import com.nexgo.oaf.apiv3.emv.CapkEntity
import com.nexgo.wayapos.BuildConfig
import com.nexgo.wayapos.core.postemplate.models.AccountType
import com.nexgo.wayapos.core.postemplate.models.CardSlotType
import com.nexgo.wayapos.core.postemplate.models.TerminalInfo
import com.nexgo.wayapos.core.postemplate.models.TransactionInfo
import com.nexgo.wayapos.core.postemplate.models.TransactionType
import com.nexgo.wayapos.core.postemplate.transaction.TransactionProcessor
import com.nexgo.wayapos.core.postemplate.transaction.TransactionState
import com.nexgo.wayapos.data.local.SessionManager
import com.nexgo.wayapos.domain.usescase.KeyExchangeUseCase
import com.nexgo.wayapos.domain.usescase.OnlineTransactionUseCase
import com.nexgo.wayapos.domain.usescase.PersistTransactionUseCase
import com.nexgo.wayapos.emv.AID
import com.nexgo.wayapos.emv.CAPK
import com.nexgo.wayapos.emv.TerminalCapability
import com.nexgo.wayapos.emv.TerminalType.ATTENDED_ONLINE_ONLY
import com.nexgo.wayapos.iso8583.PanEntryMode
import com.nexgo.wayapos.iso8583.PinEntryCapability
import com.nexgo.wayapos.iso8583.PosConditionCode
import com.nexgo.wayapos.iso8583.getResponseMessage
import com.nexgo.wayapos.presentation.cardtransaction.model.CardTransactionNavigationEvent
import com.nexgo.wayapos.presentation.cardtransaction.model.CardTransactionUiState
import com.nexgo.wayapos.presentation.screens.StatusAction
import com.nexgo.wayapos.printing.ReceiptCopy
import com.nexgo.wayapos.printing.ReceiptPrinter
import com.nexgo.wayapos.utils.Field62ToTerminalParamsMap
import com.nexgo.wayapos.utils.generateRandomNumber
import com.nexgo.wayapos.utils.getJsonFromAssets
import com.nexgo.wayapos.utils.orZero
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch
import kotlinx.serialization.json.Json
import org.jpos.iso.ISODate
import timber.log.Timber
import java.io.IOException
import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.ArrayList
import java.util.Date
import java.util.Locale
import javax.inject.Inject

@HiltViewModel
class CardTransactionViewModel @Inject constructor(
    @ApplicationContext private val context: Context,
    private val processor: TransactionProcessor,
    private val json: Json,
    private val keyExchangeUseCase: KeyExchangeUseCase,
    private val sessionManager: SessionManager,
    private val onlineTransactionUseCase: OnlineTransactionUseCase,
    private val persistTransactionUseCase: PersistTransactionUseCase,
    private val receiptPrinter: ReceiptPrinter
): ViewModel() {

    private var onlineProcessJob: Job? = null

    private val accountTypes = AccountType.entries.toList()
    private var accountType: AccountType? = null

    val pinLengthState = processor.pinLengthEnteredStateFlow

    private var transactionAmount: Double = 0.0
    private lateinit var transactionInfo: TransactionInfo

    var formattedTransactionAmount: String = ""
        get() = formatAmount(transactionAmount) ?: "0.00"
        private set



    private val _uiState: MutableState<CardTransactionUiState> = mutableStateOf(CardTransactionUiState.InitializeTransaction)
    val uiState: State<CardTransactionUiState> = _uiState

    private val _navigationEvents = MutableSharedFlow<CardTransactionNavigationEvent>()
    val navigationEvents = _navigationEvents.asSharedFlow()

    init {
        Timber.d("Init Block")
        processor.endTransaction()
//        viewModelScope.launch(Dispatchers.IO) {
//            initializeTransaction()
//        }
    }

    fun initializeTransaction() {
        viewModelScope.launch(Dispatchers.IO) {
            Timber.d("Initialize Transaction")
            Timber.d("IS KE NEDDED: ${sessionManager.isKeyExchangeRequired()}")
            if (sessionManager.isKeyExchangeRequired()) {
                Timber.d("Performing KE in ViewModel")
                _uiState.value = CardTransactionUiState.Loading("Performing Key Exchange", "Please Wait")
                val result = keyExchangeUseCase.invoke(sessionManager.getTerminalID())
                if (result.first) {
                    _uiState.value = CardTransactionUiState.OnEnterAmount
                } else {
                    _uiState.value = CardTransactionUiState.StatusWithDualAction(
                        isSuccessful = false,
                        title = "Key Exchange",
                        message = result.second,
                        positiveAction = StatusAction(
                            title = "Try Again",
                            action = {
                                viewModelScope.launch(Dispatchers.IO) {
                                    performKeyExchange()
                                }
                            }
                        ),
                        negativeAction = StatusAction(
                            title = "Continue",
                            action = {
                                _uiState.value = CardTransactionUiState.OnEnterAmount
                            }
                        )
                    )
                }
            } else {
                _uiState.value = CardTransactionUiState.OnEnterAmount
            }
        }

    }

    private suspend fun performKeyExchange() {
        initializeTransaction()
    }

    private suspend fun collectAndHandleTransactionState() {
        processor.transactionStateFlow.collectLatest(
            transactionStateHandler()
        )
    }

    fun startTransaction(amount: String = "0.00") {
        viewModelScope.launch {
            transactionAmount = amount.toDouble()
            collectAndHandleTransactionState()
        }
    }

    fun isWithinRange(value: String): Boolean {
        val number = value.toDoubleOrNull() ?: return false
        return number in 0.01..1_000_000.0
    }

    private fun transactionStateHandler(): suspend (value: TransactionState) -> Unit =
        { state ->
            Timber.d("TRANSACTION STATE $state")
            when (state) {
                is TransactionState.Init -> {
                    val aidJson = getJsonFromAssets(context, "emv_aid.json")
                    val capkJson = getJsonFromAssets(context, "emv_capk.json")
                    processor.initializeTerminal(
                        aidList = getAIDList(aidJson),
                        capkList = getCAPKList(capkJson)
                    )
                    val params = Field62ToTerminalParamsMap.parse(sessionManager.getParams())

                    transactionInfo = TransactionInfo(
                        amount = transactionAmount,
                        transactionType = TransactionType.CASHADVANCE,
                        rrn = getRRN(),
                        stan = generateRandomNumber(6),
                        terminalInfo = TerminalInfo(
                            terminalId = sessionManager.getTerminalID(),
                            merchantId = params["MerchantID"] ?: "",
                            merchantNameAndLocation = params["MerchantName"] ?: "",
                            tmsMerchantNameAndLocation = params["MerchantName"] ?: "",
                            mcc = params["MerchantCategoryCode"] ?: "",
                            currencyCode = "566",
                            countryCode = "566",
                            panEntryMode = PanEntryMode.ICC_CVV_MAY_BE_CHECKED,
                            pinEntryCapability = PinEntryCapability.CAN_ACCEPT.toString(),
                            posPinCaptureCode = "06",
                            posConditionCode = PosConditionCode.NORMAL_PRESENTMENT,
                            terminalCapability = TerminalCapability.TERMINAL_CAPABILITY_ONLINE_ONLY,
                            terminalType = ATTENDED_ONLINE_ONLY,
                            terminalSerialNumber = sessionManager.getTerminalSerialNumber(),
                        ),
                        dateTime = getCurrentDateTime(),
                        terminalTransactionDateTime = getTerminalTransactionDateTime(),
                        accountType = accountType ?: AccountType.DEFAULT,
                        cashbackAmount = "0.00".trim()?.toDoubleOrNull().orZero,
                        appVersion = BuildConfig.VERSION_NAME,
                    )
                }

                is TransactionState.TerminalReady -> {
                    _uiState.value = CardTransactionUiState.RequestCard
                    //TODO: RF to be done later with proper testing CardSlotType.RF
                    processor.startCardReading(listOf(CardSlotType.ICC))
                }

                is TransactionState.CardReady -> {
                    _uiState.value = CardTransactionUiState.Status(
                        title = "Card Found",
                        message = state.cardInfo.cardSlotType?.name ?: "Empty",
                        isSuccessful = true
                    )

                    when (val slotType = state.cardInfo.cardSlotType) {
                        CardSlotType.RF,
                        CardSlotType.ICC -> {
                            transactionInfo.terminalInfo.panEntryMode = slotType.panEntryMode
                            transactionInfo.cardInfo = state.cardInfo
                            processor.startEMVProcess(transactionInfo)
                        }

                        else -> throw IllegalStateException("Unsupported Card type")
                    }

                }

                is TransactionState.CardApplicationSelection -> TODO()
                is TransactionState.CardPinRequest -> {
                    Timber.d("Card Pin Request Called")
                    _uiState.value = CardTransactionUiState.RequestPin(
                        isOnlinePin = state.isOnlinePin,
                        trialsLeft = state.pinTrialsLeft
                    )
                }

                is TransactionState.Error -> {
                    Timber.d("On  Error ViewModel Called")
                    _uiState.value = CardTransactionUiState.StatusWithSingleAction(
                        title = "Error Occurred",
                        message = state.errorMessage,
                        isSuccessful = false,
                        positiveAction = StatusAction(
                            title = "Go Home",
                            action = {
                                viewModelScope.launch {
                                    _navigationEvents.emit(CardTransactionNavigationEvent.GoHome)
                                }
                            }
                        )
                    )


                }
                TransactionState.OnFallback -> TODO()
                is TransactionState.OnlineRequired -> {
                    performOnlineTransaction(state.transactionInfo)
                }

            }
        }

    private fun performOnlineTransaction(transactionInfo: TransactionInfo) {
        if (onlineProcessJob != null) return
        onlineProcessJob = viewModelScope.launch {
            _uiState.value = CardTransactionUiState.Loading(
                title = "Transaction in progress",
                message = "Please wait..."
            )

            persistTransactionUseCase(transactionInfo)

            onlineTransactionUseCase(transactionInfo)

            handlePrintingBasedOnTransactionStatus(transactionInfo)




//            if (transactionInfo.transactionState == TxState.REQUIRE_AUTO_REVERSAL) {
//                autoReversalUseCase(transactionInfo)
//            }

//            if (!shouldAutoPrint) {
//                _uiState.value = CardPaymentUIState.Status(
//                    isSuccessful = transactionInfo.isTransactionApproved,
//                    title = getResponseMessage(
//                        transactionInfo.responseInfo?.responseCode ?: ""
//                    ),
//                )
//                return@launch
//            }

            //handlePrintingBaseOnTransactionStatus(transactionInfo)
        }
    }

    private fun handlePrintingBasedOnTransactionStatus(transactionInfo: TransactionInfo) {
        if (transactionInfo.isTransactionApproved) {
            _uiState.value = CardTransactionUiState.StatusWithDualAction(
                title = "Transaction Approved",
                message = getResponseMessage(transactionInfo.responseInfo?.responseCode ?: "") ,
                isSuccessful = transactionInfo.isTransactionApproved,
                positiveAction = StatusAction(
                    title = "Print Merchant Copy",
                    action = {
                        viewModelScope.launch(Dispatchers.IO) {
                            printTransactionReceipt("", ReceiptCopy.MERCHANT)
                        }
                    }
                ),
                negativeAction = StatusAction(
                    title = "Go Home",
                    action = {
                        viewModelScope.launch {
                            _navigationEvents.emit(CardTransactionNavigationEvent.GoHome)
                        }
                    }
                )
            )
        } else {
            _uiState.value = CardTransactionUiState.StatusWithDualAction(
                title = "Transaction Failed",
                message = getResponseMessage(transactionInfo.responseInfo?.responseCode ?: "") + "\n Response Code: ${transactionInfo
                    .responseInfo?.responseCode}" ,
                isSuccessful = transactionInfo.isTransactionApproved,
                positiveAction = StatusAction(
                    title = "Print Merchant Copy",
                    action = {
                        viewModelScope.launch(Dispatchers.IO) {
                            printTransactionReceipt("", ReceiptCopy.MERCHANT)
                        }
                    }
                ),
                negativeAction = StatusAction(
                    title = "Go Home",
                    action = {
                        viewModelScope.launch {
                            _navigationEvents.emit(CardTransactionNavigationEvent.GoHome)
                        }
                    }
                )
            )
        }
    }


    private fun printTransactionReceipt(title: String, receiptCopy: ReceiptCopy) {
        viewModelScope.launch {
            _uiState.value = CardTransactionUiState.Loading(
                title = "Printing receipt",
                message = "Please wait..."
            )
            val result = receiptPrinter.printTransactionReceipt(
                transactionInfo,
                receiptCopy,
            )

            result.getOrElse { error ->
                updatePrintingStatusAfterFailedPrinting(title, error.message.orEmpty(), receiptCopy)
            }
            updatePrintingStatusAfterSuccessfulPrinting(title, receiptCopy)
        }
    }

    private fun updatePrintingStatusAfterSuccessfulPrinting(title: String, receiptCopy: ReceiptCopy) {
        _uiState.value = CardTransactionUiState.StatusWithDualAction(
            title = "Print Success",
            message = "Do you want to print the Customer's copy?",
            isSuccessful = transactionInfo.isTransactionApproved,
            positiveAction = StatusAction(
                title = "Print Customer Copy",
                action = {
                    viewModelScope.launch(Dispatchers.IO) {
                        printTransactionReceipt("", ReceiptCopy.CUSTOMER)
                    }
                }
            ),
            negativeAction = StatusAction(
                title = "Go Home",
                action = {
                    viewModelScope.launch {
                        _navigationEvents.emit(CardTransactionNavigationEvent.GoHome)
                    }
                }
            )
        )
    }

    private fun updatePrintingStatusAfterFailedPrinting(title: String, message: String, receiptCopy: ReceiptCopy) {
        _uiState.value = CardTransactionUiState.StatusWithDualAction(
            title = "Printing Failed",
            message =  message,
            isSuccessful = transactionInfo.isTransactionApproved,
            positiveAction = StatusAction(
                title = "Try Again",
                action = {
                    viewModelScope.launch(Dispatchers.IO) {
                        printTransactionReceipt("", receiptCopy)
                    }
                }
            ),
            negativeAction = StatusAction(
                title = "Cancel",
                action = {
                    viewModelScope.launch {
                        _navigationEvents.emit(CardTransactionNavigationEvent.GoHome)
                    }
                }
            )
        )
    }

    private fun getAIDList(data: String?): List<AidEntity> {
        val aidEntityData = json.decodeFromString<List<AID>>(data as String)

        val aidEntityList: MutableList<AidEntity> = ArrayList()
        aidEntityData.forEach { entityData ->
            val aidEntity = AidEntity()
            aidEntity.aid = entityData.aid
            aidEntity.appVerNum = entityData.appVerNum
            aidEntity.asi = entityData.asi ?: 0
            aidEntity.contactlessCvmLimit = entityData.contactlessCvmLimit ?: 0L
            aidEntity.contactlessFloorLimit = entityData.contactlessFloorLimit ?: 0L
            aidEntity.contactlessTransLimit = entityData.contactlessTransLimit ?: 0L
            aidEntity.floorLimit = entityData.floorLimit ?: 0L
            aidEntity.maxTargetPercent = entityData.maxTargetPercent ?: 0
            aidEntity.onlinePinCap = entityData.onlinePinCap ?: 0
            aidEntity.tacDefault = entityData.tacDefault ?: ""
            aidEntity.tacDenial = entityData.tacDenial ?: ""
            aidEntity.tacOnline = entityData.tacOnline
            aidEntity.targetPercent = entityData.targetPercent ?: 0
            aidEntity.threshold = entityData.threshold ?: 0
            aidEntity.transLimit = entityData.transLimit ?: 0L
            aidEntity.setDDOL(entityData.dDOL)
            aidEntityList.add(aidEntity)
        }
        return aidEntityList
    }

    private fun getCAPKList(data: String?): List<CapkEntity> {
        val capkEntityData = json.decodeFromString<List<CAPK>>(data as String)

        val capkEntityList: MutableList<CapkEntity> = ArrayList()
        capkEntityData.forEach { entityData ->
            val capkEntity = CapkEntity()
            capkEntity.arithInd = entityData.arithInd ?: 0
            capkEntity.capkIdx = entityData.capkIdx ?: 0
            capkEntity.checkSum = entityData.checkSum
            capkEntity.expireDate = entityData.expireDate
            capkEntity.exponent = entityData.exponent
            capkEntity.hashInd = entityData.hashInd ?: 0
            capkEntity.modulus = entityData.modulus
            capkEntity.rid = entityData.rid

            capkEntityList.add(capkEntity)
        }
        return capkEntityList
    }

    private fun getRRN(): String {
        return generateRandomNumber(12)
    }

    private fun getCurrentDateTime(): String {
        return ISODate.getDateTime(Date())
    }

    private fun getTerminalTransactionDateTime(): String {
        val dateFormatter = SimpleDateFormat("yyyyMMddHHmmss", Locale.getDefault())
        return dateFormatter.format(Date())
    }

    private val CardSlotType.panEntryMode
        get() = when (this) {
            CardSlotType.ICC -> PanEntryMode.ICC_CVV_MAY_BE_CHECKED
            CardSlotType.RF -> PanEntryMode.AUTO_ENTRY_VIA_CONTACTLESS_ICC
            CardSlotType.SWIPE -> PanEntryMode.MAG_STRIPE
        }

    fun formatAmount(amountStr: Double): String? {
        val formatter = NumberFormat.getNumberInstance(Locale.US).apply {
            minimumFractionDigits = 2
            maximumFractionDigits = 2
        }
        return formatter.format(amountStr)
    }

    override fun onCleared() {
        super.onCleared()
        processor.endTransaction()
        Timber.d("CardViewModel OnCleared Called")
    }

}