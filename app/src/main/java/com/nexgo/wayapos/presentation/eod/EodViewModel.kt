package com.nexgo.wayapos.presentation.eod

import androidx.compose.runtime.MutableState
import androidx.compose.runtime.State
import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope

import com.nexgo.wayapos.presentation.eod.model.AirtimeDetails
import com.nexgo.wayapos.presentation.eod.model.BettingDetails
import com.nexgo.wayapos.presentation.eod.model.CableTvDetails
import com.nexgo.wayapos.presentation.eod.model.CardTransactionDetails
import com.nexgo.wayapos.presentation.eod.model.DataBillDetails
import com.nexgo.wayapos.presentation.eod.model.ElectricityDetails
import com.nexgo.wayapos.presentation.eod.model.EndOfDayUiState
import com.nexgo.wayapos.presentation.eod.model.EodCategory
import com.nexgo.wayapos.presentation.eod.model.EodItemModel
import com.nexgo.wayapos.presentation.eod.model.EodTransactionDetailsUiState
import com.nexgo.wayapos.presentation.eod.model.EpinDetails
import com.nexgo.wayapos.presentation.eod.model.FundTransferDetails
import com.nexgo.wayapos.presentation.eod.model.ReprintUiState
import com.nexgo.wayapos.presentation.eod.model.TransactionListItemModel
import com.nexgo.wayapos.presentation.eod.section.formatAmount
import com.nexgo.wayapos.printing.ReceiptPrinter
import com.nexgo.wayapos.R
import com.nexgo.wayapos.data.local.SessionManager
import com.nexgo.wayapos.data.local.entity.GenericTransaction
import com.nexgo.wayapos.data.remote.model.billpayment.responses.Pin
import com.nexgo.wayapos.domain.usescase.GetEodUseCase
import com.nexgo.wayapos.domain.usescase.GetLastTransactionUseCase
import com.nexgo.wayapos.domain.usescase.GetTotalTransactionsUseCase
import com.nexgo.wayapos.ui.theme.cream
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.launch
import kotlinx.serialization.json.Json
import java.lang.Exception
import javax.inject.Inject
import kotlin.text.get

