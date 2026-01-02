package com.nexgo.wayapos.presentation.billpayment.data

import androidx.compose.runtime.MutableState
import androidx.compose.runtime.State
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableDoubleStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.nexgo.wayapos.BuildConfig
import com.nexgo.wayapos.data.local.SessionManager
import com.nexgo.wayapos.data.remote.model.ApiErrorResponse
import com.nexgo.wayapos.data.remote.model.billpayment.DataBundle
import com.nexgo.wayapos.data.remote.model.billpayment.DataProvider
import com.nexgo.wayapos.data.remote.model.billpayment.DataPurchaseRequest
import com.nexgo.wayapos.data.toNonCardTransactionEntity
import com.nexgo.wayapos.domain.model.BillsPayment
import com.nexgo.wayapos.domain.model.DataPlaInfoData
import com.nexgo.wayapos.domain.usescase.wayposUseCases.PersistNonCardTransactionUseCase
import com.nexgo.wayapos.domain.usescase.wayposUseCases.billspayment.GetDataBundlesUseCase
import com.nexgo.wayapos.domain.usescase.wayposUseCases.billspayment.GetDataProvidersUseCase
import com.nexgo.wayapos.domain.usescase.wayposUseCases.billspayment.MakeDataPurchaseUseCase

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
class DataPaymentViewModel @Inject constructor(
    private val getDataProvidersUseCase: GetDataProvidersUseCase,
    private val getDataBundlesUseCase: GetDataBundlesUseCase,
    private val makeDataPurchaseUseCase: MakeDataPurchaseUseCase,
    private val persistNonCardTransactionUseCase: PersistNonCardTransactionUseCase,
    private val sessionManager: SessionManager,
    private val json: Json,
    private val receiptPrinter: ReceiptPrinter
): ViewModel() {


    private val _dataPaymentUiState: MutableState<DataPaymentUiState> = mutableStateOf(DataPaymentUiState.Initialized)
    val dataPaymentUiState: State<DataPaymentUiState> = _dataPaymentUiState

    var wayaDialogModel: WaysDialogModel? by mutableStateOf(null)

    var selectedNetworkProvider by mutableStateOf("")
    var selectedServiceType by mutableStateOf("")
    var selectedDataBundle by mutableStateOf("")
    var selectedDataBundlePrice by mutableStateOf("")
    var selectedDataBundlePriceDouble by mutableDoubleStateOf(0.0)
    var selectedDataCode by mutableStateOf("")
    var phoneNumber by mutableStateOf("")
    var customerName by mutableStateOf("")



    private val dataProviders = mutableListOf<DataProvider>()
    private val dataBundles = mutableListOf<DataBundle>()

    private val _uiEvents = Channel<UiEvent>()
    val uiEvents = _uiEvents.receiveAsFlow()

    fun getDataProviders() {
        viewModelScope.launch {
            _dataPaymentUiState.value = DataPaymentUiState.Loading("Fetching Data Providers")
            val response = getDataProvidersUseCase.invoke()

            if (response.isSuccess) {
                if (response.getOrNull()?.providers != null) {
                    response.getOrNull()?.providers?.forEach {  provider ->
                        provider?.let {
                            dataProviders.add(it)
                        }
                    }
                    _uiEvents.send(UiEvent.ShowToast("Providers gotten successfully" ))
                    _dataPaymentUiState.value = DataPaymentUiState.Initialized
                }
            } else {
                response.getOrElse { throwable ->
                    try {
                        Timber.d("MESSAGE: ${throwable.cause}")
                        Timber.d("MESSAGE: ${throwable.message}")
                        val error = json.decodeFromString<ApiErrorResponse>(throwable.message!!)
                        Timber.d("error: ${error.message}")
                        _uiEvents.send(UiEvent.ShowToast(error.message ?: "An Error Occurred"))
                        _dataPaymentUiState.value = DataPaymentUiState.Initialized
                    } catch (e: Exception) {
                        _uiEvents.send(UiEvent.ShowToast(e.message ?: "An Error Occurred"))
                        _dataPaymentUiState.value = DataPaymentUiState.Initialized
                    }
                }
            }
        }
    }

    fun getDataBundles(selectedServiceType: String) {
        viewModelScope.launch {
            _dataPaymentUiState.value = DataPaymentUiState.Loading("Fetching Data Bundles")
            val response = getDataBundlesUseCase.invoke(selectedServiceType)

            if (response.isSuccess) {
                if (response.getOrNull()?.dataBundles != null) {
                    response.getOrNull()?.dataBundles?.forEach {  provider ->
                        provider?.let {
                            dataBundles.add(it)
                        }
                    }
                    _uiEvents.send(UiEvent.ShowToast("Data Bundles gotten successfully" ))
                    _dataPaymentUiState.value = DataPaymentUiState.DataProviderSelected
                    selectedDataBundle = ""
                }
            } else {
                response.getOrElse { throwable ->
                    try {
                        Timber.d("MESSAGE: ${throwable.cause}")
                        val error = json.decodeFromString<ApiErrorResponse>(throwable.message!!)
                        Timber.d("error: ${error.message}")
                        _uiEvents.send(UiEvent.ShowToast(error.message ?: "An Error Occurred"))
                        _dataPaymentUiState.value = DataPaymentUiState.DataProviderSelected
                        selectedDataBundle = ""
                    } catch (e: Exception) {
                        _uiEvents.send(UiEvent.ShowToast(e.message ?: "An Error Occurred"))
                        _dataPaymentUiState.value = DataPaymentUiState.DataProviderSelected
                    }
                }
            }
        }
    }

    fun isFormValid() = selectedNetworkProvider.isNotEmpty() && selectedDataBundle.isNotEmpty() && selectedDataBundlePrice.isNotEmpty()
            && phoneNumber.isNotEmpty() && customerName.isNotEmpty()

    fun confirmDataPurchaseDetails() {
        _dataPaymentUiState.value = DataPaymentUiState.ConfirmationDetails(
            selectedNetwork = selectedNetworkProvider,
            selectedDataBundle = selectedDataBundle,
            selectedDataBundlePrice = selectedDataBundlePrice,
            phoneNumber = phoneNumber,
            customerName = customerName
        )
    }

    @OptIn(ExperimentalTime::class)
    fun makeDataBundlePayment() {
        viewModelScope.launch(Dispatchers.IO) {
            _dataPaymentUiState.value = DataPaymentUiState.Loading("Performing Transaction")

            val reference = "POS_DATA_REF_${generateRandomNumber(11)}"

            val response = makeDataPurchaseUseCase.invoke(
                DataPurchaseRequest(
                    amount = selectedDataBundlePriceDouble,
                    userId = sessionManager.getUserId(),
                    dataCode = selectedDataCode,
                    accountNumber = sessionManager.getUserAccountNumber(),
                    reference = reference,
                    serviceType = selectedServiceType,
                    phone = phoneNumber,
                    customerName = customerName,
                    customerEmail = "",
                    terminalId = sessionManager.getTerminalIDFromLogin(),
                    agentId = ""
                )
            )

            val date = Date(Clock.System.now().toEpochMilliseconds())

            val isSuccessful = response.getOrNull()?.success

            val billsPayment = BillsPayment(
                amount = selectedDataBundlePriceDouble.toString(),
                paymentChannelKey = PaymentChannelKey.BILLS_PAYMENT,
                customerName = customerName,
                customerEmail = "",
                customerPhone = phoneNumber,
                serviceProvider = selectedNetworkProvider,
                serviceType = selectedServiceType,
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
                dataInfo = DataPlaInfoData(
                    provider = selectedNetworkProvider,
                    dataPlan = selectedDataBundle,
                    phoneNumber = phoneNumber,
                    amount = selectedDataBundlePriceDouble.toString(),
                    customerName = customerName,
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
                    _dataPaymentUiState.value = DataPaymentUiState.StatusWithDualAction(
                        title = result?.message ?: "Transaction Success",
                        message = "$selectedDataBundle  to $phoneNumber",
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
                    _dataPaymentUiState.value = DataPaymentUiState.StatusWithDualAction(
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
                        Timber.d("MESSAGE: ${throwable.message}")
                        val error = json.decodeFromString<ApiErrorResponse>(throwable.message!!)
                        Timber.d("error: ${error.message}")
                        _uiEvents.send(UiEvent.ShowToast(error.message ?: "An Error Occurred"))
                        _dataPaymentUiState.value = DataPaymentUiState.StatusWithDualAction(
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
                        _dataPaymentUiState.value = DataPaymentUiState.StatusWithDualAction(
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

    private fun printBillPaymentReceipt(billsPayment: BillsPayment, receiptCopy: ReceiptCopy) {
        viewModelScope.launch {
            _dataPaymentUiState.value = DataPaymentUiState.Loading(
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
        _dataPaymentUiState.value = DataPaymentUiState.StatusWithDualAction(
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

        _dataPaymentUiState.value = DataPaymentUiState.StatusWithDualAction(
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
        _dataPaymentUiState.value = DataPaymentUiState.StatusWithDualAction(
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

        _dataPaymentUiState.value = DataPaymentUiState.StatusWithDualAction(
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




    fun showDataProvidersDialog() {
        viewModelScope.launch(Dispatchers.IO) {
            wayaDialogModel = WaysDialogModel.DataProvidersDialog(dataProviders)
        }
    }

    fun showDataBundlesDialog() {
        viewModelScope.launch(Dispatchers.IO) {
            wayaDialogModel = WaysDialogModel.DataBundlesDialog(dataBundles)
        }
    }

    fun dismissDialog(
        model: WaysDialogModel,
        selectedServiceType: String = ""
    ) {
        viewModelScope.launch(Dispatchers.IO) {
            wayaDialogModel = null
            when(model) {
                is WaysDialogModel.DataProvidersDialog -> {
                    delay(1000L)
                    if (selectedServiceType.isNotEmpty()) {
                        getDataBundles(selectedServiceType)
                    }
                }
                else -> {}
            }
        }
    }



    sealed class UiEvent {
        data class ShowToast(val message: String) : UiEvent()
        data object Success: UiEvent()
        data object GoHome: UiEvent()
    }

}