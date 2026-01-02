package com.nexgo.wayapos.presentation.billpayment.airtime

import androidx.compose.runtime.MutableState
import androidx.compose.runtime.State
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.nexgo.wayapos.BuildConfig
import com.nexgo.wayapos.presentation.eod.section.formatAmount
import com.nexgo.wayapos.presentation.screens.StatusAction
import com.nexgo.wayapos.data.local.SessionManager
import com.nexgo.wayapos.data.remote.model.ApiErrorResponse
import com.nexgo.wayapos.data.remote.model.billpayment.AirtimeProvider
import com.nexgo.wayapos.data.remote.model.billpayment.AirtimePurchaseRequest
import com.nexgo.wayapos.data.toNonCardTransactionEntity
import com.nexgo.wayapos.domain.model.AirtimeInfoData
import com.nexgo.wayapos.domain.model.BillsPayment
import com.nexgo.wayapos.domain.usescase.wayposUseCases.PersistNonCardTransactionUseCase
import com.nexgo.wayapos.domain.usescase.wayposUseCases.billspayment.GetAirtimeProvidersUseCase
import com.nexgo.wayapos.domain.usescase.wayposUseCases.billspayment.MakeAirtimePurchaseUseCase
import com.nexgo.wayapos.presentation.components.model.WaysDialogModel
import com.nexgo.wayapos.printing.ReceiptCopy
import com.nexgo.wayapos.printing.ReceiptPrinter
import com.nexgo.wayapos.utils.PaymentChannelKey
import com.nexgo.wayapos.utils.datetimeYyyyMmDdHhMmSs
import com.nexgo.wayapos.utils.generateRandomNumber


import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.launch
import kotlinx.serialization.json.Json
import timber.log.Timber
import java.sql.Date
import javax.inject.Inject
import kotlin.time.Clock
import kotlin.time.ExperimentalTime

@HiltViewModel
class AirtimePaymentViewModel @Inject constructor(
    private val getAirtimeProvidersUseCase: GetAirtimeProvidersUseCase,
    private val makeAirtimePurchaseUseCase: MakeAirtimePurchaseUseCase,
    private val persistNonCardTransactionUseCase: PersistNonCardTransactionUseCase,
    private val sessionManager: SessionManager,
    private val json: Json,
    private val receiptPrinter: ReceiptPrinter
): ViewModel() {


    private val _airtimePaymentUiState: MutableState<AirtimePaymentUiState> = mutableStateOf(AirtimePaymentUiState.Initialized)
    val airtimePaymentUiState: State<AirtimePaymentUiState> = _airtimePaymentUiState


    var wayaDialogModel: WaysDialogModel? by mutableStateOf(null)

    private val airtimeProviders = mutableListOf<AirtimeProvider>()

    private val _uiEvents = Channel<UiEvent>()
    val uiEvents = _uiEvents.receiveAsFlow()


    fun getAirtimeProviders() {
        viewModelScope.launch {
            _airtimePaymentUiState.value = AirtimePaymentUiState.Loading("Fetching Airtime Providers")
            val response = getAirtimeProvidersUseCase.invoke()

            if (response.isSuccess) {
                if (response.getOrNull()?.providers != null) {
                    response.getOrNull()?.providers?.forEach {  provider ->
                        provider?.let {
                            airtimeProviders.add(it)
                        }
                    }
                    _uiEvents.send(UiEvent.ShowToast("Providers gotten successfully" ))
                    _airtimePaymentUiState.value = AirtimePaymentUiState.Initialized
                }
            } else {
                response.getOrElse { throwable ->
                    try {
                        Timber.d("MESSAGE: ${throwable.cause}")
                        val error = json.decodeFromString<ApiErrorResponse>(throwable.message!!)
                        Timber.d("error: ${error.message}")
                        _uiEvents.send(UiEvent.ShowToast(error.message ?: "An Error Occurred"))
                        _airtimePaymentUiState.value = AirtimePaymentUiState.Initialized
                    } catch (e: Exception) {
                        _uiEvents.send(UiEvent.ShowToast(e.message ?: "An Error Occurred"))
                        _airtimePaymentUiState.value = AirtimePaymentUiState.Initialized
                    }
                }
            }
        }
    }

    fun confirmAirtimePurchaseDetails(
        selectedNetwork: String,
        phoneNumber: String,
        selectedServiceType: String,
        amount: String,
        customerName: String
    ) {
        _airtimePaymentUiState.value = AirtimePaymentUiState.ConfirmationDetails(
            selectedNetworkProvider = selectedNetwork,
            phoneNumber = phoneNumber,
            customerName = customerName,
            serviceType = selectedServiceType,
            amount = amount
        )
    }

    @OptIn(ExperimentalTime::class)
    fun makeAirtimePurchase(
        selectedNetwork: String,
        phoneNumber: String,
        selectedServiceType: String,
        amount: String,
        customerName: String
    ) {
        viewModelScope.launch(Dispatchers.IO) {
            _airtimePaymentUiState.value = AirtimePaymentUiState.Loading("Performing Transaction")

            val reference = "POS_AIRTIME_REF_${generateRandomNumber(11)}"

            val response = makeAirtimePurchaseUseCase.invoke(
                AirtimePurchaseRequest(
                    amount = amount,
                    userId = sessionManager.getUserId(),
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
                amount = amount,
                paymentChannelKey = PaymentChannelKey.BILLS_PAYMENT,
                customerName = customerName,
                customerEmail = "",
                customerPhone = phoneNumber,
                serviceType = selectedServiceType,
                serviceProvider = selectedNetwork,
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
                airtimeInfoData = AirtimeInfoData(
                    phoneNumber = phoneNumber,
                    network = selectedNetwork,
                    customerName = customerName,
                    customerEmail = ""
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
                    _airtimePaymentUiState.value = AirtimePaymentUiState.StatusWithDualAction(
                        title = result?.message ?: "Transaction Success",
                        message = "N${formatAmount(amount.toDouble())}  Airtime to $phoneNumber",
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
                    _airtimePaymentUiState.value = AirtimePaymentUiState.StatusWithDualAction(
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
                        _airtimePaymentUiState.value = AirtimePaymentUiState.StatusWithDualAction(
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
                        _airtimePaymentUiState.value = AirtimePaymentUiState.StatusWithDualAction(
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


    fun showAirtimeProvidersDialog() {
        viewModelScope.launch(Dispatchers.IO) {
            wayaDialogModel = WaysDialogModel.AirtimeProvidersDialog(airtimeProviders)
        }
    }

    fun dismissDialog() {
        viewModelScope.launch(Dispatchers.IO) {
            wayaDialogModel = null
        }
    }

    fun isWithinRange(value: String): Boolean {
        val number = value.toDoubleOrNull() ?: return false
        return number in 100.0..1_000_000.0
    }


    private fun printBillPaymentReceipt(billsPayment: BillsPayment, receiptCopy: ReceiptCopy) {
        viewModelScope.launch {
            _airtimePaymentUiState.value = AirtimePaymentUiState.Loading(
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
        _airtimePaymentUiState.value = AirtimePaymentUiState.StatusWithDualAction(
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

        _airtimePaymentUiState.value = AirtimePaymentUiState.StatusWithDualAction(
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
        _airtimePaymentUiState.value = AirtimePaymentUiState.StatusWithDualAction(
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

        _airtimePaymentUiState.value = AirtimePaymentUiState.StatusWithDualAction(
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


    sealed class UiEvent {
        data class ShowToast(val message: String) : UiEvent()
        data object Success: UiEvent()
        data object GoHome: UiEvent()
    }

}