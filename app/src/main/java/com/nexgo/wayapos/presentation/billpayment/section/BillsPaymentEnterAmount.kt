package com.nexgo.wayapos.presentation.billpayment.section

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.wrapContentSize
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.nexgo.wayapos.presentation.billpayment.electricity.ElectricityPaymentViewModel
import com.nexgo.wayapos.presentation.cardtransaction.section.amounttextfield.rememberCurrencyVisualTransformation
import com.nexgo.wayapos.presentation.fundtransfer.model.AmountNarration
import com.nexgo.wayapos.presentation.billpayment.airtime.AirtimePaymentViewModel
import com.nexgo.wayapos.presentation.billpayment.betting.BettingPaymentViewModel
import com.nexgo.wayapos.ui.theme.WayaOrange

import timber.log.Timber

@Composable
fun BillPaymentEnterAmountSection(
    viewModel: AirtimePaymentViewModel,
    otherDetailsValid: Boolean,
    showPhoneNumber: Boolean = false,
    onNextButtonClicked: (() -> Unit)? = null,
    onConfirmDetailsClicked:(AmountNarration) -> Unit,
    onDismissClicked: (() -> Unit)? = null
) {
    val controller = LocalSoftwareKeyboardController.current
    var amount by rememberSaveable { mutableStateOf("") }
    var narration by rememberSaveable { mutableStateOf("") }
    var phoneNumber by rememberSaveable { mutableStateOf("") }
    val currencyVisualTransformation = rememberCurrencyVisualTransformation(currency = "NGN")

    Box {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = "How much Airtime you like to Purchase?"
            )
            Spacer(modifier = Modifier.height(8.dp))
            OutlinedTextField(
                label = { Text(text = "Enter Amount", fontSize = 14.sp,
                ) },
                value = amount,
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
                    amount = cleanedResult
                    Timber.d("Amount: ${amount}")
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

            Spacer(Modifier.height(16.dp))


            OutlinedTextField(
                modifier = Modifier
                    .fillMaxWidth()
                    .wrapContentSize(),
                value = narration,
                onValueChange = { newText ->
                    narration = newText
                },
                placeholder = {
                    Text("Enter Customer Name", fontSize = 18.sp)
                },
                maxLines = 1,
                colors = OutlinedTextFieldDefaults.colors(
                    unfocusedBorderColor = WayaOrange
                ),
                textStyle = TextStyle(fontSize = 18.sp),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Text, imeAction = ImeAction.Done),
                keyboardActions = KeyboardActions(onDone = { controller?.hide() })
            )

            if (showPhoneNumber) {
                Spacer(Modifier.height(16.dp))
                OutlinedTextField(
                    modifier = Modifier
                        .fillMaxWidth()
                        .wrapContentSize(),
                    value = phoneNumber,
                    onValueChange = { newText ->
                        if (phoneNumber.length >= 11) return@OutlinedTextField
                        phoneNumber = newText
                    },
                    placeholder = {
                        Text("Receiver Phone Number", fontSize = 20.sp)
                    },
                    maxLines = 1,
                    colors = OutlinedTextFieldDefaults.colors(
                        unfocusedBorderColor = WayaOrange
                    ),
                    textStyle = TextStyle(fontSize = 20.sp),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number, imeAction = ImeAction.Done),
                    keyboardActions = KeyboardActions(onDone = { controller?.hide() })
                )
            }

            Spacer(Modifier.height(24.dp))

            Row(modifier = Modifier) {
                Button(
                    modifier = Modifier.height(54.dp),
                    enabled = viewModel.isWithinRange(amount)
                            && otherDetailsValid && narration.isNotEmpty() && (if (showPhoneNumber) phoneNumber.isNotBlank()
                            && phoneNumber.length == 11 else phoneNumber.isBlank()),
                    onClick = {
                        onConfirmDetailsClicked.invoke(
                            AmountNarration(
                                amount = amount,
                                narration = narration,
                                phoneNumber = phoneNumber
                            )
                        )
                    }
                ) {
                    Text("Confirm Purchase", fontSize = 16.sp)
                }
            }
        }
    }
}

