package com.nexgo.wayapos.presentation.billpayment.electricity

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
import com.nexgo.wayapos.data.remote.model.billpayment.ElectricityProvider
import com.nexgo.wayapos.data.remote.model.billpayment.ElectricityPurchaseRequest
import com.nexgo.wayapos.data.remote.model.billpayment.validation.BillPaymentValidationRequest
import com.nexgo.wayapos.data.toNonCardTransactionEntity
import com.nexgo.wayapos.domain.model.BillsPayment
import com.nexgo.wayapos.domain.model.ElectricityInfoData
import com.nexgo.wayapos.domain.usescase.wayposUseCases.PersistNonCardTransactionUseCase
import com.nexgo.wayapos.domain.usescase.wayposUseCases.billspayment.GetElectricityProvidersUseCase
import com.nexgo.wayapos.domain.usescase.wayposUseCases.billspayment.MakeElectricityPurchaseUseCase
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
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.launch
import kotlinx.serialization.json.Json
import timber.log.Timber
import java.lang.Exception
import java.sql.Date
import javax.inject.Inject
import kotlin.time.Clock
import kotlin.time.ExperimentalTime

@HiltViewModel
class ElectricityPaymentViewModel @Inject constructor(
    private val validateCustomerUseCase: ValidateCustomerUseCase,
    private val getElectricityProvidersUseCase: GetElectricityProvidersUseCase,
    private val makeElectricityPurchaseUseCase: MakeElectricityPurchaseUseCase,
    private val persistNonCardTransactionUseCase: PersistNonCardTransactionUseCase,
    private val sessionManager: SessionManager,
    private val json: Json,
    private val receiptPrinter: ReceiptPrinter,
): ViewModel() {


    private val _electricityPaymentUiState: MutableState<ElectricityPaymentUiState> = mutableStateOf(ElectricityPaymentUiState.Initialized)
    val electricityPaymentUiState: State<ElectricityPaymentUiState> = _electricityPaymentUiState




    var wayaDialogModel: WaysDialogModel? by mutableStateOf(null)

    private val electricityProviders = mutableListOf<ElectricityProvider>()

    var selectedElectricityProvider by mutableStateOf("")
    var selectedElectricityServiceType: String?  by mutableStateOf(null)
    var meterNumber  by mutableStateOf("")

    var inputtedAmount  by mutableStateOf("")
    var customerPhoneNumber  by mutableStateOf("")
    var customerName  by mutableStateOf("")
    var customerEmail by mutableStateOf("")
    var customerAddress by mutableStateOf("")




    private val _uiEvents = Channel<UiEvent>()
    val uiEvents = _uiEvents.receiveAsFlow()

    fun getElectricityProviders() {
        viewModelScope.launch {
            _electricityPaymentUiState.value = ElectricityPaymentUiState.Loading("Fetching Electricity Providers")
            val response = getElectricityProvidersUseCase.invoke()

            if (response.isSuccess) {
                if (response.getOrNull() != null) {
                    response.getOrNull()?.forEach {  provider ->
                        provider.let {
                            electricityProviders.add(provider)
                        }
                    }
                    _uiEvents.send(UiEvent.ShowToast("Providers gotten successfully" ))
                    _electricityPaymentUiState.value = ElectricityPaymentUiState.Initialized
                }
            } else {
                response.getOrElse { throwable ->
                    try {
                        Timber.d("MESSAGE: ${throwable.cause}")
                        val error = json.decodeFromString<ApiErrorResponse>(throwable.message!!)
                        Timber.d("error: ${error.message}")
                        _uiEvents.send(UiEvent.ShowToast(error.message ?: "An Error Occurred"))
                        _electricityPaymentUiState.value = ElectricityPaymentUiState.Initialized
                    } catch (e: Exception) {
                        _uiEvents.send(UiEvent.ShowToast("An Error Occurred"))
                        _electricityPaymentUiState.value = ElectricityPaymentUiState.Initialized
                    }
                }
            }
        }
    }

    fun validateCustomerMeterNumber() {
        viewModelScope.launch {
            _electricityPaymentUiState.value = ElectricityPaymentUiState.Loading("Validating Meter Number")

            val response = validateCustomerUseCase.invoke(
                BillPaymentValidationRequest(
                    accountNumber = meterNumber,
                    serviceType = selectedElectricityServiceType
                )
            )

            if (response.isSuccess) {
                if (response.getOrNull()?.innerResponseData?.validationData != null) {
                    Timber.d("response.getOrNull()?.message  ?: Validation Successful")
                    _uiEvents.send(UiEvent.ShowToast(response.getOrNull()?.message  ?: "Validation Successful"))
                    _electricityPaymentUiState.value = ElectricityPaymentUiState.MeterNumberValidated(
                        name = response.getOrNull()?.innerResponseData?.validationData?.user?.name ?: "",
                        address = response.getOrNull()?.innerResponseData?.validationData?.user?.address ?: "",
                        meterNumber = response.getOrNull()?.innerResponseData?.validationData?.user?.accountNumber ?: "",
                    )
                    customerAddress = response.getOrNull()?.innerResponseData?.validationData?.user?.address ?: "NA"
                } else {
                    Timber.d(response.getOrNull()?.message ?: "Validation Unsuccessful")
                    _uiEvents.send(UiEvent.ShowToast(response.getOrNull()?.message  ?: "Validation Successful"))
                    _electricityPaymentUiState.value = ElectricityPaymentUiState.Initialized
                }
            } else {
                response.getOrElse { throwable ->
                    try {
                        Timber.d("MESSAGE: ${throwable.cause}")
                        val error = json.decodeFromString<ApiErrorResponse>(throwable.message!!)
                        Timber.d("error: ${error.message}")
                        _uiEvents.send(UiEvent.ShowToast(error.message ?: "An Error Occurred"))
                        _electricityPaymentUiState.value = ElectricityPaymentUiState.Initialized
                    } catch (e: Exception) {
                        _uiEvents.send(UiEvent.ShowToast("An Error Occurred"))
                        _electricityPaymentUiState.value = ElectricityPaymentUiState.Initialized
                    }
                }
            }
        }
    }

    @OptIn(ExperimentalTime::class)
    fun makeElectricityPayment() {
        viewModelScope.launch(Dispatchers.IO) {
            _electricityPaymentUiState.value = ElectricityPaymentUiState.Loading("Performing Transaction")

            val reference = "POS_ELEC_REF_${generateRandomNumber(11)}"

            val response = makeElectricityPurchaseUseCase.invoke(
                ElectricityPurchaseRequest(
                    amount = inputtedAmount,
                    userId = sessionManager.getUserId(),
                    accountNumber = sessionManager.getUserAccountNumber(),
                    reference = reference,
                    serviceType = selectedElectricityServiceType ?: "",
                    meterNumber = meterNumber,
                    phone = customerPhoneNumber,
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
                customerPhone = customerPhoneNumber,
                serviceType = selectedElectricityServiceType ?: "NA",
                serviceProvider = selectedElectricityProvider,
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
                electricityInfoData = ElectricityInfoData(
                    provider = selectedElectricityProvider,
                    meterNumber = meterNumber,
                    tokenAmount = response.getOrNull()?.innerResponseData?.electricityData?.tokenAmount.toString() ?: "NA",
                    amountOfPower = response.getOrNull()?.innerResponseData?.electricityData?.amountOfPower ?: "NA",
                    customerName = customerName,
                    customerEmail = customerEmail,
                    address = customerAddress,
                    tokenValue = response.getOrNull()?.innerResponseData?.electricityData?.tokenCode ?: "NA"
                )
            )


            Timber.d("Bill Payment: $billsPayment")

            val isTransactionSaved = persistNonCardTransactionUseCase.invoke(billsPayment.toNonCardTransactionEntity())
            Timber.d("Is Bill Payment Saved: $isTransactionSaved")

            if (response.isSuccess) {
                val result = response.getOrNull()
                if (isSuccessful == true) {
                    Timber.d("Result: ${result?.message}")
                    Timber.d("Code: ${result?.innerResponseData?.code}")
                    val units = result?.innerResponseData?.electricityData?.amountOfPower
                    val token = result?.innerResponseData?.electricityData?.tokenCode
                    _uiEvents.send(UiEvent.ShowToast(result?.message ?: "Success"))
                    _electricityPaymentUiState.value = ElectricityPaymentUiState.StatusWithDualAction(
                        title = result?.message ?: "Transaction Success",
                        message = "${units} to $meterNumber \n $token",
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
                    _electricityPaymentUiState.value = ElectricityPaymentUiState.StatusWithDualAction(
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
                        _electricityPaymentUiState.value = ElectricityPaymentUiState.StatusWithDualAction(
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
                        _electricityPaymentUiState.value = ElectricityPaymentUiState.StatusWithDualAction(
                            title = "Transaction  Failed",
                            message =  "Failed",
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

    fun confirmPaymentDetails(
        electricityProvider: String,
        meterNumber: String,
        address: String,
        phoneNumber: String,
        selectedServiceType: String,
        amount: String,
        customerName: String,
        customerEmail: String
    ) {

        this.inputtedAmount = amount
        this.customerPhoneNumber = phoneNumber
        this.customerName = customerName
        this.customerEmail = customerEmail
        _electricityPaymentUiState.value = ElectricityPaymentUiState.ConfirmElectricityPaymentDetails(
            electricityProvider = electricityProvider,
            name = customerName,
            address = address,
            meterNumber = meterNumber,
            amount = amount,
            customerEmail = customerEmail,
            customerPhone = phoneNumber
        )
    }

    private fun printBillPaymentReceipt(billsPayment: BillsPayment, receiptCopy: ReceiptCopy) {
        viewModelScope.launch {
            _electricityPaymentUiState.value = ElectricityPaymentUiState.Loading(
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
        _electricityPaymentUiState.value = ElectricityPaymentUiState.StatusWithDualAction(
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

        _electricityPaymentUiState.value = ElectricityPaymentUiState.StatusWithDualAction(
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
        _electricityPaymentUiState.value = ElectricityPaymentUiState.StatusWithDualAction(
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

        _electricityPaymentUiState.value = ElectricityPaymentUiState.StatusWithDualAction(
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

    fun isPurchaseDetailsValid(): Boolean {
        return selectedElectricityProvider.isNotEmpty() && meterNumber.isNotEmpty()
                && selectedElectricityServiceType?.isNotEmpty() == true && inputtedAmount.isNotEmpty() && customerPhoneNumber.isNotEmpty()
    }


    fun showElectricityProvidersDialog() {
        viewModelScope.launch(Dispatchers.IO) {
            wayaDialogModel = WaysDialogModel.ElectricityProvidersDialog(electricityProviders)
        }
    }


    fun isWithinRange(value: String): Boolean {
        val number = value.toDoubleOrNull() ?: return false
        return number in 500.0..1_000_000.0
    }

    fun dismissDialog() {
        viewModelScope.launch(Dispatchers.IO) {
            wayaDialogModel = null
        }
    }



    sealed class UiEvent {
        data class ShowToast(val message: String) : UiEvent()
        data object Success: UiEvent()
        data object GoHome: UiEvent()
    }

}