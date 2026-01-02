package com.nexgo.wayapos.presentation.billpayment.electricity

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
import com.nexgo.wayapos.R
import com.nexgo.wayapos.presentation.billpayment.section.ElectricityPaymentEnterAmountSection
import com.nexgo.wayapos.presentation.components.WayaAppBar
import com.nexgo.wayapos.presentation.components.WayaDialog
import com.nexgo.wayapos.presentation.eod.section.formatAmount
import com.nexgo.wayapos.presentation.screens.StatusScreen
import com.nexgo.wayapos.ui.theme.WayaOrange
import com.nexgo.wayapos.ui.theme.White

import timber.log.Timber

@Composable
fun ElectricityPaymentScreen (
    modifier: Modifier = Modifier,
    viewModel: ElectricityPaymentViewModel = hiltViewModel(),
    onBackClicked: () -> Unit,
    onGoHome: () -> Unit
) {

    val context = LocalContext.current
    val controller = LocalSoftwareKeyboardController.current

    val state = viewModel.electricityPaymentUiState.value

    LaunchedEffect(Unit) {
        viewModel.getElectricityProviders()
        viewModel.uiEvents.collect { event ->
            when (event) {
                is ElectricityPaymentViewModel.UiEvent.ShowToast -> {
                    Toast.makeText(context, event.message, Toast.LENGTH_SHORT).show()
                }
                is ElectricityPaymentViewModel.UiEvent.Success -> {

                }

                is ElectricityPaymentViewModel.UiEvent.GoHome -> {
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
            onElectricityProviderSelected = { provider ->
                viewModel.selectedElectricityProvider = provider.name ?: ""
                viewModel.selectedElectricityServiceType = provider.serviceType ?: ""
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
                title = "Electricity",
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
                is ElectricityPaymentUiState.Loading -> {
                    Text(
                        result.message,
                        modifier = Modifier
                            .padding(horizontal = 16.dp, vertical = 16.dp)
                            .align(Alignment.Center)
                    )
                }
                is ElectricityPaymentUiState.Initialized -> {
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
                            value = viewModel.selectedElectricityProvider,
                            onValueChange = { newText ->
                                viewModel.selectedElectricityProvider = newText
                            },
                            placeholder = {
                                Text(
                                    "Select Electricity Provider",
                                    fontSize = 18.sp,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clickable() {
                                            Timber.d("Placeholder Clicked")
                                            viewModel.showElectricityProvidersDialog()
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
                                    viewModel.showElectricityProvidersDialog()

                                }) {
                                    Icon(imageVector = Icons.Filled.KeyboardArrowDown, contentDescription = "Select Bank")
                                }
                            }
                        )

                        Spacer(Modifier.height(16.dp))

                        if (viewModel.selectedElectricityProvider.isNotEmpty()) {
                            OutlinedTextField(
                                modifier = Modifier
                                    .fillMaxWidth(),
                                value = viewModel.meterNumber,
                                onValueChange = { newText ->
                                    viewModel.meterNumber = newText
                                },
                                placeholder = {
                                    Text("Enter Meter Number", fontSize = 18.sp)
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
                                    enabled = viewModel.selectedElectricityProvider.isNotEmpty() && viewModel.meterNumber.isNotEmpty(),
                                    onClick = {
                                        viewModel.validateCustomerMeterNumber()
                                    }
                                ) {
                                    Text("Validate", fontSize = 16.sp)
                                }
                            }
                        }
                    }
                }
                is ElectricityPaymentUiState.MeterNumberValidated -> {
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
                            Text(result.name, textAlign = TextAlign.End, fontWeight = FontWeight.Bold)
                        }
                        Spacer(modifier = Modifier.height(16.dp))
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(IntrinsicSize.Min),
                        ) {
                            Text("Account Address:", textAlign = TextAlign.Start)
                            Spacer(modifier = Modifier.weight(1f))
                            Text(result.address, textAlign = TextAlign.End, fontWeight = FontWeight.Bold)
                        }
                        Spacer(modifier = Modifier.height(16.dp))
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(IntrinsicSize.Min),
                        ) {
                            Text("Meter Number:", textAlign = TextAlign.Start)
                            Spacer(modifier = Modifier.weight(1f))
                            Text(result.meterNumber, textAlign = TextAlign.End, fontWeight = FontWeight.Bold)
                        }

                        Spacer(modifier = Modifier.height(24.dp))

                        ElectricityPaymentEnterAmountSection(
                            viewModel = viewModel,
                            showPhoneNumber = true,
                            otherDetailsValid = viewModel.selectedElectricityProvider.isNotEmpty() && viewModel.meterNumber.isNotEmpty(),
                            onConfirmDetailsClicked = {
                                viewModel.confirmPaymentDetails(
                                    electricityProvider = viewModel.selectedElectricityProvider,
                                    phoneNumber = it.phoneNumber,
                                    selectedServiceType = viewModel.selectedElectricityServiceType ?: "",
                                    amount = it.amount,
                                    customerName = result.name,
                                    address = result.address,
                                    meterNumber = result.meterNumber,
                                    customerEmail = it.narration
                                )
                            }

                        )

                        Spacer(modifier = Modifier.height(24.dp))
                    }
                }
                is ElectricityPaymentUiState.ConfirmElectricityPaymentDetails ->  {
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
                            Text("Electricity Provider:", textAlign = TextAlign.Start)
                            Spacer(modifier = Modifier.weight(1f))
                            Text(result.electricityProvider, textAlign = TextAlign.End, fontWeight = FontWeight.Bold)
                        }
                        Spacer(modifier = Modifier.height(16.dp))
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(IntrinsicSize.Min),
                        ) {
                            Text("Account Name:", textAlign = TextAlign.Start)
                            Spacer(modifier = Modifier.weight(1f))
                            Text(result.name, textAlign = TextAlign.End, fontWeight = FontWeight.Bold)
                        }
                        Spacer(modifier = Modifier.height(16.dp))
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(IntrinsicSize.Min),
                        ) {
                            Text("Account Address:", textAlign = TextAlign.Start)
                            Spacer(modifier = Modifier.weight(1f))
                            Text(result.address, textAlign = TextAlign.End, fontWeight = FontWeight.Bold)
                        }
                        Spacer(modifier = Modifier.height(16.dp))
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(IntrinsicSize.Min),
                        ) {
                            Text("Meter Number:", textAlign = TextAlign.Start)
                            Spacer(modifier = Modifier.weight(1f))
                            Text(result.meterNumber, textAlign = TextAlign.End, fontWeight = FontWeight.Bold)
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
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(IntrinsicSize.Min),
                        ) {
                            Text("Phone Number:", textAlign = TextAlign.Start)
                            Spacer(modifier = Modifier.weight(1f))
                            Text(result.customerPhone, textAlign = TextAlign.End, fontWeight = FontWeight.Bold)
                        }
                        Spacer(modifier = Modifier.height(16.dp))
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(IntrinsicSize.Min),
                        ) {
                            Text("Email:", textAlign = TextAlign.Start)
                            Spacer(modifier = Modifier.weight(1f))
                            Text(result.customerEmail, textAlign = TextAlign.End, fontWeight = FontWeight.Bold)
                        }

                        Spacer(modifier = Modifier.height(16.dp))


                        Row(modifier = Modifier) {
                            Button(
                                modifier = Modifier.height(54.dp).fillMaxWidth().padding(horizontal = 24.dp),
                                enabled = viewModel.isPurchaseDetailsValid(),
                                onClick = {
                                    viewModel.makeElectricityPayment()
                                }
                            ) {
                                Text("Make Payment", fontSize = 16.sp)
                            }
                        }
                        Spacer(modifier = Modifier.height(16.dp))
                    }
                }

                is ElectricityPaymentUiState.StatusWithDualAction -> {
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