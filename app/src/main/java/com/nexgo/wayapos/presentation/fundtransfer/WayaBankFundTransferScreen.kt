package com.nexgo.wayapos.presentation.fundtransfer

import android.widget.Toast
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
import androidx.compose.foundation.layout.wrapContentSize
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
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
import com.nexgo.wayapos.presentation.fundtransfer.model.WayaFundTransferUiState
import com.nexgo.wayapos.presentation.fundtransfer.section.EnterAmountSection
import com.nexgo.wayapos.presentation.screens.StatusScreen
import com.nexgo.wayapos.ui.theme.WayaOrange
import com.nexgo.wayapos.ui.theme.White

@Composable
fun WayaBankFundTransferScreen(
    modifier: Modifier = Modifier,
    viewModel: FundTransferViewModel = hiltViewModel(),
    onBackClicked: () -> Unit,
    onGoHome: () -> Unit
) {
    var accountNumber by remember { mutableStateOf("") } //TODO: To be removed
    var amount by remember { mutableStateOf("") }
    var narration by remember { mutableStateOf("") }

    val context = LocalContext.current
    val controller = LocalSoftwareKeyboardController.current

    val wayaFundTransferUiState = viewModel.wayaBankUiState.value


    LaunchedEffect(Unit) {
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

    Scaffold(
        modifier = modifier
            .background(color = White)
            .fillMaxSize(),
        topBar = {
            WayaAppBar(
                modifier = Modifier.background(color = White),
                title = "Transfer to Waya Bank ",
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
            when(val result = wayaFundTransferUiState) {
                is WayaFundTransferUiState.Loading -> {
                    Text(
                        wayaFundTransferUiState.message,
                        modifier = Modifier
                            .padding(horizontal = 16.dp, vertical = 16.dp)
                            .align(Alignment.Center)
                    )
                }

                is WayaFundTransferUiState.AccountValidation -> {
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
                        Row(modifier = Modifier) {
                            Button(
                                modifier = Modifier
                                    .height(54.dp)
                                    .fillMaxWidth()
                                    .padding(horizontal = 24.dp),
                                enabled = accountNumber.isNotEmpty() && accountNumber.length == 10,
                                onClick = {
                                    viewModel.validateWayaBankAccountNumber(accountNumber)
                                }
                            ) {
                                Text("Validate Account Number", fontSize = 16.sp)
                            }
                        }
                    }
                }
                is WayaFundTransferUiState.AccountValidated -> {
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
                            Text("Account Type:", textAlign = TextAlign.Start)
                            Spacer(modifier = Modifier.weight(1f))
                            Text(result.accountType, textAlign = TextAlign.End, fontWeight = FontWeight.Bold)
                        }

                        Spacer(modifier = Modifier.height(24.dp))

                        EnterAmountSection(
                            viewModel = viewModel,
                            onNextButtonClicked = {},
                            onTransferFundClicked = {
                                viewModel.makeWayaBankTransferFundRequest(
                                    amount = it.amount,
                                    accountName = result.accountName,
                                    accountNumber = result.accountNumber,
                                    narration = it.narration
                                )
                            },
                            onDismissClicked ={},
                        )

                        Spacer(modifier = Modifier.height(24.dp))
                    }
                }

                is WayaFundTransferUiState.StatusWithDualAction -> {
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