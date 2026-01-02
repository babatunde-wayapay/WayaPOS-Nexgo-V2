package com.nexgo.wayapos.presentation.cardtransaction

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import com.nexgo.wayapos.R
import com.nexgo.wayapos.presentation.cardtransaction.model.CardTransactionNavigationEvent
import com.nexgo.wayapos.presentation.cardtransaction.model.CardTransactionUiState
import com.nexgo.wayapos.presentation.cardtransaction.section.EnterPinScreen
import com.nexgo.wayapos.presentation.cardtransaction.section.amounttextfield.rememberCurrencyVisualTransformation
import com.nexgo.wayapos.presentation.components.WayaAppBar
import com.nexgo.wayapos.presentation.screens.StatusScreen
import com.nexgo.wayapos.ui.theme.WayaOrange
import com.nexgo.wayapos.ui.theme.White

import timber.log.Timber

@Composable
fun CardTransactionScreenUi(
    transactionType: String,
    modifier: Modifier = Modifier,
    viewModel: CardTransactionViewModel = hiltViewModel(),
    onBackClicked: () -> Unit,
) {
    val uiState = viewModel.uiState.value
    val pinEnteredLengthState by viewModel.pinLengthState.collectAsState()

    LaunchedEffect(Unit) {
        viewModel.initializeTransaction()
        viewModel.navigationEvents.collect { event ->
            when (event) {
                is CardTransactionNavigationEvent.GoHome -> onBackClicked.invoke()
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
                title = transactionType,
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
    ) {innerPadding ->
        Column(
            modifier = Modifier
                .padding(innerPadding)
                .fillMaxSize()
                .background(color = White),
            verticalArrangement = Arrangement.Top,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {

            when(uiState) {
                is CardTransactionUiState.OnEnterAmount -> {
                    EnterAmountSection(
                        viewModel,
                        onNextButtonClicked = {

                        },

                        onDismissClicked = {

                        }
                    )
                }

                is CardTransactionUiState.RequestCard -> {
                    RequestCardSection(viewModel)
                }
                is CardTransactionUiState.Status -> {
                    StatusSection(modifier = Modifier,uiState.title, uiState.message)
                }
                is CardTransactionUiState.RequestPin -> {
                    EnterPinScreen(
                        pinEnteredLength = pinEnteredLengthState,
                        trialsLeft = uiState.trialsLeft,
                        isOnlinePin = uiState.isOnlinePin
                    )
                }
                is CardTransactionUiState.Loading -> {
                    StatusSection(modifier = Modifier.fillMaxSize(),uiState.title, uiState.message)
                }
                is CardTransactionUiState.StatusWithSingleAction -> {
                    StatusScreen(
                        isSuccess = uiState.isSuccessful,
                        title = uiState.title,
                        message = uiState.message,
                        positiveAction = uiState.positiveAction
                    )
                }
                is CardTransactionUiState.StatusWithDualAction -> {
                    StatusScreen(
                        isSuccess = uiState.isSuccessful,
                        title = uiState.title,
                        message = uiState.message,
                        positiveAction = uiState.positiveAction,
                        negativeAction = uiState.negativeAction
                    )
                }
                else -> {

                }
            }
        }
    }
}


@Composable
fun EnterAmountSection(
    viewModel: CardTransactionViewModel,
    onNextButtonClicked: () -> Unit,
    onDismissClicked: () -> Unit
) {
    val controller = LocalSoftwareKeyboardController.current
    var value by remember { mutableStateOf("") }
    val currencyVisualTransformation = rememberCurrencyVisualTransformation(currency = "NGN")

    Box {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = "How much would you like to Withdraw"
            )
            Spacer(modifier = Modifier.height(8.dp))
            OutlinedTextField(
                label = { Text(text = "Enter Amount", fontSize = 14.sp,
                ) },
                value = value,
                leadingIcon = {
                    Text(
                        text = "₦",
                        fontSize = 30.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                },
                onValueChange = { newValue ->
                    // Filter input to allow only digits and single dot
                    val filtered = newValue.filter { it.isDigit() || it == '.' }

                    // Handle multiple dots - keep only the first one
                    val dotCount = filtered.count { it == '.' }
                    val processed = if (dotCount > 1) {
                        val firstDotIndex = filtered.indexOf('.')
                        filtered.substring(0, firstDotIndex + 1) +
                                filtered.substring(firstDotIndex + 1).replace(".", "")
                    } else {
                        filtered
                    }

                    // Handle dot at the start
                    val finalValue = if (processed == ".") {
                        "0."
                    } else if (processed.startsWith(".")) {
                        "0$processed"
                    } else {
                        processed
                    }

                    // Limit decimal places to 2
                    val parts = finalValue.split(".")
                    val result = if (parts.size > 1 && parts[1].length > 2) {
                        "${parts[0]}.${parts[1].take(2)}"
                    } else {
                        finalValue
                    }

                    // Remove leading zeros from integer part (except if followed by decimal or is just "0")
                    val cleanedResult = if (result.contains(".")) {
                        val splitParts = result.split(".")
                        val intPart = splitParts[0].trimStart('0').ifEmpty { "0" }
                        "$intPart.${splitParts[1]}"
                    } else {
                        result.trimStart('0').ifEmpty { "0" }
                    }
                    value = cleanedResult
                    Timber.d("Amount: ${value}")
                },
                textStyle = TextStyle(fontSize = 30.sp),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number, imeAction = ImeAction.Done),
                keyboardActions = KeyboardActions(onDone = {
                    controller?.hide()
                }),

                visualTransformation = currencyVisualTransformation,
                colors = OutlinedTextFieldDefaults.colors(
                    unfocusedBorderColor = WayaOrange
                )
            )

            Spacer(Modifier.height(24.dp))
            Row(modifier = Modifier) {
                Button(
                    modifier = Modifier.height(54.dp),
                    enabled = viewModel.isWithinRange(value),
                    onClick = {
                        viewModel.startTransaction(amount = value)
                    }
                ) {
                    Text("Start Transaction", fontSize = 16.sp)
                }
            }
        }


    }
}

@Composable
fun RequestCardSection(viewModel: CardTransactionViewModel) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(text = "Amount", style = MaterialTheme.typography.titleSmall)
        Spacer(modifier = Modifier.height(8.dp))
        Text(text = "₦ ${ viewModel.formattedTransactionAmount }", style = MaterialTheme.typography.titleMedium, fontSize = 24.sp)
        Spacer(modifier = Modifier.height(16.dp))
        Text(text = "Please insert your card")
        Spacer(modifier = Modifier.height(8.dp))
        CircularProgressIndicator()
    }
}

@Composable
fun StatusSection(modifier: Modifier, title: String, message: String) {
    Column(modifier = modifier, verticalArrangement = Arrangement.Center, horizontalAlignment = Alignment.CenterHorizontally) {
        Text(text = title, fontSize = 20.sp)
        Spacer(modifier = Modifier.height(8.dp))
        Text(text = message)
    }
}