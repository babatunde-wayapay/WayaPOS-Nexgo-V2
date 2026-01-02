package com.nexgo.wayapos.presentation.billpayment.betting

import androidx.compose.runtime.MutableState
import androidx.compose.runtime.State
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.nexgo.wayapos.BuildConfig

import com.nexgo.wayapos.presentation.components.model.WaysDialogModel
import com.nexgo.wayapos.presentation.eod.section.formatAmount
import com.nexgo.wayapos.presentation.screens.StatusAction
import com.nexgo.wayapos.data.local.SessionManager
import com.nexgo.wayapos.data.remote.model.ApiErrorResponse
import com.nexgo.wayapos.data.remote.model.billpayment.BettingProvider
import com.nexgo.wayapos.data.remote.model.billpayment.BettingPurchaseRequest
import com.nexgo.wayapos.data.remote.model.billpayment.validation.BillPaymentValidationRequest
import com.nexgo.wayapos.data.toNonCardTransactionEntity
import com.nexgo.wayapos.domain.model.BettingInfoData
import com.nexgo.wayapos.domain.model.BillsPayment
import com.nexgo.wayapos.domain.usescase.wayposUseCases.PersistNonCardTransactionUseCase
import com.nexgo.wayapos.domain.usescase.wayposUseCases.billspayment.GetBettingProvidersUseCase
import com.nexgo.wayapos.domain.usescase.wayposUseCases.billspayment.MakeBettingPurchaseUseCase
import com.nexgo.wayapos.domain.usescase.wayposUseCases.billspayment.ValidateCustomerUseCase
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
class BettingPaymentViewModel @Inject constructor(
    private val validateCustomerUseCase: ValidateCustomerUseCase,
    private val getBettingProvidersUseCase: GetBettingProvidersUseCase,
    private val makeBettingPurchaseUseCase: MakeBettingPurchaseUseCase,
    private val persistNonCardTransactionUseCase: PersistNonCardTransactionUseCase,
    private val sessionManager: SessionManager,
    private val json: Json,
    private val receiptPrinter: ReceiptPrinter
): ViewModel() {


    private val _bettingPaymentUiState: MutableState<BettingPaymentUiState> = mutableStateOf(BettingPaymentUiState.Initialized)
    val bettingPaymentUiState: State<BettingPaymentUiState> = _bettingPaymentUiState


    var wayaDialogModel: WaysDialogModel? by mutableStateOf(null)

    private val _uiEvents = Channel<UiEvent>()
    val uiEvents = _uiEvents.receiveAsFlow()


    private val bettingProviders = mutableListOf<BettingProvider>()
    var selectedBettingProvider by mutableStateOf("")
    var selectedBettingServiceType by mutableStateOf("")
    var bettingAccountNumber by mutableStateOf("")

    var inputtedAmount  by mutableStateOf("")
    var customerEmail  by mutableStateOf("")
    var customerName  by mutableStateOf("")




    fun getBettingProviders() {
        viewModelScope.launch {
            _bettingPaymentUiState.value = BettingPaymentUiState.Loading("Fetching Betting Providers")
            val response = getBettingProvidersUseCase.invoke()

            if (response.isSuccess) {
                if (response.getOrNull() != null) {
                    response.getOrNull()?.providers?.forEach {  provider ->
                        provider.let {
                            bettingProviders.add(it)
                        }
                    }
                    _uiEvents.send(UiEvent.ShowToast("Providers gotten successfully" ))
                    _bettingPaymentUiState.value = BettingPaymentUiState.Initialized
                }
            } else {
                response.getOrElse { throwable ->
                    try {
                        Timber.d("MESSAGE: ${throwable.cause}")
                        val error = json.decodeFromString<ApiErrorResponse>(throwable.message!!)
                        Timber.d("error: ${error.message}")
                        _uiEvents.send(UiEvent.ShowToast(error.message ?: "An Error Occurred"))
                        _bettingPaymentUiState.value = BettingPaymentUiState.Initialized
                    } catch (e: Exception) {
                        _uiEvents.send(UiEvent.ShowToast("An Error Occurred"))
                        _bettingPaymentUiState.value = BettingPaymentUiState.Initialized
                    }
                }
            }
        }
    }

    fun validateBettingAccountNumber() {
        viewModelScope.launch {
            _bettingPaymentUiState.value = BettingPaymentUiState.Loading("Validating Betting Account")

            val response = validateCustomerUseCase.invoke(
                BillPaymentValidationRequest(
                    accountNumber = bettingAccountNumber,
                    serviceType = selectedBettingServiceType
                )
            )

            if (response.isSuccess) {
                if (response.getOrNull()?.innerResponseData?.validationData != null) {
                    Timber.d("response.getOrNull()?.message  ?: Validation Successful")
                    _uiEvents.send(UiEvent.ShowToast(response.getOrNull()?.message  ?: "Validation Successful"))
                    _bettingPaymentUiState.value = BettingPaymentUiState.AccountValidated(
                        accountName = response.getOrNull()?.innerResponseData?.validationData?.user?.name ?: "",
                        bettingAccountNumber = response.getOrNull()?.innerResponseData?.validationData?.user?.accountNumber ?: "",
                    )
                } else {
                    Timber.d(response.getOrNull()?.message ?: "Validation Unsuccessful")
                    _uiEvents.send(UiEvent.ShowToast(response.getOrNull()?.message  ?: "Validation Successful"))
                    _bettingPaymentUiState.value = BettingPaymentUiState.Initialized
                }
            } else {
                response.getOrElse { throwable ->
                    try {
                        Timber.d("MESSAGE: ${throwable.cause}")
                        val error = json.decodeFromString<ApiErrorResponse>(throwable.message!!)
                        Timber.d("error: ${error.message}")
                        _uiEvents.send(UiEvent.ShowToast(error.message ?: "An Error Occurred"))
                        _bettingPaymentUiState.value = BettingPaymentUiState.Initialized
                    } catch (e: Exception) {
                        _uiEvents.send(UiEvent.ShowToast("An Error Occurred"))
                        _bettingPaymentUiState.value = BettingPaymentUiState.Initialized
                    }
                }
            }
        }
    }

    fun confirmPaymentsDetails(
        bettingProvider: String,
        accountName: String,
        accountNumber: String,
        amount: String,
        customerEmail: String
    ) {
        inputtedAmount = amount
        this.customerName = accountName
        this.customerEmail = customerEmail
        _bettingPaymentUiState.value = BettingPaymentUiState.ConfirmPaymentDetails(
            bettingProvider = bettingProvider,
            accountName = accountName,
            accountNumber = accountNumber,
            amount = amount,
            customerEmail = customerEmail
        )
    }

    @OptIn(ExperimentalTime::class)
    fun makeBettingPayment() {
        viewModelScope.launch(Dispatchers.IO) {
            _bettingPaymentUiState.value = BettingPaymentUiState.Loading("Performing Transaction")

            val reference = "POS_BET_REF_${generateRandomNumber(11)}"

            val response = makeBettingPurchaseUseCase.invoke(
                BettingPurchaseRequest(
                    amount = inputtedAmount,
                    userId = sessionManager.getUserId(),
                    accountNumber = sessionManager.getUserAccountNumber(),
                    reference = reference,
                    serviceType = selectedBettingServiceType,
                    bettingAccountNumber = bettingAccountNumber,
                    customerName = customerName,
                    customerEmail = customerEmail,
                    terminalId = sessionManager.getTerminalIDFromLogin(),
                    agentId = ""
                )
            )

            val date = Date(Clock.System.now().toEpochMilliseconds())

            val isSuccessful = response.getOrNull()?.success

            val billsPayment = BillsPayment(
                amount = inputtedAmount,
                paymentChannelKey = PaymentChannelKey.BILLS_PAYMENT,
                customerName = customerName,
                customerEmail = "",
                customerPhone = "",
                serviceProvider = selectedBettingProvider,
                serviceType = selectedBettingServiceType,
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
                bettingInfo = BettingInfoData(
                    provider = selectedBettingProvider,
                    amount = inputtedAmount,
                    accountName = customerName,
                    accountNumber = bettingAccountNumber,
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
                    _bettingPaymentUiState.value = BettingPaymentUiState.StatusWithDualAction(
                        title = result?.message ?: "Transaction Success",
                        message = "N${formatAmount(inputtedAmount.toDouble())}  to $bettingAccountNumber",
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
                    _bettingPaymentUiState.value = BettingPaymentUiState.StatusWithDualAction(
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
                        _bettingPaymentUiState.value = BettingPaymentUiState.StatusWithDualAction(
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
                        Timber.d("MESSAGE: ${throwable.cause}")
                        _uiEvents.send(UiEvent.ShowToast("An Error Occurred"))
                        _bettingPaymentUiState.value = BettingPaymentUiState.StatusWithDualAction(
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
            _bettingPaymentUiState.value = BettingPaymentUiState.Loading(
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
        _bettingPaymentUiState.value = BettingPaymentUiState.StatusWithDualAction(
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

        _bettingPaymentUiState.value = BettingPaymentUiState.StatusWithDualAction(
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
        _bettingPaymentUiState.value = BettingPaymentUiState.StatusWithDualAction(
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

        _bettingPaymentUiState.value = BettingPaymentUiState.StatusWithDualAction(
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

    fun showBettingProvidersDialog() {
        viewModelScope.launch(Dispatchers.IO) {
            wayaDialogModel = WaysDialogModel.BettingProvidersDialog(bettingProviders)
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




    sealed class UiEvent {
        data class ShowToast(val message: String) : UiEvent()
        data object Success: UiEvent()
        data object GoHome: UiEvent()
    }

}