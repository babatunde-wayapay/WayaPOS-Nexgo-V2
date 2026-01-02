package com.nexgo.wayapos.presentation.transactionhistory

import androidx.compose.runtime.MutableState
import androidx.compose.runtime.State
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.nexgo.wayapos.data.remote.model.fundtransfer.transfer.AccountHistoryQuery
import com.nexgo.wayapos.presentation.components.model.WaysDialogModel
import com.nexgo.wayapos.presentation.screens.StatusAction
import com.nexgo.wayapos.presentation.transactionhistory.model.TransactionHistoryUiState
import com.nexgo.wayapos.domain.usescase.accountUseCases.GetAccountTransactionHistoryUseCase
import com.nexgo.wayapos.utils.getStartOfToday
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class TransactionHistoryViewModel @Inject constructor(
    private val getAccountTransactionHistoryUseCase: GetAccountTransactionHistoryUseCase
): ViewModel() {

    private val _transactionHistoryUiState: MutableState<TransactionHistoryUiState> = mutableStateOf(TransactionHistoryUiState.Initialized)
    val transactionHistoryUiState: State<TransactionHistoryUiState> = _transactionHistoryUiState

    private val _uiEvents = Channel<UiEvent>()
    val uiEvents = _uiEvents.receiveAsFlow()

    var wayaDialogModel: WaysDialogModel? by mutableStateOf(null)

    var selectedDate by mutableStateOf("")

    fun getTodayTransactionHistory() {
        viewModelScope.launch {
            selectedDate = ""
            _transactionHistoryUiState.value = TransactionHistoryUiState.Loading(
                title = "Fetching Today's Transaction",
                message = "Please wait"
            )
            val fromDate = getStartOfToday()
            val toDate = getStartOfToday()
            val response = getAccountTransactionHistoryUseCase.invoke(
                AccountHistoryQuery(
                    fromDate = fromDate,
                    toDate = toDate
                )
            )

            if (response.isSuccess) {
                val transactions = response.getOrNull()?.data?.transactionHistory
                if (transactions?.isNotEmpty() == true) {
                    _transactionHistoryUiState.value = TransactionHistoryUiState.AccountTransaction(transactions.sortedByDescending { it.updatedAt })
                } else {
                    _transactionHistoryUiState.value = TransactionHistoryUiState.NoTransaction("No Transactions has been performed Today")
                }
            } else {
               response.getOrElse { throwable ->
                   _transactionHistoryUiState.value = TransactionHistoryUiState.StatusWithDualAction(
                       isSuccessful = false,
                       title = response.getOrNull()?.message ?: "An Error Occurred",
                       message = throwable.message ?: "Error",
                       positiveAction = StatusAction(
                           title = "Try Again",
                           action = {
                               viewModelScope.launch(Dispatchers.IO) {

                               }
                           }
                       ),
                       negativeAction = StatusAction(
                           title = "Go Home",
                           action = {
                               viewModelScope.launch(Dispatchers.IO) {
                               }
                           }
                       )
                   )

               }
            }

        }
    }
    fun getSelectedDateTransactionHistory(selectedDate: String) {
        viewModelScope.launch {
            _transactionHistoryUiState.value = TransactionHistoryUiState.Loading(
                title = "Fetching Transactions on $selectedDate",
                message = "Please wait"
            )
            val fromDate = selectedDate
            val toDate = selectedDate
            val response = getAccountTransactionHistoryUseCase.invoke(AccountHistoryQuery(
                fromDate = fromDate,
                toDate = toDate
            ))

            if (response.isSuccess) {
                val transactions = response.getOrNull()?.data?.transactionHistory
                if (transactions?.isNotEmpty() == true) {
                    _transactionHistoryUiState.value = TransactionHistoryUiState.AccountTransaction(transactions.sortedByDescending { it.updatedAt })
                } else {
                    _transactionHistoryUiState.value = TransactionHistoryUiState.NoTransaction("No Transactions has been performed on " +
                            selectedDate
                    )
                }
            } else {
                response.getOrElse { throwable ->
                    _transactionHistoryUiState.value = TransactionHistoryUiState.StatusWithDualAction(
                        isSuccessful = false,
                        title = response.getOrNull()?.message ?: "An Error Occurred",
                        message = throwable.message ?: "Error",
                        positiveAction = StatusAction(
                            title = "Try Again",
                            action = {
                                viewModelScope.launch(Dispatchers.IO) {
                                    getSelectedDateTransactionHistory(selectedDate)
                                }
                            }
                        ),
                        negativeAction = StatusAction(
                            title = "Go Home",
                            action = {
                                viewModelScope.launch(Dispatchers.IO) {
                                    _uiEvents.send(UiEvent.GoHome)
                                }
                            }
                        )
                    )

                }
            }

        }
    }

   fun getTransactionType(type: String?): String {
        return when (type) {
            "BILLS_PAYMENT" -> "Bill Payment"
            "INTER_BANK_TRANSFER" -> "Inter Fund Transfer"
            "LOCAL_FUNDS_TRANSFER" -> "Waya Fund Transfer"
            else -> "Card"
        }
    }




    sealed class UiEvent {
        data class ShowToast(val message: String) : UiEvent()
        data object Success: UiEvent()
        data object GoHome: UiEvent()
    }
}