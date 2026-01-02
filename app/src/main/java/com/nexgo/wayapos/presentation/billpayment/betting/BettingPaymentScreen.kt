package com.nexgo.wayapos.presentation.billpayment.betting

import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.wrapContentSize
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import com.nexgo.wayapos.presentation.screens.StatusScreen
import com.nexgo.wayapos.presentation.billpayment.section.BettingPaymentEnterAmountSection
import com.nexgo.wayapos.R
import com.nexgo.wayapos.presentation.components.WayaAppBar
import com.nexgo.wayapos.presentation.components.WayaDialog
import com.nexgo.wayapos.presentation.eod.section.formatAmount
import com.nexgo.wayapos.ui.theme.WayaOrange
import com.nexgo.wayapos.ui.theme.White

import timber.log.Timber


@Composable
fun BettingPaymentScreen(
    modifier: Modifier = Modifier,
    viewModel: BettingPaymentViewModel = hiltViewModel(),
    onBackClicked: () -> Unit,
    onGoHome: () -> Unit
) {


    val state = viewModel.bettingPaymentUiState.value

    val context = LocalContext.current
    val controller = LocalSoftwareKeyboardController.current

    LaunchedEffect(Unit) {
        viewModel.getBettingProviders()
        viewModel.uiEvents.collect { event ->
            when (event) {
                is BettingPaymentViewModel.UiEvent.ShowToast -> {
                    Toast.makeText(context, event.message, Toast.LENGTH_SHORT).show()
                }
                is BettingPaymentViewModel.UiEvent.Success -> {

                }

                is BettingPaymentViewModel.UiEvent.GoHome -> {
                    onGoHome.invoke()
                }
            }

        }
    }

    viewModel.wayaDialogModel?.let {
        Timber.d("Dialog value: $it")
        WayaDialog (
            model = it,
            onDismissRequest = {
                viewModel.dismissDialog()
            },
            onBettingProviderSelected = {
                viewModel.selectedBettingProvider = it.name ?: ""
                viewModel.selectedBettingServiceType = it.serviceType ?: ""
                viewModel.dismissDialog()
            }
        )
    }


    Scaffold(
        modifier = modifier
            .background(color = White)
            .fillMaxSize(),
        topBar = {
            WayaAppBar(
                modifier = Modifier.background(color = White),
                title = "Betting",
                icon = painterResource(R.drawable.arrow_back)
            ) {
                onBackClicked.invoke() //TODO Handle This
            }
        },
        bottomBar = {
            Row(modifier = Modifier
                .background(color = White)
                .fillMaxWidth()) {
                Text("Powered by WayaPOS")
            }
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {

            when(val result = state) {
                is BettingPaymentUiState.Loading -> {
                    Text(
                        result.message,
                        modifier = Modifier
                            .padding(horizontal = 16.dp, vertical = 16.dp)
                            .align(Alignment.Center)
                    )
                }

                is BettingPaymentUiState.Initialized -> {
                    Column(
                        modifier = modifier
                            .fillMaxSize()
                            .padding(horizontal = 16.dp, vertical = 16.dp)
                            .verticalScroll(rememberScrollState()),
                    ) {
                        OutlinedTextField(
                            modifier = Modifier
                                .fillMaxWidth()
                                .wrapContentSize()
                                .clickable() {},
                            value = viewModel.selectedBettingProvider,
                            onValueChange = { newText ->
                                viewModel.selectedBettingProvider = newText
                            },
                            placeholder = {
                                Text(
                                    "Select Betting Provider",
                                    fontSize = 18.sp,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clickable() {
                                            Timber.d("Placeholder Clicked")
                                            viewModel.showBettingProvidersDialog()
                                        }
                                )
                            },
                            readOnly = true,
                            maxLines = 1,
                            colors = OutlinedTextFieldDefaults.colors(
                                unfocusedBorderColor = WayaOrange
                            ),
                            textStyle = TextStyle(fontSize = 18.sp),
                            trailingIcon = {
                                IconButton(onClick = {
                                    Timber.d("Icon Clicked")
                                    viewModel.showBettingProvidersDialog()

                                }) {
                                    Icon(imageVector = Icons.Filled.KeyboardArrowDown, contentDescription = "Select Bank")
                                }
                            }
                        )

                        Spacer(Modifier.height(24.dp))

                        if (viewModel.selectedBettingProvider.isNotEmpty()) {
                            OutlinedTextField(
                                modifier = Modifier
                                    .fillMaxWidth(),
                                value = viewModel.bettingAccountNumber,
                                onValueChange = { newText ->
                                    viewModel.bettingAccountNumber = newText
                                },
                                placeholder = {
                                    Text("Enter User ID/Account Number", fontSize = 18.sp)
                                },
                                maxLines = 1,
                                colors = OutlinedTextFieldDefaults.colors(
                                    unfocusedBorderColor = WayaOrange
                                ),
                                textStyle = TextStyle(fontSize = 18.sp),
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone, imeAction = ImeAction.Done),
                                keyboardActions = KeyboardActions(onDone = { controller?.hide() })
                            )


                            Spacer(Modifier.height(16.dp))


                            Row(modifier = Modifier) {
                                Button(
                                    modifier = Modifier.height(54.dp).fillMaxWidth().padding(horizontal = 24.dp),
                                    enabled = viewModel.selectedBettingProvider.isNotEmpty() && viewModel.bettingAccountNumber.isNotEmpty(),
                                    onClick = {
                                        viewModel.validateBettingAccountNumber()
                                    }
                                ) {
                                    Text("Validate", fontSize = 16.sp)
                                }
                            }
                        }
                    }
                }
                is BettingPaymentUiState.AccountValidated -> {
                    Column(
                        modifier = modifier
                            .fillMaxSize()
                            .padding(horizontal = 16.dp, vertical = 16.dp)
                            .verticalScroll(rememberScrollState()),
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(IntrinsicSize.Min),
                        ) {
                            Text("Account Name:", textAlign = TextAlign.Start)
                            Spacer(modifier = Modifier.weight(1f))
                            Text(result.accountName, textAlign = TextAlign.End, fontWeight = FontWeight.Bold)
                        }
                        Spacer(modifier = Modifier.height(16.dp))
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(IntrinsicSize.Min),
                        ) {
                            Text("Account Number:", textAlign = TextAlign.Start)
                            Spacer(modifier = Modifier.weight(1f))
                            Text(result.bettingAccountNumber, textAlign = TextAlign.End, fontWeight = FontWeight.Bold)
                        }
                        Spacer(modifier = Modifier.height(16.dp))
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(IntrinsicSize.Min),
                        ) {
                            Text("Provider:", textAlign = TextAlign.Start)
                            Spacer(modifier = Modifier.weight(1f))
                            Text(viewModel.selectedBettingProvider, textAlign = TextAlign.End, fontWeight = FontWeight.Bold)
                        }

                        Spacer(modifier = Modifier.height(24.dp))

                        BettingPaymentEnterAmountSection(
                            viewModel = viewModel,
                            showPhoneNumber = false,
                            otherDetailsValid = viewModel.selectedBettingProvider.isNotEmpty() && viewModel.bettingAccountNumber.isNotEmpty(),
                            onConfirmDetailsClicked = {
                                viewModel.confirmPaymentsDetails(
                                    bettingProvider = viewModel.selectedBettingProvider,
                                    accountNumber = viewModel.bettingAccountNumber,
                                    accountName = result.accountName,
                                    customerEmail = it.narration,
                                    amount = it.amount
                                )
                            }

                        )

                        Spacer(modifier = Modifier.height(24.dp))
                    }
                }

                is BettingPaymentUiState.ConfirmPaymentDetails ->  {
                    Column(
                        modifier = modifier
                            .fillMaxSize()
                            .padding(horizontal = 16.dp, vertical = 16.dp)
                            .verticalScroll(rememberScrollState()),
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(IntrinsicSize.Min),
                        ) {
                            Text("Account Name:", textAlign = TextAlign.Start)
                            Spacer(modifier = Modifier.weight(1f))
                            Text(result.accountName, textAlign = TextAlign.End, fontWeight = FontWeight.Bold)
                        }
                        Spacer(modifier = Modifier.height(16.dp))
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(IntrinsicSize.Min),
                        ) {
                            Text("Account Number:", textAlign = TextAlign.Start)
                            Spacer(modifier = Modifier.weight(1f))
                            Text(result.accountNumber, textAlign = TextAlign.End, fontWeight = FontWeight.Bold)
                        }
                        Spacer(modifier = Modifier.height(16.dp))
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(IntrinsicSize.Min),
                        ) {
                            Text("Provider:", textAlign = TextAlign.Start)
                            Spacer(modifier = Modifier.weight(1f))
                            Text(result.bettingProvider, textAlign = TextAlign.End, fontWeight = FontWeight.Bold)
                        }

                        Spacer(modifier = Modifier.height(16.dp))

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(IntrinsicSize.Min),
                        ) {
                            Text("Amount:", textAlign = TextAlign.Start)
                            Spacer(modifier = Modifier.weight(1f))
                            Text("N${formatAmount(result.amount.toDouble())}", textAlign = TextAlign.End, fontWeight = FontWeight.Bold)
                        }

                        Spacer(modifier = Modifier.height(16.dp))


                        Row(modifier = Modifier) {
                            Button(
                                modifier = Modifier.height(54.dp).fillMaxWidth().padding(horizontal = 24.dp),
                                onClick = {
                                    viewModel.makeBettingPayment()
                                }
                            ) {
                                Text("Make Payment", fontSize = 16.sp)
                            }
                        }
                    }
                }
                is BettingPaymentUiState.StatusWithDualAction -> {
                    StatusScreen(
                        isSuccess = result.isSuccessful,
                        title = result.title,
                        message = result.message,
                        positiveAction = result.positiveAction,
                        negativeAction = result.negativeAction
                    )
                }

            }

        }
    }




}