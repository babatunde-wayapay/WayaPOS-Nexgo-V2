package com.nexgo.wayapos.presentation.home

import androidx.compose.runtime.MutableState
import androidx.compose.runtime.State
import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.nexgo.wayapos.R
import com.nexgo.wayapos.domain.usescase.accountUseCases.GetAccountBalanceUseCase
import com.nexgo.wayapos.presentation.home.model.HomeScreenUiState
import com.nexgo.wayapos.presentation.home.model.MenuCategory
import com.nexgo.wayapos.presentation.home.model.MenuItemModel
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class HomeViewModel @Inject constructor(
    private val getAccountBalanceUseCase: GetAccountBalanceUseCase
): ViewModel() {


    private val _homeScreenUiState: MutableState<HomeScreenUiState> = mutableStateOf(HomeScreenUiState.Loading)
    val homeScreenUiState: State<HomeScreenUiState> = _homeScreenUiState



    fun getAccountBalance() {
        viewModelScope.launch(Dispatchers.IO) {
            val response = getAccountBalanceUseCase.invoke()

            if (response.isSuccess) {
                val result = response.getOrNull()
                if (result?.responseData != null) {
                    _homeScreenUiState.value = HomeScreenUiState.AccountDetails(
                        accountBalance = result.responseData.data?.data?.availableBalance ?: "Not Available"
                    )
                }
            } else {

            }
        }
    }





    val menuList = listOf(
        MenuItemModel("Withdraw", category = MenuCategory.CARD, R.drawable.withdraw_icon),
        MenuItemModel("Fund Transfer", category = MenuCategory.FUND_TRANSFER,R.drawable.transfer_icon),
        MenuItemModel("Bills Payment", category = MenuCategory.BILL_PAYMENT,R.drawable.bill_payment_icon),
        MenuItemModel("Transaction History", category = MenuCategory.TRANSACTION_HISTORY,R.drawable.transaction_history_icon),
        MenuItemModel("EOD",category = MenuCategory.EOD, R.drawable.eod_icon),
        MenuItemModel("Card Dispute",category = MenuCategory.CARD_DISPUTE, R.drawable.ic_card),
        MenuItemModel("Services",category = MenuCategory.SERVICES, R.drawable.services_icon),
    )
}