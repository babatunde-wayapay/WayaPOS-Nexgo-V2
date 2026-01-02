package com.nexgo.wayapos.presentation.transactionhistory

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel

import com.nexgo.wayapos.R
import com.nexgo.wayapos.data.remote.model.fundtransfer.accounthistory.TransactionHistoryData
import com.nexgo.wayapos.presentation.components.WayaAppBar
import com.nexgo.wayapos.presentation.eod.section.formatAmount
import com.nexgo.wayapos.presentation.transactionhistory.section.getAccountTransactionDateTime
import com.nexgo.wayapos.ui.theme.WayaOrange
import com.nexgo.wayapos.ui.theme.White


@Composable
fun TransactionHistoryDetailsScreen(
    model: TransactionHistoryData,
    modifier: Modifier = Modifier,
    viewModel: TransactionHistoryViewModel = hiltViewModel(),
    onBackClicked: () -> Unit,
) {
    val context = LocalContext.current



    Scaffold(
        modifier = modifier
            .background(color = White)
            .fillMaxSize(),
        topBar = {
            WayaAppBar(
                modifier = Modifier.background(color = White),
                title = "Transaction Details",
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
            Column(modifier = modifier.fillMaxSize().verticalScroll(rememberScrollState())) {
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "AMOUNT",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onBackground,
                    fontSize = 18.sp,
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "N${formatAmount(model.amount ?: 0.00) }",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onBackground,
                    fontSize = 36.sp,
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(8.dp))
                HorizontalDivider(thickness = 2.dp, modifier = Modifier.fillMaxWidth(), color = WayaOrange)
                Spacer(modifier = Modifier.height(16.dp))
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(IntrinsicSize.Min),
                ) {
                    Text(viewModel.getTransactionType(model.transactionType), textAlign = TextAlign.Start, fontWeight = FontWeight.Bold)
                }

                Spacer(modifier = Modifier.height(24.dp))
                Text(model.transactionNature ?: "", textAlign = TextAlign.Start, fontWeight = FontWeight.Bold)
                Spacer(modifier = Modifier.height(16.dp))

                when(model.transactionType) {
                    "BILLS_PAYMENT" -> {
                        model.billerName?.let {  billerName ->
                            Spacer(modifier = Modifier.height(16.dp))
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(IntrinsicSize.Min),
                            ) {
                                Text("Biller Name:", textAlign = TextAlign.Start)
                                Spacer(modifier = Modifier.weight(1f))
                                Text(billerName, textAlign = TextAlign.End, fontWeight = FontWeight.Bold)
                            }
                            Spacer(modifier = Modifier.height(16.dp))
                        }
                        model.transactionId?.let { id ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(IntrinsicSize.Min),
                            ) {
                                Text("Transaction Id:", textAlign = TextAlign.Start)
                                Spacer(modifier = Modifier.weight(1f))
                                Text(id, textAlign = TextAlign.End, fontWeight = FontWeight.Bold)
                            }
                            Spacer(modifier = Modifier.height(16.dp))

                        }
                        model.reference?.let { reference ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(IntrinsicSize.Min),
                            ) {
                                Text("Reference:", textAlign = TextAlign.Start)
                                Spacer(modifier = Modifier.weight(1f))
                                Text(reference, textAlign = TextAlign.End, fontWeight = FontWeight.Bold)
                            }
                            Spacer(modifier = Modifier.height(16.dp))
                        }
                        model.updatedAt?.let { datetime->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(IntrinsicSize.Min),
                            ) {
                                Text("Date/Time:", textAlign = TextAlign.Start)
                                Spacer(modifier = Modifier.weight(1f))
                                Text(getAccountTransactionDateTime(datetime), textAlign = TextAlign.End, fontWeight = FontWeight.Bold)
                            }
                            Spacer(modifier = Modifier.height(16.dp))
                        }
                    }

                    "INTER_BANK_TRANSFER" -> {
                        model.payerName?.let {  payerName ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(IntrinsicSize.Min),
                            ) {
                                Text("Account Name:", textAlign = TextAlign.Start)
                                Spacer(modifier = Modifier.weight(1f))
                                Text(payerName, textAlign = TextAlign.End, fontWeight = FontWeight.Bold)
                            }
                            Spacer(modifier = Modifier.height(16.dp))
                        }
                        model.fromAccountNumber?.let {  fromAccount ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(IntrinsicSize.Min),
                            ) {
                                Text("From Account:", textAlign = TextAlign.Start)
                                Spacer(modifier = Modifier.weight(1f))
                                Text(fromAccount, textAlign = TextAlign.End, fontWeight = FontWeight.Bold)
                            }
                            Spacer(modifier = Modifier.height(16.dp))
                        }
                        model.toAccountNumber?.let {  toAccount ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(IntrinsicSize.Min),
                            ) {
                                Text("To Account:", textAlign = TextAlign.Start)
                                Spacer(modifier = Modifier.weight(1f))
                                Text(toAccount, textAlign = TextAlign.End, fontWeight = FontWeight.Bold)
                            }
                            Spacer(modifier = Modifier.height(16.dp))
                        }
                        model.narration?.let {  narration ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(IntrinsicSize.Min),
                            ) {
                                Text("Narration:", textAlign = TextAlign.Start)
                                Spacer(modifier = Modifier.weight(1f))
                                Text(narration, textAlign = TextAlign.End, fontWeight = FontWeight.Bold)
                            }
                            Spacer(modifier = Modifier.height(16.dp))
                        }
                        model.status?.let {  status ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(IntrinsicSize.Min),
                            ) {
                                Text("Status:", textAlign = TextAlign.Start)
                                Spacer(modifier = Modifier.weight(1f))
                                Text(status, textAlign = TextAlign.End, fontWeight = FontWeight.Bold)
                            }
                            Spacer(modifier = Modifier.height(16.dp))
                        }
                        model.transactionId?.let { id ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(IntrinsicSize.Min),
                            ) {
                                Text("Transaction Id:", textAlign = TextAlign.Start)
                                Spacer(modifier = Modifier.weight(1f))
                                Text(id, textAlign = TextAlign.End, fontWeight = FontWeight.Bold)
                            }
                            Spacer(modifier = Modifier.height(16.dp))

                        }
                        model.reference?.let { reference ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(IntrinsicSize.Min),
                            ) {
                                Text("Reference:", textAlign = TextAlign.Start)
                                Spacer(modifier = Modifier.weight(1f))
                                Text(reference, textAlign = TextAlign.End, fontWeight = FontWeight.Bold)
                            }
                            Spacer(modifier = Modifier.height(16.dp))
                        }
                        model.updatedAt?.let { datetime->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(IntrinsicSize.Min),
                            ) {
                                Text("Date/Time:", textAlign = TextAlign.Start)
                                Spacer(modifier = Modifier.weight(1f))
                                Text(getAccountTransactionDateTime(datetime), textAlign = TextAlign.End, fontWeight = FontWeight.Bold)
                            }
                            Spacer(modifier = Modifier.height(16.dp))
                        }
                    }

                    "LOCAL_FUNDS_TRANSFER" -> {
                        model.payerName?.let {  payerName ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(IntrinsicSize.Min),
                            ) {
                                Text("Account Name:", textAlign = TextAlign.Start)
                                Spacer(modifier = Modifier.weight(1f))
                                Text(payerName, textAlign = TextAlign.End, fontWeight = FontWeight.Bold)
                            }
                            Spacer(modifier = Modifier.height(16.dp))
                        }
                        model.fromAccountNumber?.let {  fromAccount ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(IntrinsicSize.Min),
                            ) {
                                Text("From Account:", textAlign = TextAlign.Start)
                                Spacer(modifier = Modifier.weight(1f))
                                Text(fromAccount, textAlign = TextAlign.End, fontWeight = FontWeight.Bold)
                            }
                            Spacer(modifier = Modifier.height(16.dp))
                        }
                        model.toAccountNumber?.let {  toAccount ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(IntrinsicSize.Min),
                            ) {
                                Text("To Account:", textAlign = TextAlign.Start)
                                Spacer(modifier = Modifier.weight(1f))
                                Text(toAccount, textAlign = TextAlign.End, fontWeight = FontWeight.Bold)
                            }
                            Spacer(modifier = Modifier.height(16.dp))
                        }
                        model.narration?.let {  narration ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(IntrinsicSize.Min),
                            ) {
                                Text("Narration:", textAlign = TextAlign.Start)
                                Spacer(modifier = Modifier.weight(1f))
                                Text(narration, textAlign = TextAlign.End, fontWeight = FontWeight.Bold)
                            }
                            Spacer(modifier = Modifier.height(16.dp))
                        }
                        model.status?.let {  status ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(IntrinsicSize.Min),
                            ) {
                                Text("Status:", textAlign = TextAlign.Start)
                                Spacer(modifier = Modifier.weight(1f))
                                Text(status, textAlign = TextAlign.End, fontWeight = FontWeight.Bold)
                            }
                            Spacer(modifier = Modifier.height(16.dp))
                        }
                        model.transactionId?.let { id ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(IntrinsicSize.Min),
                            ) {
                                Text("Transaction Id:", textAlign = TextAlign.Start)
                                Spacer(modifier = Modifier.weight(1f))
                                Text(id, textAlign = TextAlign.End, fontWeight = FontWeight.Bold)
                            }
                            Spacer(modifier = Modifier.height(16.dp))

                        }
                        model.reference?.let { reference ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(IntrinsicSize.Min),
                            ) {
                                Text("Reference:", textAlign = TextAlign.Start)
                                Spacer(modifier = Modifier.weight(1f))
                                Text(reference, textAlign = TextAlign.End, fontWeight = FontWeight.Bold)
                            }
                            Spacer(modifier = Modifier.height(16.dp))
                        }
                        model.updatedAt?.let { datetime->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(IntrinsicSize.Min),
                            ) {
                                Text("Date/Time:", textAlign = TextAlign.Start)
                                Spacer(modifier = Modifier.weight(1f))
                                Text(getAccountTransactionDateTime(datetime), textAlign = TextAlign.End, fontWeight = FontWeight.Bold)
                            }
                            Spacer(modifier = Modifier.height(16.dp))
                        }
                    }
                }
            }
        }
    }
}