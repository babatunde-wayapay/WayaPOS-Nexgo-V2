package com.nexgo.wayapos.presentation.fundtransfer

import androidx.compose.runtime.MutableState
import androidx.compose.runtime.State
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.nexgo.wayapos.BuildConfig
import com.nexgo.wayapos.R
import com.nexgo.wayapos.data.local.SessionManager
import com.nexgo.wayapos.data.remote.model.ApiErrorResponse
import com.nexgo.wayapos.data.remote.model.fundtransfer.transfer.AccountNameEnquiry
import com.nexgo.wayapos.data.remote.model.fundtransfer.transfer.CommercialBank
import com.nexgo.wayapos.data.remote.model.fundtransfer.transfer.InterBankFundTransferRequest
import com.nexgo.wayapos.data.remote.model.fundtransfer.transfer.WayaBankFundTransferRequest
import com.nexgo.wayapos.data.toNonCardTransactionEntity
import com.nexgo.wayapos.domain.model.FundTransfer
import com.nexgo.wayapos.domain.usescase.wayposUseCases.GetCommercialBankUseCase
import com.nexgo.wayapos.domain.usescase.wayposUseCases.InterBankNameEnquiryUseCase
import com.nexgo.wayapos.domain.usescase.wayposUseCases.InterBankTransferFundUseCase
import com.nexgo.wayapos.domain.usescase.wayposUseCases.PersistNonCardTransactionUseCase
import com.nexgo.wayapos.domain.usescase.wayposUseCases.WayaBankNameEnquiryUseCase
import com.nexgo.wayapos.domain.usescase.wayposUseCases.WayaBankTransferFundUseCase