@Composable
fun ElectricityPaymentEnterAmountSection(
    viewModel: ElectricityPaymentViewModel,
    otherDetailsValid: Boolean,
    showPhoneNumber: Boolean = false,
    onNextButtonClicked: (() -> Unit)? = null,
    onConfirmDetailsClicked:(AmountNarration) -> Unit,
    onDismissClicked: (() -> Unit)? = null
) {
    val controller = LocalSoftwareKeyboardController.current
    var amount by rememberSaveable { mutableStateOf("") }
    var narration by rememberSaveable { mutableStateOf("") }
    var phoneNumber by rememberSaveable { mutableStateOf("") }
    val currencyVisualTransformation = rememberCurrencyVisualTransformation(currency = "NGN")

    Box {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = "How much Electricity you like to Purchase?"
            )
            Spacer(modifier = Modifier.height(8.dp))
            OutlinedTextField(
                label = { Text(text = "Enter Amount", fontSize = 14.sp,
                ) },
                value = amount,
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
                    amount = cleanedResult
                    Timber.d("Amount: ${amount}")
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

            Spacer(Modifier.height(16.dp))


            OutlinedTextField(
                modifier = Modifier
                    .fillMaxWidth()
                    .wrapContentSize(),
                value = narration,
                onValueChange = { newText ->
                    narration = newText
                },
                placeholder = {
                    Text("Enter Customer Email", fontSize = 18.sp)
                },
                maxLines = 1,
                colors = OutlinedTextFieldDefaults.colors(
                    unfocusedBorderColor = WayaOrange
                ),
                textStyle = TextStyle(fontSize = 18.sp),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email, imeAction = ImeAction.Done),
                keyboardActions = KeyboardActions(onDone = { controller?.hide() })
            )

            if (showPhoneNumber) {
                Spacer(Modifier.height(16.dp))
                OutlinedTextField(
                    modifier = Modifier
                        .fillMaxWidth()
                        .wrapContentSize(),
                    value = phoneNumber,
                    onValueChange = { newText ->
                        if (phoneNumber.length >= 11) return@OutlinedTextField
                        phoneNumber = newText
                    },
                    placeholder = {
                        Text("Receiver Phone Number", fontSize = 20.sp)
                    },
                    maxLines = 1,
                    colors = OutlinedTextFieldDefaults.colors(
                        unfocusedBorderColor = WayaOrange
                    ),
                    textStyle = TextStyle(fontSize = 20.sp),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number, imeAction = ImeAction.Done),
                    keyboardActions = KeyboardActions(onDone = { controller?.hide() })
                )
            }

            Spacer(Modifier.height(24.dp))

            Row(modifier = Modifier) {
                Button(
                    modifier = Modifier.height(54.dp),
                    enabled = viewModel.isWithinRange(amount)
                            && otherDetailsValid && narration.isNotEmpty() && (if (showPhoneNumber) phoneNumber.isNotBlank()
                            && phoneNumber.length == 11 else phoneNumber.isBlank()),
                    onClick = {
                        onConfirmDetailsClicked.invoke(
                            AmountNarration(
                                amount = amount,
                                narration = narration,
                                phoneNumber = phoneNumber
                            )
                        )
                    }
                ) {
                    Text("Confirm Purchase", fontSize = 16.sp)
                }
            }
        }
    }
}

@Composable
fun BettingPaymentEnterAmountSection(
    viewModel: BettingPaymentViewModel,
    otherDetailsValid: Boolean,
    showPhoneNumber: Boolean = false,
    onNextButtonClicked: (() -> Unit)? = null,
    onConfirmDetailsClicked:(AmountNarration) -> Unit,
    onDismissClicked: (() -> Unit)? = null
) {
    val controller = LocalSoftwareKeyboardController.current
    var amount by rememberSaveable { mutableStateOf("") }
    var narration by rememberSaveable { mutableStateOf("") }
    var phoneNumber by rememberSaveable { mutableStateOf("") }
    val currencyVisualTransformation = rememberCurrencyVisualTransformation(currency = "NGN")

    Box {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = "How much do you want  to fund your account?"
            )
            Spacer(modifier = Modifier.height(8.dp))
            OutlinedTextField(
                label = { Text(text = "Enter Amount", fontSize = 14.sp,
                ) },
                value = amount,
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
                    amount = cleanedResult
                    Timber.d("Amount: ${amount}")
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

            Spacer(Modifier.height(16.dp))


            OutlinedTextField(
                modifier = Modifier
                    .fillMaxWidth()
                    .wrapContentSize(),
                value = narration,
                onValueChange = { newText ->
                    narration = newText
                },
                placeholder = {
                    Text("Enter Customer Email", fontSize = 18.sp)
                },
                maxLines = 1,
                colors = OutlinedTextFieldDefaults.colors(
                    unfocusedBorderColor = WayaOrange
                ),
                textStyle = TextStyle(fontSize = 18.sp),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email, imeAction = ImeAction.Done),
                keyboardActions = KeyboardActions(onDone = { controller?.hide() })
            )

            if (showPhoneNumber) {
                Spacer(Modifier.height(16.dp))
                OutlinedTextField(
                    modifier = Modifier
                        .fillMaxWidth()
                        .wrapContentSize(),
                    value = phoneNumber,
                    onValueChange = { newText ->
                        if (phoneNumber.length >= 11) return@OutlinedTextField
                        phoneNumber = newText
                    },
                    placeholder = {
                        Text("Receiver Phone Number", fontSize = 20.sp)
                    },
                    maxLines = 1,
                    colors = OutlinedTextFieldDefaults.colors(
                        unfocusedBorderColor = WayaOrange
                    ),
                    textStyle = TextStyle(fontSize = 20.sp),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number, imeAction = ImeAction.Done),
                    keyboardActions = KeyboardActions(onDone = { controller?.hide() })
                )
            }

            Spacer(Modifier.height(24.dp))

            Row(modifier = Modifier) {
                Button(
                    modifier = Modifier.height(54.dp),
                    enabled = viewModel.isWithinRange(amount)
                            && otherDetailsValid && narration.isNotEmpty() && (if (showPhoneNumber) phoneNumber.isNotBlank()
                            && phoneNumber.length == 11 else phoneNumber.isBlank()),
                    onClick = {
                        onConfirmDetailsClicked.invoke(
                            AmountNarration(
                                amount = amount,
                                narration = narration,
                                phoneNumber = phoneNumber
                            )
                        )
                    }
                ) {
                    Text("Confirm Purchase", fontSize = 16.sp)
                }
            }
        }
    }
}