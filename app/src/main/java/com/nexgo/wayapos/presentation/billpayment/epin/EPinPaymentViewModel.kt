package com.nexgo.wayapos.presentation.billpayment.epin

import androidx.compose.runtime.MutableState
import androidx.compose.runtime.State
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.nexgo.wayapos.BuildConfig
import com.nexgo.wayapos.data.local.SessionManager
import com.nexgo.wayapos.data.remote.model.ApiErrorResponse
import com.nexgo.wayapos.data.remote.model.billpayment.EPinBundle
import com.nexgo.wayapos.data.remote.model.billpayment.EPinProvider
import com.nexgo.wayapos.data.remote.model.billpayment.EpinPurchaseRequest
import com.nexgo.wayapos.data.toNonCardTransactionEntity
import com.nexgo.wayapos.domain.model.BillsPayment
import com.nexgo.wayapos.domain.model.EPinInfoData
import com.nexgo.wayapos.domain.usescase.wayposUseCases.PersistNonCardTransactionUseCase
import com.nexgo.wayapos.domain.usescase.wayposUseCases.billspayment.GetEPinBundlesUseCase
import com.nexgo.wayapos.domain.usescase.wayposUseCases.billspayment.GetEPinProvidersUseCase
import com.nexgo.wayapos.domain.usescase.wayposUseCases.billspayment.MakeEPinBundlePurchaseUseCase

import com.nexgo.wayapos.presentation.components.model.WaysDialogModel
import com.nexgo.wayapos.presentation.screens.StatusAction
import com.nexgo.wayapos.printing.ReceiptCopy
import com.nexgo.wayapos.printing.ReceiptPrinter
import com.nexgo.wayapos.utils.PaymentChannelKey
import com.nexgo.wayapos.utils.datetimeYyyyMmDdHhMmSs
import com.nexgo.wayapos.utils.generateRandomNumber

import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.launch
import kotlinx.serialization.json.Json
import timber.log.Timber
import java.sql.Date
import javax.inject.Inject
import kotlin.time.Clock
import kotlin.time.ExperimentalTime