@HiltViewModel
class EodViewModel @Inject constructor(
    private val getLastTransactionUseCase: GetLastTransactionUseCase,
    private val eodUseCase: GetEodUseCase,
    private val getTotalTransactionsUseCase: GetTotalTransactionsUseCase,
    private val printer: ReceiptPrinter,
    private val sessionManager: SessionManager,
    private val json: Json,
): ViewModel() {


    private val _endOfDayUiState: MutableState<EndOfDayUiState> = mutableStateOf(EndOfDayUiState.Loading)
    val endOfDayUiState: State<EndOfDayUiState> = _endOfDayUiState

    private val _reprintUiState: MutableState<ReprintUiState> = mutableStateOf(ReprintUiState.Loading)
    val reprintUiState: State<ReprintUiState> = _reprintUiState

    private val _eodTransactionDetailsUiState: MutableState<EodTransactionDetailsUiState> = mutableStateOf(EodTransactionDetailsUiState.Init)
    val eodTransactionDetailsUiState: State<EodTransactionDetailsUiState> = _eodTransactionDetailsUiState

    private val _uiEvents = Channel<UiEvent>()
    val uiEvents = _uiEvents.receiveAsFlow()

    private var cachedEndOfDayTransactions: MutableList<GenericTransaction> = mutableListOf()
    private var cachedFilteredEndOfDayTransactions: MutableList<GenericTransaction> = mutableListOf()

    fun printLastTransactionReceipt() {
        viewModelScope.launch(Dispatchers.IO) {
            val transaction = getLastTransactionUseCase(Unit)
            transaction?.let {
                val result = printer.reprintTransactionReceipt(transaction)
                result.getOrElse { error ->
                    _uiEvents.send(UiEvent.ShowToast("Printer Error: ${error.message}"))
                }
                if (result.isSuccess) {
                    _uiEvents.send(UiEvent.ShowToast("Printing Successful"))
                }
            } ?: run {
                _uiEvents.send(UiEvent.ShowToast("No Transaction to Print"))
            }

        }
    }

    fun showEndOfDayTransactions() {
        viewModelScope.launch(Dispatchers.IO) {
            val transactions = eodUseCase.invoke(Unit)
            if (transactions.isEmpty()) {
                _endOfDayUiState.value = EndOfDayUiState.NoTransactions
            } else {
                val transactionItems = transactions.map { transaction -> TransactionListItemModel(genericTransaction = transaction) }
                cachedEndOfDayTransactions.addAll(transactions)
                _endOfDayUiState.value = EndOfDayUiState.Success(transactionItems)
            }
        }
    }

    fun showPOSTransactions() {
        viewModelScope.launch(Dispatchers.IO) {
            val transactions = getTotalTransactionsUseCase.invoke(Unit)
            if (transactions.isEmpty()) {
                _reprintUiState.value = ReprintUiState.NoTransactions
            } else {
                val transactionItems = transactions.map { transaction -> TransactionListItemModel(genericTransaction = transaction) }
                _reprintUiState.value = ReprintUiState.Success(transactionItems)
            }
        }
    }


    fun reprintTransaction(transaction: GenericTransaction) {
        viewModelScope.launch {
            val result = printer.reprintTransactionReceipt(transaction,)

            result.getOrElse { error ->
                _uiEvents.send(UiEvent.ShowToast("Printer Error: ${error.message}"))
            }
            if (result.isSuccess) {
                _uiEvents.send(UiEvent.ShowToast("Printing Successful"))
            }
        }
    }

    fun printEndOfDayReceipt() {
        viewModelScope.launch {
            val result = printer.printEndOfDayReceipt(cachedEndOfDayTransactions)

            result.getOrElse { error ->
                _uiEvents.send(UiEvent.ShowToast("Printer Error: ${error.message}"))
            }
            if (result.isSuccess) {
                _uiEvents.send(UiEvent.ShowToast("Printing Successful"))
            }
        }
    }



    fun showTransactionDetails(genericTransaction: GenericTransaction) {
        when(genericTransaction.paymentChannelKey) {
            "Card" -> {
                val cardTransactionDetails = CardTransactionDetails(
                    amount = formatAmount(genericTransaction.amount) ?: "0.00",
                    responseCode = genericTransaction.transactionData["respcode"] ?: "",
                    responseMessage = genericTransaction.transactionData["message"] ?: "",
                    dateTime = genericTransaction.transactionData["datetime"] ?: "",
                    cardHolder = genericTransaction.transactionData["cardholdername"] ?: "",
                    cardType = genericTransaction.transactionData["appLabel"] ?: "",
                    pan = genericTransaction.transactionData["pan"] ?: "",
                    cardExpiry = genericTransaction.transactionData["cardExpireDate"] ?: "",
                    aid = genericTransaction.transactionData["aid"] ?: "",
                    stan = genericTransaction.transactionData["stan"] ?: "",
                    rrn = genericTransaction.transactionData["rrn"] ?: ""
                )
                _eodTransactionDetailsUiState.value = EodTransactionDetailsUiState.CardTransaction(cardTransactionDetails)
            }
            "FUND_TRANSFER" -> {
                val fundTransferDetails = FundTransferDetails(
                    amount = formatAmount(genericTransaction.amount) ?: "0.00",
                    responseCode = genericTransaction.transactionData["respcode"] ?: "",
                    responseMessage = genericTransaction.transactionStatus.name,
                    dateTime = genericTransaction.transactionData["date"] ?: "",
                    accountName = genericTransaction.transactionData["accountName"] ?: "",
                    receiverAccountNumber = genericTransaction.transactionData["toAccount"] ?: "",
                    receiverBank = genericTransaction.transactionData["receiverBank"] ?: "",
                    narration = genericTransaction.transactionData["narration"] ?: "",
                    reference = genericTransaction.transactionData["reference"] ?: "",

                )
                _eodTransactionDetailsUiState.value = EodTransactionDetailsUiState.FundTransfer(fundTransferDetails)
            }
            "BILLS_PAYMENT" -> {
                val transactionType = genericTransaction.transactionData["transactionType"] ?: ""
                when(transactionType) {
                    "airtime" -> {
                        val airtimeDetails = AirtimeDetails(
                            amount = formatAmount(genericTransaction.amount) ?: "0.00",
                            network = genericTransaction.transactionData["provider"] ?: "",
                            phoneNumber = genericTransaction.transactionData["customerPhoneNumber"] ?: "",
                            dateTime = genericTransaction.transactionData["date"] ?: "",
                            customerName = genericTransaction.transactionData["name"] ?: "",
                            status = genericTransaction.transactionStatus.name,
                            reference = genericTransaction.transactionData["reference"] ?: "",
                        )
                        _eodTransactionDetailsUiState.value = EodTransactionDetailsUiState.BillsPayment(
                            airtimeDetails = airtimeDetails
                        )
                    }
                    "data" -> {
                        val dataBillDetails = DataBillDetails(
                            amount = formatAmount(genericTransaction.amount) ?: "0.00",
                            provider = genericTransaction.transactionData["provider"] ?: "",
                            dataPlan = genericTransaction.transactionData["dataPlan"] ?: "",
                            phoneNumber = genericTransaction.transactionData["customerPhoneNumber"] ?: "",
                            customerName = genericTransaction.transactionData["name"] ?: "",
                            dateTime = genericTransaction.transactionData["date"] ?: "",
                            status = genericTransaction.transactionStatus.name,
                            reference = genericTransaction.transactionData["reference"] ?: ""
                        )
                        _eodTransactionDetailsUiState.value = EodTransactionDetailsUiState.BillsPayment(
                            dataBillDetails = dataBillDetails
                        )
                    }
                    "electricity" -> {
                        val electricityDetails = ElectricityDetails(
                            amount = formatAmount(genericTransaction.amount) ?: "0.00",
                            provider = genericTransaction.transactionData["provider"] ?: "",
                            tokenAmount = genericTransaction.transactionData["tokenAmount"] ?: "",
                            phoneNumber = genericTransaction.transactionData["phoneNumber"] ?: "",
                            meterNumber = genericTransaction.transactionData["meterNumber"] ?: "",
                            address = genericTransaction.transactionData["address"] ?: "",
                            powerUnits = genericTransaction.transactionData["powerUnits"] ?: "",
                            tokenCode = genericTransaction.transactionData["tokenCode"] ?: "" ,
                            name = genericTransaction.transactionData["name"] ?: "",
                            dateTime = genericTransaction.transactionData["date"] ?: "",
                            status = genericTransaction.transactionStatus.name,
                            reference = genericTransaction.transactionData["reference"] ?: "",
                            email = genericTransaction.transactionData["email"] ?: ""
                        )
                        _eodTransactionDetailsUiState.value = EodTransactionDetailsUiState.BillsPayment(
                            electricityDetails = electricityDetails
                        )
                    }
                    "cable" -> {
                        val cableTvDetails = CableTvDetails(
                            amount = formatAmount(genericTransaction.amount) ?: "0.00",
                            provider = genericTransaction.transactionData["provider"] ?: "",
                            bouquet = genericTransaction.transactionData["bouquet"] ?: "",
                            totalAmount = genericTransaction.transactionData["totalAmount"] ?: "",
                            priceOption = genericTransaction.transactionData["priceOption"] ?: "",
                            accountName = genericTransaction.transactionData["accountName"] ?: "",
                            accountNumber = genericTransaction.transactionData["smartCardNumber"] ?: "",
                            dateTime = genericTransaction.transactionData["date"] ?: "",
                            reference = genericTransaction.transactionData["reference"] ?: "",
                            status = genericTransaction.transactionStatus.name,
                            email = genericTransaction.transactionData["email"] ?: ""
                        )
                        _eodTransactionDetailsUiState.value = EodTransactionDetailsUiState.BillsPayment(
                             cableTvDetails = cableTvDetails
                        )
                    }
                    "betting" -> {
                        val bettingDetails = BettingDetails(
                            amount = formatAmount(genericTransaction.amount) ?: "0.00",
                            provider = genericTransaction.transactionData["provider"] ?: "",
                            accountName = genericTransaction.transactionData["accountName"] ?: "",
                            accountNumber = genericTransaction.transactionData["accountNumber"] ?: "",
                            reference = genericTransaction.transactionData["reference"] ?: "",
                            dateTime = genericTransaction.transactionData["date"] ?: "",
                            status = genericTransaction.transactionStatus.name,
                            email = genericTransaction.transactionData["email"] ?: ""
                        )
                        _eodTransactionDetailsUiState.value = EodTransactionDetailsUiState.BillsPayment(
                            bettingDetails = bettingDetails
                        )
                    }
                    "epin" -> {
                        try {
                            val pinData = json.decodeFromString<List<Pin>>(genericTransaction.transactionData["pinDataList"] ?: "")
                            val epinDetails = EpinDetails(
                                amount = formatAmount(genericTransaction.amount) ?: "0.00",
                                provider = genericTransaction.transactionData["provider"] ?: "",
                                bundle = genericTransaction.transactionData["bundle"] ?: "",
                                accountName = genericTransaction.transactionData["accountName"] ?: "",
                                accountNumber = genericTransaction.transactionData["smartCardNumber"] ?: "",
                                reference = genericTransaction.transactionData["reference"] ?: "",
                                dateTime = genericTransaction.transactionData["date"] ?: "",
                                status = genericTransaction.transactionStatus.name,
                                email = genericTransaction.transactionData["email"] ?: "",
                                pinData = pinData
                            )
                            _eodTransactionDetailsUiState.value = EodTransactionDetailsUiState.BillsPayment(
                                epinDetails = epinDetails
                            )
                        } catch (e: Exception) {
                            val epinDetails = EpinDetails(
                                amount = formatAmount(genericTransaction.amount) ?: "0.00",
                                provider = genericTransaction.transactionData["provider"] ?: "",
                                bundle = genericTransaction.transactionData["bundle"] ?: "",
                                accountName = genericTransaction.transactionData["accountName"] ?: "",
                                accountNumber = genericTransaction.transactionData["smartCardNumber"] ?: "",
                                reference = genericTransaction.transactionData["reference"] ?: "",
                                dateTime = genericTransaction.transactionData["date"] ?: "",
                                status = genericTransaction.transactionStatus.name,
                                email = genericTransaction.transactionData["email"] ?: "",
                                pinData = emptyList()
                            )
                            _eodTransactionDetailsUiState.value = EodTransactionDetailsUiState.BillsPayment(
                                epinDetails = epinDetails
                            )
                        }
                    }
                    else -> {}
                }


            }
        }
    }

    fun getTransactionTypeTitle(transaction: GenericTransaction): String {
        val paymentChannel = transaction.paymentChannelKey
        return when (paymentChannel) {
            "Card" -> "Card"
            "FUND_TRANSFER" -> "Fund Transfer"
            "BILLS_PAYMENT" -> {
                val transactionType = transaction.transactionData["transactionType"] ?: ""
                when(transactionType) {
                    "airtime" -> "Airtime"
                    "data" -> "Data"
                    "electricity" -> "Electricity"
                    "cable" -> "Cable"
                    "betting" -> "Betting"
                    "epin" -> "E-Pin"
                    else -> "Bills Payment"
                }
            }
            else -> ""
        }
    }


    sealed class UiEvent {
        data class ShowToast(val message: String) : UiEvent()
    }
    val eodMenuList = listOf(
        EodItemModel(
            name = "Last Receipt",
            color = cream,
            category = EodCategory.LAST_RECEIPT,
            icon = R.drawable.transaction_history_icon
        ),
        EodItemModel(
            name = "Reprint",
            color = cream,
            category = EodCategory.REPRINT,
            icon = R.drawable.transaction_history_icon
        ),
        EodItemModel(
            name = "End Of Day",
            color = cream,
            category = EodCategory.END_OF_DAY,
            icon = R.drawable.transaction_history_icon
        ),
    )
}