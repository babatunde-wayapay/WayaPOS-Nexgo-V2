package com.nexgo.wayapos.presentation.transactionhistory

import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel

import com.nexgo.wayapos.R
import com.nexgo.wayapos.data.remote.model.fundtransfer.accounthistory.TransactionHistoryData
import com.nexgo.wayapos.presentation.components.ScaledDatePicker
import com.nexgo.wayapos.presentation.components.WayaAppBar
import com.nexgo.wayapos.presentation.login.StatusSection
import com.nexgo.wayapos.presentation.screens.StatusScreen
import com.nexgo.wayapos.presentation.transactionhistory.model.TransactionHistoryUiState
import com.nexgo.wayapos.presentation.transactionhistory.section.AccountTransactionListItem
import com.nexgo.wayapos.ui.theme.White
import java.text.SimpleDateFormat
import java.time.LocalDate
import java.util.Date
import java.util.Locale

@Composable
fun TransactionsHistoryScreen(
    modifier: Modifier = Modifier,
    viewModel: TransactionHistoryViewModel = hiltViewModel(),
    onTransactionClicked:(TransactionHistoryData) -> Unit,
    onBackClicked: () -> Unit
) {

    val context = LocalContext.current
    val controller = LocalSoftwareKeyboardController.current
    var showDatePicker by remember { mutableStateOf(false) }
    var selectedDateMillis by remember { mutableStateOf<Long?>(null) }

    // Convert the selected date in milliseconds to a formatted string
    val formattedDate = selectedDateMillis?.let { millis ->
        SimpleDateFormat("MMM dd, yyyy", Locale.getDefault()).format(Date(millis))
    } ?: "Select Date"



    Button(onClick = {  }) {
        Text(text = formattedDate)
    }

    val state = viewModel.transactionHistoryUiState.value

    LaunchedEffect(Unit) {
        viewModel.getTodayTransactionHistory()
        viewModel.uiEvents.collect { event ->
            when (event) {
                is TransactionHistoryViewModel.UiEvent.ShowToast -> {
                    Toast.makeText(context, event.message, Toast.LENGTH_SHORT).show()
                }
                is TransactionHistoryViewModel.UiEvent.Success -> {

                }

                is TransactionHistoryViewModel.UiEvent.GoHome -> {
                    onBackClicked.invoke() //TODO Handle This
                }
            }

        }
    }

    Scaffold(
        modifier = modifier
            .background(color = White)
            .fillMaxSize(),
        topBar = {
            WayaAppBar(
                modifier = Modifier.background(color = White),
                title = "Transaction History",
                icon = painterResource(R.drawable.arrow_back)
            ) {
                onBackClicked.invoke() //TODO Handle This
            }
        },
        bottomBar = {
            Row(modifier = Modifier.background(color = White).fillMaxWidth()) {
                Text("Powered by WayaPOS")
            }
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .padding(innerPadding)
                .padding(horizontal = 8.dp)
                .background(White)
                .fillMaxSize(),
            contentAlignment = Alignment.TopCenter
        ) {
            Column {
                Button(
                    modifier = Modifier.height(54.dp),
                    onClick = {
                        showDatePicker = true
                    }
                ) {
                    Text("Filter Transactions by date", fontSize = 16.sp)
                }

                if (viewModel.selectedDate.isNotEmpty()) {
                    Spacer(modifier = Modifier.height(8.dp))
                    Text("Selected Date: ${viewModel.selectedDate}", fontSize = 16.sp)
                    Spacer(modifier = Modifier.height(8.dp))
                }

                when(state) {
                    is TransactionHistoryUiState.Initialized ->  {

                    }
                    is TransactionHistoryUiState.Loading -> {
                        StatusSection(
                            modifier = Modifier.fillMaxSize(),
                            title = state.title,
                            message = state.message
                        )
                    }
                    is TransactionHistoryUiState.AccountTransaction -> {
                        Column {
                            LazyColumn(modifier = Modifier.weight(0.9f)) {
                                items(state.transactions) { transactionItem ->
                                    AccountTransactionListItem (
                                        model = transactionItem,
                                        modifier = Modifier
                                    ) {
                                        onTransactionClicked.invoke(transactionItem)
                                    }
                                }
                            }
                        }
                    }
                    is TransactionHistoryUiState.NoTransaction -> {
                        StatusSection(
                            modifier = Modifier.fillMaxSize(),
                            title = state.message,
                            message = ""
                        )
                    }
                    is TransactionHistoryUiState.StatusWithDualAction -> {
                        StatusScreen(
                            isSuccess = state.isSuccessful,
                            title = state.title,
                            message = state.message,
                            positiveAction = state.positiveAction,
                            negativeAction = state.negativeAction
                        )
                    }
                }
            }
            if (showDatePicker) {
                ScaledDatePicker(
                    initialValue = LocalDate.now(),
                    minValue = LocalDate.of(1999, 1, 1),
                    maxValue = LocalDate.of(2052, 1, 1),
                    onValueChange = {
                        println(it)
                        viewModel.selectedDate = it.toString()
                        viewModel.getSelectedDateTransactionHistory(it.toString())
                        showDatePicker = false
                    },
                    modifier = Modifier,
                )
            }
        }
    }
}