import com.nexgo.wayapos.presentation.components.model.WaysDialogModel
import com.nexgo.wayapos.presentation.eod.section.formatAmount
import com.nexgo.wayapos.presentation.fundtransfer.model.FundTransferCategory
import com.nexgo.wayapos.presentation.fundtransfer.model.FundTransferItemModel
import com.nexgo.wayapos.presentation.fundtransfer.model.InterBankFundTransferUiState
import com.nexgo.wayapos.presentation.fundtransfer.model.WayaFundTransferUiState
import com.nexgo.wayapos.presentation.screens.StatusAction
import com.nexgo.wayapos.printing.ReceiptCopy
import com.nexgo.wayapos.printing.ReceiptPrinter
import com.nexgo.wayapos.ui.theme.cream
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
class FundTransferViewModel @Inject constructor(
    private val wayaBankNameEnquiryUseCase: WayaBankNameEnquiryUseCase,
    private val wayaBankTransferFundUseCase: WayaBankTransferFundUseCase,
    private val persistNonCardTransactionUseCase: PersistNonCardTransactionUseCase,
    private val getCommercialBankUseCase: GetCommercialBankUseCase,
    private val nameEnquiryUseCase: InterBankNameEnquiryUseCase,
    private val interBankTransferFundUseCase: InterBankTransferFundUseCase,
    private val sessionManager: SessionManager,
    private val receiptPrinter: ReceiptPrinter,
    private val json: Json,
): ViewModel() {

    private val _wayaBankUiState: MutableState<WayaFundTransferUiState> = mutableStateOf(WayaFundTransferUiState.AccountValidation)
    val wayaBankUiState: State<WayaFundTransferUiState> = _wayaBankUiState

    private val _interBankUiState: MutableState<InterBankFundTransferUiState> = mutableStateOf(InterBankFundTransferUiState.AccountValidation)
    val interBankUiState: State<InterBankFundTransferUiState> = _interBankUiState

    var wayaDialogModel: WaysDialogModel? by mutableStateOf(null)

    private var commercialBanks = mutableListOf<CommercialBank>()



    private val _uiEvents = Channel<UiEvent>()
    val uiEvents = _uiEvents.receiveAsFlow()
    fun validateWayaBankAccountNumber(accountNumber: String) {
        viewModelScope.launch(Dispatchers.IO) {
            _wayaBankUiState.value = WayaFundTransferUiState.Loading("Validating Account")
            val response = wayaBankNameEnquiryUseCase.invoke(AccountNameEnquiry(accountNumber = accountNumber))

            response.getOrElse() {
                Timber.d("Account Number: ${it.message}")
                val error = json.decodeFromString<ApiErrorResponse>(it.message!!)
                Timber.d("error: ${error.message}")
                _uiEvents.send(UiEvent.ShowToast(error.message ?: "An Error Occurred"))
                _wayaBankUiState.value = WayaFundTransferUiState.AccountValidation
            }

            if (response.isSuccess) {
                _wayaBankUiState.value = WayaFundTransferUiState.AccountValidated(
                    accountName = response.getOrNull()?.accountName ?: "NA",
                    accountNumber = response.getOrNull()?.accountNumber ?: "NA",
                    accountStatus = response.getOrNull()?.accountStatus ?: "NA",
                    accountType = response.getOrNull()?.accountType ?: "NA",
                )
            }

        }
    }

    @OptIn(ExperimentalTime::class)
    fun makeWayaBankTransferFundRequest(
        amount: String,
        accountNumber: String,
        accountName: String,
        narration: String,
    ) {
        viewModelScope.launch(Dispatchers.IO) {
            _wayaBankUiState.value = WayaFundTransferUiState.Loading("Performing Transaction")
            val reference = "POS_REF_${generateRandomNumber(10)}"
            val wayaBankFundTransferRequest = WayaBankFundTransferRequest(
                amount = amount,
                fromAccountNumber = sessionManager.getUserAccountNumber(),
                toAccountNumber = accountNumber,
                toAccountName = accountName,
                narration = narration,
                userId = sessionManager.getUserId(),
                reference = reference,
                terminalId = sessionManager.getTerminalIDFromLogin(),
                agentId = "" //TODO: TO BE LOOKED AT
            )

            val response = wayaBankTransferFundUseCase.invoke(wayaBankFundTransferRequest)
            val date = Date(Clock.System.now().toEpochMilliseconds())
            val fundTransfer = FundTransfer(
                amount = amount,
                toAccount = accountNumber,
                accountName = accountName,
                narration = narration,
                reference = reference,
                agentId = "",
                isSuccessful = response.getOrNull()?.innerResponseData?.isSuccessful ?: false,
                responseMessage = response.getOrNull()?.innerResponseData?.responseMessage ?: "Transfer Failed",
                responseCode = response.getOrNull()?.innerResponseData?.responseCode ?: "96",
                date = date,
                dateTime = date.datetimeYyyyMmDdHhMmSs(),
                paymentChannelKey = PaymentChannelKey.FUND_TRANSFER,
                terminalId = sessionManager.getTerminalIDFromLogin(),
                merchantId = sessionManager.getMerchantID(),
                merchantName = sessionManager.getMerchantID(),
                merchantLocation = sessionManager.getMerchantID(),
                appVersion = BuildConfig.VERSION_NAME,
                receiverBank = "Waya Bank"
            )

            Timber.d("Fund Transfer: $fundTransfer")

            val isTransactionSaved = persistNonCardTransactionUseCase.invoke(fundTransfer.toNonCardTransactionEntity())
            Timber.d("Is Waya Fund Transfer Saved: $isTransactionSaved")
            val responseData = response.getOrNull()
            if (response.isSuccess) {
                if (responseData?.innerResponseData != null) {
                    _wayaBankUiState.value = WayaFundTransferUiState.StatusWithDualAction(
                        title = "${responseData.innerResponseData.responseMessage}",
                        message = "N${formatAmount(amount.toDouble())} to $accountName",
                        isSuccessful = responseData.innerResponseData.isSuccessful == true,
                        positiveAction = StatusAction(
                            title = "Print Merchant Copy",
                            action = {
                                viewModelScope.launch(Dispatchers.IO) {
                                    printFundTransferReceipt(fundTransfer, ReceiptCopy.MERCHANT)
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
                    _wayaBankUiState.value = WayaFundTransferUiState.StatusWithDualAction(
                        title = "Transfer  Failed",
                        message = responseData?.message ?: "Failed",
                        isSuccessful = false,
                        positiveAction = StatusAction(
                            title = "Print Merchant Copy",
                            action = {
                                viewModelScope.launch(Dispatchers.IO) {
                                    printFundTransferReceipt(fundTransfer, ReceiptCopy.MERCHANT)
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
            }else {
                response.getOrElse {
                    _wayaBankUiState.value = WayaFundTransferUiState.StatusWithDualAction(
                        title = "Transfer  Failed",
                        message = responseData?.message ?: "Process Failed",
                        isSuccessful = false,
                        positiveAction = StatusAction(
                            title = "Print Merchant Copy",
                            action = {
                                viewModelScope.launch(Dispatchers.IO) {
                                    printFundTransferReceipt(fundTransfer, ReceiptCopy.MERCHANT)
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

    fun getCommercialBanks() {
        viewModelScope.launch(Dispatchers.IO) {
           val response =  getCommercialBankUseCase.invoke()

            if(response.isSuccess) {
                val banks = response.getOrNull()
                banks?.let {
                    commercialBanks.addAll(banks)
                }
            }
        }
    }

    fun validateInterBankAccountNumber(accountNumber: String, bankCode: String) {
        viewModelScope.launch(Dispatchers.IO) {
            _interBankUiState.value = InterBankFundTransferUiState.Loading("Validating Account")
            val response = nameEnquiryUseCase.invoke(AccountNameEnquiry(accountNumber = accountNumber, bankCode = bankCode))

            if (response.isSuccess) {
                if (response.getOrNull()?.successful == true) {
                    _interBankUiState.value = InterBankFundTransferUiState.AccountValidated(
                        accountName = response.getOrNull()?.name?: "NA",
                        accountNumber = response.getOrNull()?.accountNumber ?: ""
                    )
                } else {
                    Timber.d("Account Number: ${accountNumber}")
                    // val error = json.decodeFromString<ApiErrorResponse>(throwable.message!!)
                    Timber.d("error: ${response.getOrNull()?.responseMessage}")
                    _uiEvents.send(UiEvent.ShowToast(response.getOrNull()?.responseMessage ?: "An Error Occurred"))
                    _interBankUiState.value = InterBankFundTransferUiState.AccountValidation
                }

            } else {
                response.getOrElse(){ throwable ->
                    Timber.d("Account Number: ${accountNumber}")
                    val error = json.decodeFromString<ApiErrorResponse>(throwable.message!!)
                    Timber.d("error: ${error.message}")
                    _uiEvents.send(UiEvent.ShowToast(error.message ?: "An Error Occurred"))
                    _interBankUiState.value = InterBankFundTransferUiState.AccountValidation
                }
            }
        }
    }

    @OptIn(ExperimentalTime::class)
    fun makeInterBankTransferFundRequest(
        amount: String,
        accountNumber: String,
        accountName: String,
        narration: String,
        phoneNumber: String,
        bank: String,
        bankCode: String
    ) {
        viewModelScope.launch(Dispatchers.IO) {
            _interBankUiState.value = InterBankFundTransferUiState.Loading("Performing Transaction")
            val reference = "POS_INTER_REF_${generateRandomNumber(11)}"
            val interBankFundTransferRequest = InterBankFundTransferRequest(
                amount = amount,
                payerAccountNumber = sessionManager.getUserAccountNumber(),
                payer = sessionManager.getUserAccountName().uppercase(),
                receiverBankCode = bankCode,
                receiverAccountNumber = accountNumber,
                receiverName = accountName,
                receiverPhoneNumber = phoneNumber,
                narration = narration,
                userId = sessionManager.getUserId(),
                reference = reference,
                terminalId = sessionManager.getTerminalIDFromLogin(),
                receiverBvn = "NA",
                receiverAccountType = "NA",
                receiverKyc = "NA",
                agentId = "AGENT078",//TODO: TO BE LOOKED AT
            )

            val response = interBankTransferFundUseCase.invoke(interBankFundTransferRequest)
            val date = Date(Clock.System.now().toEpochMilliseconds())
            val fundTransfer = FundTransfer(
                amount = amount,
                toAccount = accountNumber,
                accountName = accountName,
                narration = narration,
                reference = reference,
                agentId = "",
                isSuccessful = response.getOrNull()?.innerResponseData?.isSuccessFul ?: false,
                responseMessage = response.getOrNull()?.innerResponseData?.responseMessage ?: "Transfer Failed",
                responseCode = response.getOrNull()?.innerResponseData?.responseCode ?: "96",
                date = date,
                dateTime = date.datetimeYyyyMmDdHhMmSs(),
                paymentChannelKey = PaymentChannelKey.FUND_TRANSFER,
                terminalId = sessionManager.getTerminalIDFromLogin(),
                merchantId = sessionManager.getMerchantID(),
                merchantName = sessionManager.getMerchantID(),
                merchantLocation = sessionManager.getMerchantID(),
                appVersion = BuildConfig.VERSION_NAME,
                receiverBank = bank,
                receiverBankCode = bankCode,
                sessionID = response.getOrNull()?.innerResponseData?.sessionID ?: ""
            )

            Timber.d("Fund Transfer: $fundTransfer")

            val isTransactionSaved = persistNonCardTransactionUseCase.invoke(fundTransfer.toNonCardTransactionEntity())
            Timber.d("Is Waya Fund Transfer Saved: $isTransactionSaved")
            val responseData = response.getOrNull()
            if (response.isSuccess) {
                if (responseData?.innerResponseData != null) {
                    _interBankUiState.value = InterBankFundTransferUiState.StatusWithDualAction(
                        title = "${responseData.innerResponseData.responseMessage}",
                        message = "N${formatAmount(amount.toDouble())} to $accountName",
                        isSuccessful = responseData.innerResponseData.isSuccessFul == true,
                        positiveAction = StatusAction(
                            title = "Print Merchant Copy",
                            action = {
                                viewModelScope.launch(Dispatchers.IO) {
                                    printFundTransferReceipt(fundTransfer, ReceiptCopy.MERCHANT)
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
                    _interBankUiState.value = InterBankFundTransferUiState.StatusWithDualAction(
                        title = "Transfer  Failed",
                        message = responseData?.message ?: "Failed",
                        isSuccessful = false,
                        positiveAction = StatusAction(
                            title = "Print Merchant Copy",
                            action = {
                                viewModelScope.launch(Dispatchers.IO) {
                                    printFundTransferReceipt(fundTransfer, ReceiptCopy.MERCHANT)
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
            }else {
                response.getOrElse {
                    _interBankUiState.value = InterBankFundTransferUiState.StatusWithDualAction(
                        title = "Transfer  Failed",
                        message = responseData?.message ?: "Process Failed",
                        isSuccessful = false,
                        positiveAction = StatusAction(
                            title = "Print Merchant Copy",
                            action = {
                                viewModelScope.launch(Dispatchers.IO) {
                                    printFundTransferReceipt(fundTransfer, ReceiptCopy.MERCHANT)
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

    private fun printFundTransferReceipt(fundTransfer: FundTransfer, receiptCopy: ReceiptCopy) {
        viewModelScope.launch {
            _wayaBankUiState.value = WayaFundTransferUiState.Loading(
                message = "Printing receipt\nPlease wait..."
            )
            _interBankUiState.value = InterBankFundTransferUiState.Loading(
                message = "Printing receipt\nPlease wait..."
            )
            val result = receiptPrinter.printFundTransferReceipt(
                fundTransfer,
                receiptCopy,
            )

            result.getOrElse { error ->
                updatePrintingStatusAfterFailedPrinting(fundTransfer,error.message.orEmpty(), receiptCopy)
            }
            updatePrintingStatusAfterSuccessfulPrinting(fundTransfer, receiptCopy)
        }
    }

    private fun updatePrintingStatusAfterSuccessfulPrinting(fundTransfer: FundTransfer, receiptCopy: ReceiptCopy) {
        _wayaBankUiState.value = WayaFundTransferUiState.StatusWithDualAction(
            title = "Print Success",
            message = "Do you want to print the Customer's copy?",
            isSuccessful = true,
            positiveAction = StatusAction(
                title = "Print Customer Copy",
                action = {
                    viewModelScope.launch(Dispatchers.IO) {
                        printFundTransferReceipt(fundTransfer, ReceiptCopy.CUSTOMER)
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

        _interBankUiState.value = InterBankFundTransferUiState.StatusWithDualAction(
            title = "Print Success",
            message = "Do you want to print the Customer's copy?",
            isSuccessful = true,
            positiveAction = StatusAction(
                title = "Print Customer Copy",
                action = {
                    viewModelScope.launch(Dispatchers.IO) {
                        printFundTransferReceipt(fundTransfer, ReceiptCopy.CUSTOMER)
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

    private fun updatePrintingStatusAfterFailedPrinting(fundTransfer: FundTransfer, message: String, receiptCopy: ReceiptCopy) {
        _wayaBankUiState.value = WayaFundTransferUiState.StatusWithDualAction(
            title = "Printing Failed",
            message =  message,
            isSuccessful = false,
            positiveAction = StatusAction(
                title = "Try Again",
                action = {
                    viewModelScope.launch(Dispatchers.IO) {
                        printFundTransferReceipt(fundTransfer, receiptCopy)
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

        _interBankUiState.value = InterBankFundTransferUiState.StatusWithDualAction(
            title = "Printing Failed",
            message =  message,
            isSuccessful = false,
            positiveAction = StatusAction(
                title = "Try Again",
                action = {
                    viewModelScope.launch(Dispatchers.IO) {
                        printFundTransferReceipt(fundTransfer, receiptCopy)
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


    fun showBankDialog() {
        viewModelScope.launch(Dispatchers.IO) {
            wayaDialogModel = WaysDialogModel.CommercialBanksDialog(commercialBanks)
        }
    }

    fun dismissDialog() {
        viewModelScope.launch(Dispatchers.IO) {
            wayaDialogModel = null
        }
    }

    fun isWithinRange(value: String): Boolean {
        val number = value.toDoubleOrNull() ?: return false
        return number in 0.01..1_000_000.0
    }


    sealed class UiEvent {
        data class ShowToast(val message: String) : UiEvent()
        data object Success: UiEvent()
        data object GoHome: UiEvent()
    }


    val fundTransferList = listOf(
        FundTransferItemModel(
            name = "Waya Bank",
            color = cream,
            category = FundTransferCategory.WAYA_BANK,
            icon = R.drawable.transfer_icon
        ),
        FundTransferItemModel(
            name = "Other Banks",
            color = cream,
            category = FundTransferCategory.COMMERCIAL_BANKS,
            icon = R.drawable.ic_bank_icon
        )
    )

}