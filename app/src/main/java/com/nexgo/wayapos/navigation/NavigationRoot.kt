package com.nexgo.wayapos.navigation

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.viewmodel.navigation3.rememberViewModelStoreNavEntryDecorator
import androidx.navigation3.runtime.NavEntry
import androidx.navigation3.runtime.NavKey
import androidx.navigation3.runtime.rememberNavBackStack
import androidx.navigation3.runtime.rememberSaveableStateHolderNavEntryDecorator
import androidx.navigation3.ui.NavDisplay
import com.nexgo.wayapos.presentation.billpayment.BillPaymentScreen
import com.nexgo.wayapos.presentation.billpayment.airtime.AirtimePaymentScreen
import com.nexgo.wayapos.presentation.billpayment.betting.BettingPaymentScreen
import com.nexgo.wayapos.presentation.billpayment.cable.CablePaymentScreen
import com.nexgo.wayapos.presentation.billpayment.data.DataPaymentScreen
import com.nexgo.wayapos.presentation.billpayment.electricity.ElectricityPaymentScreen
import com.nexgo.wayapos.presentation.billpayment.epin.EPinPaymentScreen
import com.nexgo.wayapos.presentation.billpayment.model.BillsCategory
import com.nexgo.wayapos.presentation.carddispute.CardDisputeScreen
import com.nexgo.wayapos.presentation.cardtransaction.CardTransactionScreenUi
import com.nexgo.wayapos.presentation.eod.EODScreen
import com.nexgo.wayapos.presentation.eod.EndOfDayScreen
import com.nexgo.wayapos.presentation.eod.EodTransactionDetailsScreenUi
import com.nexgo.wayapos.data.local.entity.GenericTransaction
import com.nexgo.wayapos.data.remote.model.fundtransfer.accounthistory.TransactionHistoryData
import com.nexgo.wayapos.presentation.eod.ReprintScreen
import com.nexgo.wayapos.presentation.eod.model.EodCategory
import com.nexgo.wayapos.presentation.fundtransfer.FundTransferScreen
import com.nexgo.wayapos.presentation.fundtransfer.InterBankFundTransferScreen
import com.nexgo.wayapos.presentation.fundtransfer.WayaBankFundTransferScreen
import com.nexgo.wayapos.presentation.home.HomeScreen
import com.nexgo.wayapos.presentation.home.model.MenuCategory
import com.nexgo.wayapos.presentation.keyexchange.KeyExchangeScreenUi
import com.nexgo.wayapos.presentation.keyexchange.KeyExchangeViewModel
import com.nexgo.wayapos.presentation.login.LoginScreen
import com.nexgo.wayapos.presentation.services.ServicesScreen
import com.nexgo.wayapos.presentation.transactionhistory.TransactionHistoryDetailsScreen
import com.nexgo.wayapos.presentation.transactionhistory.TransactionsHistoryScreen
import kotlinx.serialization.Serializable
import timber.log.Timber

@Serializable
data object LoginScreen: NavKey

@Serializable
data class KeyExchangeScreen(val terminalId: String): NavKey
@Serializable
data object HomeScreen: NavKey

@Serializable
data class CardTransactionScreen(val transactionType: String): NavKey

@Serializable
data object TransactionsHistoryScreen: NavKey

@Serializable
data class TransactionsHistoryDetailsScreen(val transactionHistoryData: TransactionHistoryData): NavKey

@Serializable
data object FundTransferScreen: NavKey

@Serializable
data object WayaFundTransferScreen: NavKey

@Serializable
data object InterBankFundTransferScreen: NavKey

@Serializable
data object BillPaymentScreen: NavKey

@Serializable
data object CablePaymentScreen: NavKey

@Serializable
data object AirtimePaymentScreen: NavKey

@Serializable
data object DataPaymentScreen: NavKey

@Serializable
data object ElectricityPaymentScreen: NavKey

@Serializable
data object BettingPaymentScreen: NavKey

@Serializable
data object EPinPaymentScreen: NavKey

@Serializable
data object EODScreen: NavKey

@Serializable
data object ServicesScreen: NavKey

@Serializable
data object CardDisputeScreen: NavKey

@Serializable
data object ReprintScreen: NavKey

@Serializable
data object EndOfDayScreen: NavKey

@Serializable
data class EodTransactionDetailsScreen(
    val showPrintButton: Boolean = false,
    val paymentTypeChannel: String,
    val genericTransaction: GenericTransaction
): NavKey


