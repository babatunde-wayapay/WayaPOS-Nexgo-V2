package com.nexgo.wayapos.presentation.eod

import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import com.nexgo.wayapos.R
import com.nexgo.wayapos.presentation.components.WayaAppBar
import com.nexgo.wayapos.presentation.eod.model.EodTransactionDetailsUiState
import com.nexgo.wayapos.presentation.eod.section.BillsPaymentDetailsSection
import com.nexgo.wayapos.presentation.eod.section.CardTransactionDetailsSection
import com.nexgo.wayapos.presentation.eod.section.FundTransferDetailsSection
import com.nexgo.wayapos.data.local.entity.GenericTransaction
import com.nexgo.wayapos.ui.theme.White

@Composable
fun EodTransactionDetailsScreenUi(
    showPrintReceiptButton: Boolean,
    paymentChannelType: String,
    transaction: GenericTransaction,
    modifier: Modifier = Modifier,
    viewModel: EodViewModel = hiltViewModel(),
    onBackClicked: () -> Unit
){
    val context = LocalContext.current

    LaunchedEffect(Unit) {
        viewModel.showTransactionDetails(transaction)
        viewModel.uiEvents.collect { event ->
            when (event) {
                is EodViewModel.UiEvent.ShowToast -> {
                    Toast.makeText(context, event.message, Toast.LENGTH_SHORT).show()
                }
            }
        }
    }

    val uiState = viewModel.eodTransactionDetailsUiState.value

    Scaffold(
        modifier = modifier
            .background(color = White)
            .fillMaxSize(),
        topBar = {
            WayaAppBar(
                modifier = Modifier.background(color = White),
                title = viewModel.getTransactionTypeTitle(transaction),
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
                is EodTransactionDetailsUiState.Init -> {}
                is EodTransactionDetailsUiState.CardTransaction ->  {
                    CardTransactionDetailsSection(
                        showReprintButton = showPrintReceiptButton,
                        modifier = Modifier,
                        cardTransactionDetails = uiState.cardTransactionDetails
                    ) {
                        viewModel.reprintTransaction(transaction)
                    }
                }
                is EodTransactionDetailsUiState.FundTransfer -> {
                    FundTransferDetailsSection(
                        showReprintButton = showPrintReceiptButton,
                        modifier = Modifier,
                        fundTransferDetails = uiState.fundTransferDetails
                    ) {
                        viewModel.reprintTransaction(transaction)
                    }
                }
                is EodTransactionDetailsUiState.BillsPayment -> {
                    BillsPaymentDetailsSection(
                        showReprintButton = showPrintReceiptButton,
                        modifier = Modifier,
                        airtimeDetails = uiState.airtimeDetails,
                        dataBillDetails = uiState.dataBillDetails,
                        cableTvDetails = uiState.cableTvDetails,
                        electricityDetails = uiState.electricityDetails,
                        bettingDetails = uiState.bettingDetails,
                        epinDetails = uiState.epinDetails
                    ) {
                        viewModel.reprintTransaction(transaction)
                    }

                }
            }

        }
    }
}
