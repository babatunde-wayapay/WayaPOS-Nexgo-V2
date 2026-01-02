package com.nexgo.wayapos.presentation.eod

import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import com.nexgo.wayapos.R
import com.nexgo.wayapos.presentation.components.WayaAppBar
import com.nexgo.wayapos.presentation.eod.model.ReprintUiState
import com.nexgo.wayapos.presentation.eod.section.TransactionListItem
import com.nexgo.wayapos.presentation.login.StatusSection
import com.nexgo.wayapos.data.local.entity.GenericTransaction
import com.nexgo.wayapos.ui.theme.White

@Composable
fun ReprintScreen(
    modifier: Modifier = Modifier,
    viewModel: EodViewModel = hiltViewModel(),
    onTransactionClicked:(GenericTransaction) -> Unit,
    onBackClicked: () -> Unit
) {

    val context = LocalContext.current

    LaunchedEffect(Unit) {
        viewModel.showPOSTransactions()
        viewModel.uiEvents.collect { event ->
            when (event) {
                is EodViewModel.UiEvent.ShowToast -> {
                    Toast.makeText(context, event.message, Toast.LENGTH_SHORT).show()
                }
            }
        }
    }

    val uiState = viewModel.reprintUiState.value

    Scaffold(
        modifier = modifier
            .background(color = White)
            .fillMaxSize(),
        topBar = {
            WayaAppBar(
                modifier = Modifier.background(color = White),
                title = "Reprint",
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
                .background(White)
                .fillMaxSize(),
            contentAlignment = Alignment.TopCenter
        ) {
            when(uiState) {
                is ReprintUiState.Loading -> {
                    StatusSection(
                        modifier = Modifier.fillMaxSize(),
                        title = "Fetching Transactions",
                        message = "Please Wait"
                    )
                }
                is ReprintUiState.Success -> {
                    LazyColumn {
                        items(uiState.transactions) { transactionItem ->
                            TransactionListItem(
                                model = transactionItem,
                                modifier = Modifier
                            ) {
                                onTransactionClicked.invoke(transactionItem.genericTransaction)
                            }
                        }
                    }
                }

                is ReprintUiState.NoTransactions -> {
                    StatusSection(
                        modifier = Modifier.fillMaxSize(),
                        title = "No Transactions has been performed on the POS",
                        message = ""
                    )
                }
            }
        }
    }
}

