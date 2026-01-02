package com.nexgo.wayapos.presentation.fundtransfer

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
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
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
import com.nexgo.wayapos.R
import com.nexgo.wayapos.presentation.components.WayaAppBar
import com.nexgo.wayapos.presentation.components.WayaDialog
import com.nexgo.wayapos.presentation.fundtransfer.model.InterBankFundTransferUiState
import com.nexgo.wayapos.presentation.fundtransfer.section.EnterAmountSection
import com.nexgo.wayapos.presentation.screens.StatusScreen
import com.nexgo.wayapos.ui.theme.WayaOrange
import com.nexgo.wayapos.ui.theme.White

import timber.log.Timber

@Composable
fun InterBankFundTransferScreen(
    modifier: Modifier = Modifier,
    viewModel: FundTransferViewModel = hiltViewModel(),
    onBackClicked: () -> Unit,
    onGoHome: () -> Unit
) {

    var accountNumber by remember { mutableStateOf("") } //TODO: To be removed
    var selectedBank by remember { mutableStateOf("") }
    var selectedBankCode by remember { mutableStateOf("") }
    var narration by remember { mutableStateOf("") }
    var showDialog by remember { mutableStateOf(false) }

    val context = LocalContext.current
    val controller = LocalSoftwareKeyboardController.current

    LaunchedEffect(Unit) {
        viewModel.getCommercialBanks()
        viewModel.uiEvents.collect { event ->
            when (event) {
                is FundTransferViewModel.UiEvent.ShowToast -> {
                    Toast.makeText(context, event.message, Toast.LENGTH_SHORT).show()
                }
                is FundTransferViewModel.UiEvent.Success -> {

                }

                is FundTransferViewModel.UiEvent.GoHome -> {
                    onGoHome.invoke()
                }
            }

        }
    }


    val state = viewModel.interBankUiState.value


    viewModel.wayaDialogModel?.let {
        Timber.d("Dialog value: $it")
        WayaDialog (
            model = it,
            onDismissRequest = {
                viewModel.dismissDialog()
            },
            onConfirmation = {

            },
            onBankSelected = { bank ->
                selectedBank = bank.name ?: "Unknown"
                selectedBankCode = bank.code ?: ""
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
                title = "Transfer to Other Banks",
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
                is InterBankFundTransferUiState.Loading -> {
                    Text(
                        result.message,
                        modifier = Modifier
                            .padding(horizontal = 16.dp, vertical = 16.dp)
                            .align(Alignment.Center)
                    )
                }
                is InterBankFundTransferUiState.AccountValidation -> {
                    Column(
                        modifier = modifier
                            .fillMaxSize()
                            .padding(horizontal = 16.dp, vertical = 16.dp)
                            .verticalScroll(rememberScrollState()),
                    ) {
                        OutlinedTextField(
                            modifier = Modifier
                                .fillMaxWidth()
                                .wrapContentSize(),
                            value = accountNumber,
                            onValueChange = { newText ->
                                if (newText.length > 10) return@OutlinedTextField
                                accountNumber = newText
                            },
                            placeholder = {
                                Text("Enter Account Number", fontSize = 20.sp)
                            },
                            maxLines = 1,
                            colors = OutlinedTextFieldDefaults.colors(
                                unfocusedBorderColor = WayaOrange
                            ),
                            textStyle = TextStyle(fontSize = 20.sp),
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number, imeAction = ImeAction.Done),
                            keyboardActions = KeyboardActions(onDone = { controller?.hide() })
                        )
                        Spacer(Modifier.height(24.dp))

                        OutlinedTextField(
                            modifier = Modifier
                                .fillMaxWidth()
                                .wrapContentSize()
                                .clickable() {
                                    Timber.d("Bank TextField Clicked")
                                    viewModel.showBankDialog()
                                },
                            value = selectedBank,
                            onValueChange = { newText ->
                                selectedBank = newText
                            },
                            placeholder = {
                                Text(
                                    "Select Bank",
                                    fontSize = 20.sp,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clickable() {
                                            Timber.d("Placeholder Clicked")
                                            viewModel.showBankDialog()
                                        }
                                )
                            },
                            readOnly = true,
                            maxLines = 1,
                            colors = OutlinedTextFieldDefaults.colors(
                                unfocusedBorderColor = WayaOrange
                            ),
                            textStyle = TextStyle(fontSize = 20.sp),
                            trailingIcon = {
                                IconButton(onClick = {
                                    Timber.d("Icon Clicked")
                                    viewModel.showBankDialog()
                                }) {
                                    Icon(imageVector = Icons.Filled.KeyboardArrowDown,  contentDescription = "Select Bank")
                                }
                            }
                        )

                        Spacer(Modifier.height(24.dp))

                        Row(modifier = Modifier) {
                            Button(
                                modifier = Modifier
                                    .height(54.dp)
                                    .fillMaxWidth()
                                    .padding(horizontal = 24.dp),
                                enabled = accountNumber.isNotEmpty() && selectedBank.isNotEmpty(),
                                onClick = {
                                    viewModel.validateInterBankAccountNumber(accountNumber = accountNumber, bankCode = selectedBankCode)
                                }
                            ) {
                                Text("Validate Account Number", fontSize = 16.sp)
                            }
                        }
                    }
                }

                is InterBankFundTransferUiState.AccountValidated -> {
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

                        Spacer(modifier = Modifier.height(24.dp))

                        EnterAmountSection(
                            viewModel = viewModel,
                            showPhoneNumber = true,
                            onNextButtonClicked = {},
                            onTransferFundClicked = {
                                viewModel.makeInterBankTransferFundRequest(
                                    amount = it.amount,
                                    accountNumber = result.accountNumber,
                                    accountName = result.accountName,
                                    narration = it.narration,
                                    phoneNumber = it.phoneNumber,
                                    bank = selectedBank,
                                    bankCode = selectedBankCode
                                )
                            },
                            onDismissClicked ={},
                        )

                        Spacer(modifier = Modifier.height(24.dp))
                    }
                }
                is InterBankFundTransferUiState.StatusWithDualAction -> {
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