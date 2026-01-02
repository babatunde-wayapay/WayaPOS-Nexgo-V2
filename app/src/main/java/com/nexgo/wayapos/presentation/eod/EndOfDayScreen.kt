package com.nexgo.wayapos.presentation.eod

import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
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
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel

import com.nexgo.wayapos.presentation.login.StatusSection
import com.nexgo.wayapos.R
import com.nexgo.wayapos.data.local.entity.GenericTransaction
import com.nexgo.wayapos.presentation.components.WayaAppBar
import com.nexgo.wayapos.presentation.eod.model.EndOfDayUiState
import com.nexgo.wayapos.presentation.eod.section.TransactionListItem
import com.nexgo.wayapos.ui.theme.White


@Composable
fun EndOfDayScreen(
    modifier: Modifier = Modifier,
    viewModel: EodViewModel = hiltViewModel(),
    onTransactionClicked:(GenericTransaction) -> Unit,
    onBackClicked: () -> Unit
) {
    val context = LocalContext.current

    LaunchedEffect(Unit) {
        viewModel.showEndOfDayTransactions()
        viewModel.uiEvents.collect { event ->
            when (event) {
                is EodViewModel.UiEvent.ShowToast -> {
                    Toast.makeText(context, event.message, Toast.LENGTH_SHORT).show()
                }
            }
        }

    }
    val uiState = viewModel.endOfDayUiState.value

    Scaffold(
        modifier = modifier
            .background(color = White)
            .fillMaxSize(),
        topBar = {
            WayaAppBar(
                modifier = Modifier.background(color = White),
                title = "End Of Day",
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
            when(uiState) {
                is EndOfDayUiState.Loading -> {
                    StatusSection(
                        modifier = Modifier.fillMaxSize(),
                        title = "Fetching Transactions",
                        message = "Please Wait"
                    )
                }
                is EndOfDayUiState.Success -> {
                    Column {
                        LazyColumn(modifier = Modifier.weight(0.9f)) {
                            items(uiState.transactions) { transactionItem ->
                                TransactionListItem(
                                    model = transactionItem,
                                    modifier = Modifier
                                ) {
                                    onTransactionClicked.invoke(transactionItem.genericTransaction)
                                }
                            }
                        }
                        Button(
                            modifier = Modifier.weight(0.1f).height(48.dp),
                            onClick = {
                                viewModel.printEndOfDayReceipt()
                            }
                        ) {
                            Text("Print End Of Day", fontSize = 16.sp)
                        }
                    }
                }

                is EndOfDayUiState.NoTransactions -> {
                    StatusSection(
                        modifier = Modifier.fillMaxSize(),
                        title = "No Transactions has been performed Today",
                        message = ""
                    )
                }
            }
        }
    }
}