@HiltViewModel
class EPinPaymentViewModel @Inject constructor(
    private val getEPinProvidersUseCase: GetEPinProvidersUseCase,
    private val getEPinBundlesUseCase: GetEPinBundlesUseCase,
    private val makeEPinBundlePurchaseUseCase: MakeEPinBundlePurchaseUseCase,
    private val persistNonCardTransactionUseCase: PersistNonCardTransactionUseCase,
    private val sessionManager: SessionManager,
    private val json: Json,
    private val receiptPrinter: ReceiptPrinter
): ViewModel() {


    private val _ePinPaymentUiState: MutableState<EPinPaymentUiState> = mutableStateOf(EPinPaymentUiState.Initialized)
    val ePinPaymentUiState: State<EPinPaymentUiState> = _ePinPaymentUiState


    var wayaDialogModel: WaysDialogModel? by mutableStateOf(null)

    private val _uiEvents = Channel<UiEvent>()
    val uiEvents = _uiEvents.receiveAsFlow()

    private val ePinProviders = mutableListOf<EPinProvider>()
    private val ePinProviderBundles = mutableListOf<EPinBundle>()

    var selectedEPinProvider by mutableStateOf("")
    var selectedEPinProviderServiceType by mutableStateOf("")
    var selectedEPinProviderBundle by mutableStateOf("")
    var isBundlesLoaded by mutableStateOf(false)

    var selectedEPinBundleAmount by mutableStateOf("")

    var customerName by mutableStateOf("")
    var customerEmail by mutableStateOf("")



    fun getEPinProviders() {
        viewModelScope.launch {
            _ePinPaymentUiState.value = EPinPaymentUiState.Loading("Fetching E-Pin Providers")
            val response = getEPinProvidersUseCase.invoke()

            if (response.isSuccess) {
                if (response.getOrNull()?.responseData != null) {
                    ePinProviderBundles.clear()
                    response.getOrNull()?.responseData?.providers?.forEach {  provider ->
                        provider?.let {
                            ePinProviders.add(it)
                        }
                    }
                    _uiEvents.send(UiEvent.ShowToast("Providers gotten successfully" ))
                    _ePinPaymentUiState.value = EPinPaymentUiState.Initialized
                } else {
                    _uiEvents.send(UiEvent.ShowToast(response.getOrNull()?.message ?: "An Error Occured"))
                    _ePinPaymentUiState.value = EPinPaymentUiState.Initialized
                }
            } else {
                response.getOrElse { throwable ->
                    try {
                        Timber.d("MESSAGE: ${throwable.cause}")
                        val error = json.decodeFromString<ApiErrorResponse>(throwable.message!!)
                        Timber.d("error: ${error.message}")
                        _uiEvents.send(UiEvent.ShowToast(error.message ?: "An Error Occurred"))
                        _ePinPaymentUiState.value = EPinPaymentUiState.Initialized
                    } catch (e: Exception) {
                        _uiEvents.send(UiEvent.ShowToast("An Error Occurred"))
                        _ePinPaymentUiState.value = EPinPaymentUiState.Initialized
                    }
                }
            }
        }
    }

    fun getEPinProverBundles(selectedServiceType: String) {
        viewModelScope.launch {
            _ePinPaymentUiState.value = EPinPaymentUiState.Loading("Fetching E-Pin Bundles")
            val response = getEPinBundlesUseCase.invoke(selectedServiceType)
            isBundlesLoaded = false

            if (response.isSuccess) {
                if (response.getOrNull()?.responseData != null) {
                    ePinProviderBundles.clear()
                    response.getOrNull()?.responseData?.forEach {  bouquet ->
                        bouquet.let {
                            ePinProviderBundles.add(it)
                        }
                    }
                    _uiEvents.send(UiEvent.ShowToast("E-Pin Bundles gotten successfully" ))
                    _ePinPaymentUiState.value = EPinPaymentUiState.Initialized
                    selectedEPinProviderBundle = ""
                    isBundlesLoaded = true
                } else {
                    _uiEvents.send(UiEvent.ShowToast(response.getOrNull()?.message ?: "An Error Occurred"))
                    _ePinPaymentUiState.value = EPinPaymentUiState.Initialized
                }
            } else {
                response.getOrElse { throwable ->
                    try {
                        Timber.d("Cause: ${throwable.cause}")
                        Timber.d("MESSAGE: ${throwable.message}")
                        val error = json.decodeFromString<ApiErrorResponse>(throwable.message!!)
                        Timber.d("error: ${error.message}")
                        _uiEvents.send(UiEvent.ShowToast(error.message ?: "An Error Occurred"))
                        _ePinPaymentUiState.value = EPinPaymentUiState.Initialized
                        selectedEPinProviderBundle = ""
                    } catch (e: Exception) {
                        _uiEvents.send(UiEvent.ShowToast("An Error Occurred"))
                        _ePinPaymentUiState.value = EPinPaymentUiState.Initialized
                        selectedEPinProviderBundle = ""
                    }
                }
            }
        }
    }

    @OptIn(ExperimentalTime::class)
    fun makeEPinPayment() {
        viewModelScope.launch(Dispatchers.IO) {
            _ePinPaymentUiState.value = EPinPaymentUiState.Loading("Performing Transaction")

            val reference = "POS_DATA_REF_${generateRandomNumber(11)}"

            val response = makeEPinBundlePurchaseUseCase.invoke(
                EpinPurchaseRequest(
                    amount = selectedEPinBundleAmount,
                    userId = sessionManager.getUserId(),
                    accountNumber = sessionManager.getUserAccountNumber(),
                    reference = reference,
                    pinCode = selectedEPinBundleAmount,
                    numberOfPins = 1,
                    serviceType = selectedEPinProviderServiceType,
                    customerName = customerName,
                    customerEmail = customerEmail,
                    terminalId = sessionManager.getTerminalIDFromLogin(),
                    agentId = ""
                )
            )

            val date = Date(Clock.System.now().toEpochMilliseconds())

            val isSuccessful = response.getOrNull()?.success

            val billsPayment = BillsPayment(
                amount = selectedEPinBundleAmount,
                paymentChannelKey = PaymentChannelKey.BILLS_PAYMENT,
                customerName = customerName,
                customerEmail = customerEmail,
                customerPhone = "",
                serviceProvider = selectedEPinProvider,
                serviceType = selectedEPinProviderServiceType,
                reference = reference,
                date = date,
                dateTime = date.datetimeYyyyMmDdHhMmSs(),
                terminalId = sessionManager.getTerminalIDFromLogin(),
                merchantId = sessionManager.getMerchantID(),
                status = response.getOrNull()?.message ?: "",
                isSuccessful = isSuccessful == true,
                responseCode = if (isSuccessful == true) "00" else "96",
                responseMessage = response.getOrNull()?.message ?: "NA",
                appVersion = BuildConfig.VERSION_NAME,
                ePinInfo = EPinInfoData(
                    provider = selectedEPinProvider,
                    bundle = selectedEPinProviderBundle,
                    amount = selectedEPinBundleAmount,
                    customerName = customerName,
                    customerEmail = customerEmail,
                    pinList = response.getOrNull()?.innerResponseData?.responseData?.pins ?: emptyList(),
                    pinDataList = json.encodeToString(response.getOrNull()?.innerResponseData?.responseData?.pins)
                )
            )


            Timber.d("Bill Payment: $billsPayment")

            val isTransactionSaved = persistNonCardTransactionUseCase.invoke(billsPayment.toNonCardTransactionEntity())
            Timber.d("Is Bill Payment Saved: $isTransactionSaved")

            if (response.isSuccess) {
                val result = response.getOrNull()
                if (isSuccessful == true) {
                    Timber.d("Result: ${result?.message}")
                    Timber.d("Code: ${result?.innerResponseData?.status}")
                    _uiEvents.send(UiEvent.ShowToast(result?.message ?: "Success"))
                    _ePinPaymentUiState.value = EPinPaymentUiState.StatusWithDualAction(
                        title = result?.message ?: "Transaction Success",
                        message = response.getOrNull()?.innerResponseData?.message ?: "" ,
                        isSuccessful = isSuccessful,
                        positiveAction = StatusAction(
                            title = "Print Merchant Copy",
                            action = {
                                viewModelScope.launch(Dispatchers.IO) {
                                    printBillPaymentReceipt(billsPayment, ReceiptCopy.MERCHANT)
                                }
                            }
                        ),
                        negativeAction = StatusAction(
                            title = "Go Home",
                            action = {
                                viewModelScope.launch {
                                    _uiEvents.send(UiEvent.GoHome)
                                }
                            }
                        )
                    )
                } else {
                    Timber.d("Result: ${result?.message}")
                    _uiEvents.send(UiEvent.ShowToast(result?.message ?: "Transaction Failed"))
                    _ePinPaymentUiState.value = EPinPaymentUiState.StatusWithDualAction(
                        title = "Transaction  Failed",
                        message = result?.message ?: "Failed",
                        isSuccessful = false,
                        positiveAction = StatusAction(
                            title = "Print Merchant Copy",
                            action = {
                                viewModelScope.launch(Dispatchers.IO) {
                                    printBillPaymentReceipt(billsPayment, ReceiptCopy.MERCHANT)
                                }
                            }
                        ),
                        negativeAction = StatusAction(
                            title = "Go Home",
                            action = {
                                viewModelScope.launch {
                                    _uiEvents.send(UiEvent.GoHome)
                                }
                            }
                        )
                    )
                }
            } else {
                response.getOrElse { throwable ->
                    try {
                        Timber.d("MESSAGE: ${throwable.cause}")
                        val error = json.decodeFromString<ApiErrorResponse>(throwable.message!!)
                        Timber.d("error: ${error.message}")
                        _uiEvents.send(UiEvent.ShowToast(error.message ?: "An Error Occurred"))
                        _ePinPaymentUiState.value = EPinPaymentUiState.StatusWithDualAction(
                            title = "Transaction  Failed",
                            message = error.message ?: "Failed",
                            isSuccessful = false,
                            positiveAction = StatusAction(
                                title = "Print Merchant Copy",
                                action = {
                                    viewModelScope.launch(Dispatchers.IO) {
                                        printBillPaymentReceipt(billsPayment, ReceiptCopy.MERCHANT)
                                    }
                                }
                            ),
                            negativeAction = StatusAction(
                                title = "Go Home",
                                action = {
                                    viewModelScope.launch {
                                        _uiEvents.send(UiEvent.GoHome)
                                    }
                                }
                            )
                        )
                    } catch (e: Exception) {
                        _uiEvents.send(UiEvent.ShowToast(e.message ?: "An Error Occurred"))
                        _ePinPaymentUiState.value = EPinPaymentUiState.StatusWithDualAction(
                            title = "Transaction  Failed",
                            message = "Failed",
                            isSuccessful = false,
                            positiveAction = StatusAction(
                                title = "Print Merchant Copy",
                                action = {
                                    viewModelScope.launch(Dispatchers.IO) {
                                        printBillPaymentReceipt(billsPayment, ReceiptCopy.MERCHANT)
                                    }
                                }
                            ),
                            negativeAction = StatusAction(
                                title = "Go Home",
                                action = {
                                    viewModelScope.launch {
                                        _uiEvents.send(UiEvent.GoHome)
                                    }
                                }
                            )
                        )
                    }

                }
            }
        }
    }

    fun confirmPurchaseDetails() {
        _ePinPaymentUiState.value = EPinPaymentUiState.ConfirmPaymentDetails(
            selectedEPinProvider = selectedEPinProvider,
            selectedEPinBundle = selectedEPinProviderBundle,
            amount = selectedEPinBundleAmount,
            customerName = customerName,
            customerEmail = customerEmail
        )
    }

    private fun printBillPaymentReceipt(billsPayment: BillsPayment, receiptCopy: ReceiptCopy) {
        viewModelScope.launch {
            _ePinPaymentUiState.value = EPinPaymentUiState.Loading(
                message = "Printing receipt\nPlease wait..."
            )

            val result = receiptPrinter.printBillsPaymentReceipt(
                billsPayment,
                receiptCopy,
            )

            result.getOrElse { error ->
                updatePrintingStatusAfterFailedPrinting(billsPayment,error.message.orEmpty(), receiptCopy)
            }
            updatePrintingStatusAfterSuccessfulPrinting(billsPayment, receiptCopy)
        }
    }

    private fun updatePrintingStatusAfterSuccessfulPrinting(billsPayment: BillsPayment, receiptCopy: ReceiptCopy) {
        _ePinPaymentUiState.value = EPinPaymentUiState.StatusWithDualAction(
            title = "Print Success",
            message = "Do you want to print the Customer's copy?",
            isSuccessful = true,
            positiveAction = StatusAction(
                title = "Print Customer Copy",
                action = {
                    viewModelScope.launch(Dispatchers.IO) {
                        printBillPaymentReceipt(billsPayment, ReceiptCopy.CUSTOMER)
                    }
                }
            ),
            negativeAction = StatusAction(
                title = "Go Home",
                action = {
                    viewModelScope.launch {
                        _uiEvents.send(UiEvent.GoHome)
                    }
                }
            )
        )

        _ePinPaymentUiState.value = EPinPaymentUiState.StatusWithDualAction(
            title = "Print Success",
            message = "Do you want to print the Customer's copy?",
            isSuccessful = true,
            positiveAction = StatusAction(
                title = "Print Customer Copy",
                action = {
                    viewModelScope.launch(Dispatchers.IO) {
                        printBillPaymentReceipt(billsPayment, ReceiptCopy.CUSTOMER)
                    }
                }
            ),
            negativeAction = StatusAction(
                title = "Go Home",
                action = {
                    viewModelScope.launch {
                        _uiEvents.send(UiEvent.GoHome)
                    }
                }
            )
        )
    }

    private fun updatePrintingStatusAfterFailedPrinting(billsPayment: BillsPayment, message: String, receiptCopy: ReceiptCopy) {
        _ePinPaymentUiState.value = EPinPaymentUiState.StatusWithDualAction(
            title = "Printing Failed",
            message =  message,
            isSuccessful = false,
            positiveAction = StatusAction(
                title = "Try Again",
                action = {
                    viewModelScope.launch(Dispatchers.IO) {
                        printBillPaymentReceipt(billsPayment, receiptCopy)
                    }
                }
            ),
            negativeAction = StatusAction(
                title = "Cancel",
                action = {
                    viewModelScope.launch {
                        _uiEvents.send(UiEvent.GoHome)
                    }
                }
            )
        )

        _ePinPaymentUiState.value = EPinPaymentUiState.StatusWithDualAction(
            title = "Printing Failed",
            message =  message,
            isSuccessful = false,
            positiveAction = StatusAction(
                title = "Try Again",
                action = {
                    viewModelScope.launch(Dispatchers.IO) {
                        printBillPaymentReceipt(billsPayment, receiptCopy)
                    }
                }
            ),
            negativeAction = StatusAction(
                title = "Cancel",
                action = {
                    viewModelScope.launch {
                        _uiEvents.send(UiEvent.GoHome)
                    }
                }
            )
        )
    }

    fun showEPinProvidersDialog() {
        viewModelScope.launch(Dispatchers.IO) {
            wayaDialogModel = WaysDialogModel.EPinProvidersDialog(ePinProviders)
        }
    }

    fun showEPinBundleDialog() {
        viewModelScope.launch(Dispatchers.IO) {
            wayaDialogModel = WaysDialogModel.EPinBundlesDialog(ePinProviderBundles)
        }
    }

    fun dismissDialog(
        model: WaysDialogModel,
        selectedServiceType: String = ""
    ) {
        viewModelScope.launch(Dispatchers.IO) {
            wayaDialogModel = null
            when(model) {
                is WaysDialogModel.EPinProvidersDialog -> {
                    delay(1000L)
                    if (selectedServiceType.isNotEmpty()) {
                        getEPinProverBundles(selectedServiceType)
                    }
                }
                else -> {

                }
            }
        }
    }

    fun isValidPurchase(): Boolean {
        return selectedEPinProvider.isNotEmpty() && selectedEPinProviderBundle.isNotEmpty()
                && selectedEPinBundleAmount.isNotEmpty() && customerName.isNotEmpty() && customerEmail.isNotEmpty()
    }

    sealed class UiEvent {
        data class ShowToast(val message: String) : UiEvent()
        data object Success: UiEvent()
        data object GoHome: UiEvent()
    }

}