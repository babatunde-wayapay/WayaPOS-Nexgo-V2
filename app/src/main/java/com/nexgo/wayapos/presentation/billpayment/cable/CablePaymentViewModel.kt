package com.nexgo.wayapos.presentation.billpayment.cable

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
import com.nexgo.wayapos.data.remote.model.billpayment.AvailablePricingOption
import com.nexgo.wayapos.data.remote.model.billpayment.CablePurchaseRequest
import com.nexgo.wayapos.data.remote.model.billpayment.CableTvBouquet
import com.nexgo.wayapos.data.remote.model.billpayment.CableTvProvider
import com.nexgo.wayapos.data.remote.model.billpayment.validation.BillPaymentValidationRequest
import com.nexgo.wayapos.data.toNonCardTransactionEntity
import com.nexgo.wayapos.domain.model.BillsPayment
import com.nexgo.wayapos.domain.model.CableTvInfoData
import com.nexgo.wayapos.domain.usescase.wayposUseCases.PersistNonCardTransactionUseCase
import com.nexgo.wayapos.domain.usescase.wayposUseCases.billspayment.GetCableProviderBouquetsUseCase
import com.nexgo.wayapos.domain.usescase.wayposUseCases.billspayment.GetCableProvidersUseCase
import com.nexgo.wayapos.domain.usescase.wayposUseCases.billspayment.MakeCablePurchaseUseCase
import com.nexgo.wayapos.domain.usescase.wayposUseCases.billspayment.ValidateCustomerUseCase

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
import java.lang.Exception
import java.sql.Date
import javax.inject.Inject
import kotlin.collections.forEach
import kotlin.time.Clock
import kotlin.time.ExperimentalTime