@Composable
fun NavigationRoot(
    isTerminalIdLoaded: Boolean,
    modifier: Modifier = Modifier
) {
    val startScreen = if (isTerminalIdLoaded) HomeScreen else LoginScreen
    val backstack = rememberNavBackStack(startScreen) //Last Is First
    NavDisplay(
        modifier = modifier,
        backStack = backstack,
        entryDecorators = listOf(
            rememberSaveableStateHolderNavEntryDecorator(),
            rememberViewModelStoreNavEntryDecorator()
        ),
        entryProvider = { key ->
            when(key) {
                is LoginScreen -> {
                    NavEntry(
                        key = key
                    ) {
                        LoginScreen(){ terminalId ->
                            //TODO: TO BE CHECKED
                            backstack.remove(LoginScreen)
                            backstack.add(KeyExchangeScreen(terminalId))
                            //backstack.add(HomeScreen)
                        }
                    }
                }
                is HomeScreen -> {
                    NavEntry(
                        key = key
                    ) {
                        HomeScreen(
                            onButtonClicked = {
                            backstack.add(
                                KeyExchangeScreen(terminalId = it)
                            )
                        },
                            onMenuItemClicked = { menuCategory ->
                                when(menuCategory) {
                                    MenuCategory.CARD -> {
                                        backstack.add(CardTransactionScreen("Withdraw"))
                                    }
                                    MenuCategory.FUND_TRANSFER -> {
                                        backstack.add(FundTransferScreen)
                                    }
                                    MenuCategory.BILL_PAYMENT -> {
                                        backstack.add(BillPaymentScreen)
                                    }
                                    MenuCategory.TRANSACTION_HISTORY -> {
                                        backstack.add(TransactionsHistoryScreen)
                                    }
                                    MenuCategory.EOD -> {
                                        backstack.add(EODScreen)
                                    }
                                    MenuCategory.SERVICES -> {
                                        backstack.add(ServicesScreen)
                                    }
                                    MenuCategory.CARD_DISPUTE -> {
                                        backstack.add(CardDisputeScreen)
                                    }
                                }
                            }
                        )
                    }
                }

                is KeyExchangeScreen -> {
                    NavEntry(
                        key = key,
                    ) {
                        val viewModel = hiltViewModel<KeyExchangeViewModel, KeyExchangeViewModel.Factory>(
                            // Note: We need a new ViewModel for every new RouteB instance. Usually
                            // we would need to supply a `key` String that is unique to the
                            // instance, however, the ViewModelStoreNavEntryDecorator (supplied
                            // above) does this for us, using `NavEntry.contentKey` to uniquely
                            // identify the viewModel.
                            //
                            // tl;dr: Make sure you use rememberViewModelStoreNavEntryDecorator()
                            // if you want a new ViewModel for each new navigation key instance.
                            creationCallback = { factory ->
                                factory.create(key)
                            }
                        )
                        KeyExchangeScreenUi(
                            terminalId = key.terminalId,
                            viewModel = viewModel
                        ) {
                            backstack.removeLastOrNull()
                            backstack.add(HomeScreen)
                        }
                    }
                }

                is CardTransactionScreen -> {
                    NavEntry(key = key) {
                        CardTransactionScreenUi(transactionType = key.transactionType) {
                            Timber.d("Back Block Called")
                            backstack.removeLastOrNull()
                        }
                    }
                }
                is CardDisputeScreen -> {
                    NavEntry(key = key) {
                        CardDisputeScreen(){
                            backstack.removeLastOrNull()
                        }
                    }
                }

                is FundTransferScreen -> {
                    NavEntry(key = key) {
                        FundTransferScreen(
                            goToWayaBank = {
                                backstack.add(WayaFundTransferScreen)
                            },
                            goToInterBank = {
                                backstack.add(InterBankFundTransferScreen)
                            },
                            onBackClicked = {
                                backstack.removeLastOrNull()
                            }
                        )
                    }
                }

                is WayaFundTransferScreen -> {
                    NavEntry(key = key) {
                        WayaBankFundTransferScreen(
                            onBackClicked = {
                                backstack.removeLastOrNull()
                            },
                            onGoHome = {
                                backstack.clear()
                                backstack.add(HomeScreen)
                            }
                        )
                    }
                }
                is InterBankFundTransferScreen -> {
                    NavEntry(key = key) {
                        InterBankFundTransferScreen(
                            onBackClicked = {
                                backstack.removeLastOrNull()
                            },
                            onGoHome = {
                                backstack.clear()
                                backstack.add(HomeScreen)
                            }
                        )
                    }
                }
                is BillPaymentScreen -> {
                    NavEntry(key = key) {
                        BillPaymentScreen(
                            onBillItemClicked = { category ->
                                when(category) {
                                    BillsCategory.AIRTIME -> {
                                        backstack.add(AirtimePaymentScreen)
                                    }
                                    BillsCategory.DATA -> {
                                        backstack.add(DataPaymentScreen)
                                    }
                                    BillsCategory.CABLE -> {
                                        backstack.add(CablePaymentScreen)
                                    }
                                    BillsCategory.ELECTRICITY -> {
                                        backstack.add(ElectricityPaymentScreen)
                                    }
                                    BillsCategory.BETTING -> {
                                        backstack.add(BettingPaymentScreen)
                                    }
                                    BillsCategory.E_PIN -> {
                                        backstack.add(EPinPaymentScreen)
                                    }
                                }
                            },
                            onBackClicked = {
                                backstack.removeLastOrNull()
                            }
                        )
                    }
                }
                is AirtimePaymentScreen -> {
                    NavEntry(key = key) {
                        AirtimePaymentScreen(
                            onBackClicked = {
                                backstack.removeLastOrNull()
                            },
                            onGoHome = {
                                backstack.clear()
                                backstack.add(HomeScreen)
                            }
                        )
                    }
                }
                is DataPaymentScreen -> {
                    NavEntry(key = key) {
                        DataPaymentScreen (
                            onBackClicked = {
                                backstack.removeLastOrNull()
                            },
                            onGoHome = {
                                backstack.clear()
                                backstack.add(HomeScreen)
                            }
                        )
                    }
                }
                is CablePaymentScreen -> {
                    NavEntry(key = key) {
                        CablePaymentScreen (
                            onBackClicked = {
                                backstack.removeLastOrNull()
                            },
                            onGoHome = {
                                backstack.clear()
                                backstack.add(HomeScreen)
                            }
                        )
                    }
                }

                is ElectricityPaymentScreen -> {
                    NavEntry(key = key) {
                        ElectricityPaymentScreen (
                            onBackClicked = {
                                backstack.removeLastOrNull()

                            },
                            onGoHome = {
                                backstack.clear()
                                backstack.add(HomeScreen)
                            }
                        )
                    }
                }
                is BettingPaymentScreen -> {
                    NavEntry(key = key) {
                        BettingPaymentScreen (
                            onBackClicked = {
                                backstack.removeLastOrNull()
                            },
                            onGoHome = {
                                backstack.clear()
                                backstack.add(HomeScreen)
                            }
                        )
                    }
                }
                is EPinPaymentScreen -> {
                    NavEntry(key = key) {
                        EPinPaymentScreen (
                            onBackClicked = {
                                backstack.removeLastOrNull()
                            },
                            onGoHome = {
                                backstack.clear()
                                backstack.add(HomeScreen)
                            }
                        )
                    }
                }
                is TransactionsHistoryScreen -> {
                    NavEntry(key = key) {
                        TransactionsHistoryScreen(
                            onTransactionClicked = { data ->
                                backstack.add(TransactionsHistoryDetailsScreen(data))
                            },
                            onBackClicked = {
                                backstack.removeLastOrNull()
                            }
                        )
                    }
                }
                is TransactionsHistoryDetailsScreen -> {
                    NavEntry(key = key) {
                        TransactionHistoryDetailsScreen(
                            model = key.transactionHistoryData,
                            onBackClicked = {
                                backstack.removeLastOrNull()
                            }
                        )
                    }
                }
                is EODScreen -> {
                    NavEntry(key = key) {
                        EODScreen(
                            onItemClicked = {category ->
                                when(category) {
                                    EodCategory.REPRINT-> {
                                        backstack.add(ReprintScreen)
                                    }
                                    else -> {
                                        backstack.add(EndOfDayScreen)
                                    }
                                }
                            }, onBackClicked = {
                                backstack.removeLastOrNull()

                            })
                    }
                }
                is ReprintScreen -> {
                    NavEntry(key = key) {
                        ReprintScreen(
                            onTransactionClicked = { transaction ->
                                backstack.add(
                                    EodTransactionDetailsScreen(
                                        showPrintButton = true,
                                        paymentTypeChannel = transaction.paymentChannelKey,
                                        genericTransaction = transaction
                                    )
                                )
                            },
                            onBackClicked = {
                                backstack.removeLastOrNull()
                            }
                        )
                    }
                }
                is EndOfDayScreen -> {
                    NavEntry(key = key) {
                        EndOfDayScreen(
                            onTransactionClicked = { transaction ->
                                backstack.add(
                                    EodTransactionDetailsScreen(
                                        paymentTypeChannel = transaction.paymentChannelKey,
                                        genericTransaction = transaction
                                    )
                                )
                            },
                            onBackClicked = {
                                backstack.removeLastOrNull()
                            }
                        )
                    }
                }
                is EodTransactionDetailsScreen -> {
                    NavEntry(key = key) {
                        EodTransactionDetailsScreenUi(
                            showPrintReceiptButton = key.showPrintButton,
                            paymentChannelType = key.paymentTypeChannel,
                            transaction = key.genericTransaction
                        ) {
                            backstack.removeLastOrNull()
                        }
                    }
                }
                is ServicesScreen -> {
                    NavEntry(key = key) {
                        ServicesScreen(
                            onBackClicked = {
                                backstack.removeLastOrNull()
                            },
                            onLogOut = {
                                backstack.clear()
                                backstack.add(LoginScreen)
                            }
                        )
                    }
                }
                else -> throw RuntimeException("Invalid NavKey.")
            }
        }
    )
}