@HiltViewModel
class CablePaymentViewModel @Inject constructor(
    private val validateCustomerUseCase: ValidateCustomerUseCase,
    private val getCableProvidersUseCase: GetCableProvidersUseCase,
    private val getCableProviderBouquetsUseCase: GetCableProviderBouquetsUseCase,
    private val makeCablePurchaseUseCase: MakeCablePurchaseUseCase,
    private val persistNonCardTransactionUseCase: PersistNonCardTransactionUseCase,
    private val sessionManager: SessionManager,
    private val json: Json,
    private val receiptPrinter: ReceiptPrinter
): ViewModel() {


    private val _cablePaymentUiState: MutableState<CablePaymentUiState> = mutableStateOf(CablePaymentUiState.Initialized)
    val cablePaymentUiState: State<CablePaymentUiState> = _cablePaymentUiState

    var wayaDialogModel: WaysDialogModel? by mutableStateOf(null)

    private val cableProviders = mutableListOf<CableTvProvider>()
    private val selectedCableProviderBouquets = mutableListOf<CableTvBouquet>()
    private val selectedCableBouquetPrices = mutableListOf<AvailablePricingOption>()

    var selectedCableProvider by mutableStateOf("")
    var selectedCableServiceType by mutableStateOf("")
    var selectedCableBouquet by mutableStateOf("")
    var selectedCableBouquetProductCode by mutableStateOf("")
    var selectedCableBouquetAmount by mutableStateOf(0.0)
    var selectedCableBouquetMonthsPaidFor by mutableStateOf("")
    var selectedBouquetPriceOption by mutableStateOf("")



    var smartCardNumber by mutableStateOf("")
    var customerName by mutableStateOf("")
    var customerEmail by mutableStateOf("")



    private val _uiEvents = Channel<UiEvent>()
    val uiEvents = _uiEvents.receiveAsFlow()

    fun getCableProviders() {
        viewModelScope.launch {
            _cablePaymentUiState.value = CablePaymentUiState.Loading("Fetching Cable Providers")
            val response = getCableProvidersUseCase.invoke()

            if (response.isSuccess) {
                if (response.getOrNull()?.providers != null) {
                    response.getOrNull()?.providers?.forEach {  provider ->
                        provider?.let {
                            cableProviders.add(it)
                        }
                    }
                    _uiEvents.send(UiEvent.ShowToast("Providers gotten successfully" ))
                    _cablePaymentUiState.value = CablePaymentUiState.Initialized
                }
            } else {
                response.getOrElse { throwable ->
                    try {
                        Timber.d("MESSAGE: ${throwable.cause}")
                        val error = json.decodeFromString<ApiErrorResponse>(throwable.message!!)
                        Timber.d("error: ${error.message}")
                        _uiEvents.send(UiEvent.ShowToast(error.message ?: "An Error Occurred"))
                        _cablePaymentUiState.value = CablePaymentUiState.Initialized
                    } catch (e: Exception) {
                        _uiEvents.send(UiEvent.ShowToast("An Error Occurred"))
                        _cablePaymentUiState.value = CablePaymentUiState.Initialized
                    }
                }
            }
        }
    }

    fun getCableBouquets(selectedServiceType: String) {
        viewModelScope.launch {
            _cablePaymentUiState.value = CablePaymentUiState.Loading("Fetching Cable Bouquets")
            val response = getCableProviderBouquetsUseCase.invoke(selectedServiceType)

            if (response.isSuccess) {
                if (response.getOrNull()?.responseData != null) {
                    response.getOrNull()?.responseData?.forEach {  bouquet ->
                        bouquet.let {
                            selectedCableProviderBouquets.add(it)
                        }
                    }
                    _uiEvents.send(UiEvent.ShowToast("Cable Bouquets gotten successfully" ))
                    _cablePaymentUiState.value = CablePaymentUiState.Initialized
                    selectedCableBouquet = ""
                }
            } else {
                response.getOrElse { throwable ->
                    Timber.d("MESSAGE: ${throwable.cause}")
                    val error = json.decodeFromString<ApiErrorResponse>(throwable.message!!)
                    Timber.d("error: ${error.message}")
                    _uiEvents.send(UiEvent.ShowToast(error.message ?: "An Error Occurred"))
                    _cablePaymentUiState.value = CablePaymentUiState.Initialized
                    selectedCableBouquet = ""
                }
            }
        }
    }

    fun validateCustomerSmartCardNumber() {
        viewModelScope.launch {
            _cablePaymentUiState.value = CablePaymentUiState.Loading("Validating IUC/SmartCard Number")

            val response = validateCustomerUseCase.invoke(
                BillPaymentValidationRequest(
                    accountNumber = smartCardNumber,
                    serviceType = selectedCableServiceType
                )
            )

            val bouquetResponse = getCableProviderBouquetsUseCase.invoke(selectedCableServiceType)

            if (bouquetResponse.isSuccess) {
                if (bouquetResponse.getOrNull()?.responseData != null) {
                    bouquetResponse.getOrNull()?.responseData?.forEach {  bouquet ->
                        bouquet.let {
                            selectedCableProviderBouquets.add(it)
                        }
                    }
                }
            }

            if (response.isSuccess) {
                if (response.getOrNull()?.innerResponseData?.validationData != null) {
                    Timber.d("response.getOrNull()?.message  ?: Validation Successful")
                    _uiEvents.send(UiEvent.ShowToast(response.getOrNull()?.message  ?: "Validation Successful"))
                    _cablePaymentUiState.value = CablePaymentUiState.CustomerValidated(
                        customerName = response.getOrNull()?.innerResponseData?.validationData?.user?.name ?: "",
                        smartCardNumber = response.getOrNull()?.innerResponseData?.validationData?.user?.accountNumber ?: "",
                        accountStatus = response.getOrNull()?.innerResponseData?.validationData?.user?.rawOutput?.accountStatus ?: "",
                    )
                    customerName = response.getOrNull()?.innerResponseData?.validationData?.user?.name ?: ""
                } else {
                    Timber.d(response.getOrNull()?.message ?: "Validation Failed")
                    _uiEvents.send(UiEvent.ShowToast(response.getOrNull()?.innerResponseData?.message  ?: "Validation Failed"))
                    _cablePaymentUiState.value = CablePaymentUiState.Initialized
                }
            } else {
                response.getOrElse { throwable ->
                    try {
                        Timber.d("MESSAGE: ${throwable.cause}")
                        val error = json.decodeFromString<ApiErrorResponse>(throwable.message!!)
                        Timber.d("error: ${error.message}")
                        _uiEvents.send(UiEvent.ShowToast(error.message ?: "An Error Occurred"))
                        _cablePaymentUiState.value = CablePaymentUiState.Initialized
                    } catch (e: Exception) {
                        _uiEvents.send(UiEvent.ShowToast("An Error Occurred"))
                        _cablePaymentUiState.value = CablePaymentUiState.Initialized
                    }
                }
            }
        }
    }

    fun confirmPaymentDetails(
        customerName: String,
        smartCardNumber: String,
        accountStatus: String,
        customerEmail: String,
        serviceProvider: String,
        serviceType: String,
        bouquet: String,
        priceOption: String
    ) {
        _cablePaymentUiState.value = CablePaymentUiState.ConfirmPaymentDetails(
            customerName = customerName,
            smartCardNumber = smartCardNumber,
            accountStatus = accountStatus,
            customerEmail = customerEmail,
            serviceProvider = serviceProvider,
            serviceType = serviceType,
            bouquet = bouquet,
            priceOption = priceOption
        )
    }

    @OptIn(ExperimentalTime::class)
    fun makeCablePayment() {
        viewModelScope.launch(Dispatchers.IO) {
            _cablePaymentUiState.value = CablePaymentUiState.Loading("Performing Transaction")

            val reference = "POS_CABLE_REF_${generateRandomNumber(11)}"

            val response = makeCablePurchaseUseCase.invoke(
                CablePurchaseRequest(
                    totalAmount = selectedCableBouquetAmount,
                    userId = sessionManager.getUserId(),
                    productCode = selectedCableBouquetProductCode,
                    accountNumber = sessionManager.getUserAccountNumber(),
                    reference = reference,
                    serviceType = selectedCableServiceType,
                    smartcardNumber = smartCardNumber,
                    monthsPaidFor = selectedCableBouquetMonthsPaidFor,
                    customerName = customerName,
                    customerEmail = customerEmail,
                    terminalId = sessionManager.getTerminalIDFromLogin(),
                    agentId = "AGENT001"
                )
            )

            val date = Date(Clock.System.now().toEpochMilliseconds())

            val isSuccessful = response.getOrNull()?.success

            val billsPayment = BillsPayment(
                amount = selectedCableBouquetAmount.toString(),
                paymentChannelKey = PaymentChannelKey.BILLS_PAYMENT,
                customerName = customerName,
                customerEmail = customerEmail,
                customerPhone = "",
                serviceProvider = selectedCableProvider,
                serviceType = selectedCableServiceType,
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
                cableTvInfoData = CableTvInfoData(
                    provider = selectedCableProvider,
                    bouquet = selectedCableBouquet,
                    totalAmount = selectedCableBouquetAmount.toString(),
                    priceOption = selectedBouquetPriceOption,
                    accountName = customerName,
                    smartCardNumber = smartCardNumber,
                    customerEmail = customerEmail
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
                    _cablePaymentUiState.value = CablePaymentUiState.StatusWithDualAction(
                        title = result?.message ?: "Transaction Success",
                        message = "$selectedBouquetPriceOption Successful",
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
                    _cablePaymentUiState.value = CablePaymentUiState.StatusWithDualAction(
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
                        _cablePaymentUiState.value = CablePaymentUiState.StatusWithDualAction(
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
                        _cablePaymentUiState.value = CablePaymentUiState.StatusWithDualAction(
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
            _cablePaymentUiState.value = CablePaymentUiState.Loading(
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
        _cablePaymentUiState.value = CablePaymentUiState.StatusWithDualAction(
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

        _cablePaymentUiState.value = CablePaymentUiState.StatusWithDualAction(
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
        _cablePaymentUiState.value = CablePaymentUiState.StatusWithDualAction(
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

        _cablePaymentUiState.value = CablePaymentUiState.StatusWithDualAction(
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


    fun showCableProvidersDialog() {
        viewModelScope.launch(Dispatchers.IO) {
            wayaDialogModel = WaysDialogModel.CableProvidersDialog(cableProviders)
        }
    }

    fun showCableBouquetDialog() {
        viewModelScope.launch(Dispatchers.IO) {
            wayaDialogModel = WaysDialogModel.CableBouquetDialog(selectedCableProviderBouquets)
        }
    }

    fun showCableBouquetPricesDialog() {
        viewModelScope.launch(Dispatchers.IO) {
            wayaDialogModel = WaysDialogModel.CableBouquetPriceDialog(selectedCableBouquetPrices)
        }
    }

    fun addBouquetPrices(prices: List<AvailablePricingOption>) {
        viewModelScope.launch(Dispatchers.IO) {
            selectedCableBouquetPrices.clear()
            selectedCableBouquetPrices.addAll(prices)        }
    }

    fun dismissDialog(
        model: WaysDialogModel,
        selectedServiceType: String = ""
    ) {
        viewModelScope.launch(Dispatchers.IO) {
            wayaDialogModel = null
            when(model) {
                is WaysDialogModel.CableProvidersDialog -> {
                    delay(1000L)
                    if (selectedServiceType.isNotEmpty()) {
                        getCableBouquets(selectedServiceType)
                    }
                }
                else -> {

                }
            }
        }
    }



    sealed class UiEvent {
        data class ShowToast(val message: String) : UiEvent()
        data object Success: UiEvent()
        data object GoHome: UiEvent()
    }

}