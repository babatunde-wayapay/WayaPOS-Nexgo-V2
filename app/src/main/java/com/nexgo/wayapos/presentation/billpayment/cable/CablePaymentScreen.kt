package com.nexgo.wayapos.presentation.billpayment.cable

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
import com.nexgo.wayapos.R
import com.nexgo.wayapos.presentation.components.WayaAppBar
import com.nexgo.wayapos.presentation.components.WayaDialog
import com.nexgo.wayapos.presentation.eod.section.formatAmount
import com.nexgo.wayapos.ui.theme.WayaOrange
import com.nexgo.wayapos.ui.theme.White

import timber.log.Timber


@Composable
fun CablePaymentScreen(
    modifier: Modifier = Modifier,
    viewModel: CablePaymentViewModel = hiltViewModel(),
    onBackClicked: () -> Unit,
    onGoHome: () -> Unit
) {

    val context = LocalContext.current
    val controller = LocalSoftwareKeyboardController.current

    val state = viewModel.cablePaymentUiState.value

    LaunchedEffect(Unit) {
        viewModel.getCableProviders()
        viewModel.uiEvents.collect { event ->
            when (event) {
                is CablePaymentViewModel.UiEvent.ShowToast -> {
                    Toast.makeText(context, event.message, Toast.LENGTH_SHORT).show()
                }
                is CablePaymentViewModel.UiEvent.Success -> {

                }

                is CablePaymentViewModel.UiEvent.GoHome -> {
                    onGoHome.invoke()
                }
            }

        }
    }


    viewModel.wayaDialogModel?.let { model ->
        Timber.d("Dialog value: $model")
        WayaDialog (
            model = model,
            onDismissRequest = {
                viewModel.dismissDialog(model)
            },
            onCableProviderSelected = {
                viewModel.selectedCableProvider = it.name ?: ""
                viewModel.selectedCableServiceType = it.serviceType ?: ""
                viewModel.dismissDialog(model,it.serviceType ?: "")
            },
            onCableBouquetSelected = {
                viewModel.selectedCableBouquet = it.name ?: ""
                viewModel.selectedCableBouquetProductCode = it.code ?: ""
                viewModel.addBouquetPrices(it.availablePricingOptions)
                viewModel.selectedCableBouquetMonthsPaidFor = ""
                viewModel.selectedCableBouquetAmount = 0.0
                viewModel.selectedBouquetPriceOption = ""
                viewModel.dismissDialog(model)

            },
            onCableBouquetPriceSelected = {
                viewModel.selectedCableBouquetMonthsPaidFor = it.monthsPaidFor.toString()
                viewModel.selectedCableBouquetAmount = it.price?.toDouble() ?: 0.0

                if (it.monthsPaidFor == 1) {
                    val price = "N${formatAmount(it.price?.toDouble() ?: 0.0)} for 1 Month"
                    viewModel.selectedBouquetPriceOption = price
                } else {
                    val price = "N${formatAmount(it.price?.toDouble() ?: 0.0)} for ${it.monthsPaidFor} " + "Months"
                    viewModel.selectedBouquetPriceOption = price
                }
                viewModel.dismissDialog(model)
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
                title = "Cable",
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
                is CablePaymentUiState.Loading -> {
                    Text(
                        result.message,
                        modifier = Modifier
                            .padding(horizontal = 16.dp, vertical = 16.dp)
                            .align(Alignment.Center)
                    )
                }

                is CablePaymentUiState.Initialized -> {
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
                            value = viewModel.selectedCableProvider,
                            onValueChange = { newText ->
                                viewModel.selectedCableProvider = newText
                            },
                            placeholder = {
                                Text(
                                    "Select Cable Provider",
                                    fontSize = 18.sp,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clickable() {
                                            Timber.d("Placeholder Clicked")
                                            viewModel.showCableProvidersDialog()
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
                                    viewModel.showCableProvidersDialog()

                                }) {
                                    Icon(imageVector = Icons.Filled.KeyboardArrowDown, contentDescription = "Select Bank")
                                }
                            }
                        )

                        Spacer(Modifier.height(24.dp))

                        if (viewModel.selectedCableProvider.isNotEmpty()) {
                            OutlinedTextField(
                                modifier = Modifier
                                    .fillMaxWidth(),
                                value = viewModel.smartCardNumber,
                                onValueChange = { newText ->
                                    viewModel.smartCardNumber = newText
                                },
                                placeholder = {
                                    Text("Enter IUC/SmartCard Number", fontSize = 18.sp)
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
                                    enabled = viewModel.selectedCableProvider.isNotEmpty() && viewModel.smartCardNumber.isNotEmpty(),
                                    onClick = {
                                        viewModel.validateCustomerSmartCardNumber()
                                    }
                                ) {
                                    Text("Validate", fontSize = 16.sp)
                                }
                            }
                            Spacer(Modifier.height(24.dp))
                        }
                    }
                }
                is CablePaymentUiState.CustomerValidated -> {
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
                            Text(result.customerName, textAlign = TextAlign.End, fontWeight = FontWeight.Bold)
                        }
                        Spacer(modifier = Modifier.height(16.dp))
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(IntrinsicSize.Min),
                        ) {
                            Text("SmartCard/IUC Number:", textAlign = TextAlign.Start)
                            Spacer(modifier = Modifier.weight(1f))
                            Text(result.smartCardNumber, textAlign = TextAlign.End, fontWeight = FontWeight.Bold)
                        }
                        Spacer(modifier = Modifier.height(16.dp))
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(IntrinsicSize.Min),
                        ) {
                            Text("Account Status:", textAlign = TextAlign.Start)
                            Spacer(modifier = Modifier.weight(1f))
                            Text(result.accountStatus, textAlign = TextAlign.End, fontWeight = FontWeight.Bold)
                        }

                        Spacer(modifier = Modifier.height(16.dp))


                        OutlinedTextField(
                            modifier = Modifier
                                .fillMaxWidth()
                                .wrapContentSize()
                                .clickable() {},
                            value = viewModel.selectedCableBouquet,
                            onValueChange = { newText ->
                                viewModel.selectedCableBouquet = newText
                            },
                            placeholder = {
                                Text(
                                    "Select Bouquet",
                                    fontSize = 18.sp,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clickable() {
                                            Timber.d("Placeholder Clicked")
                                            viewModel.showCableBouquetDialog()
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
                                    viewModel.showCableBouquetDialog()
                                }) {
                                    Icon(imageVector = Icons.Filled.KeyboardArrowDown, contentDescription = "Select Bank")
                                }
                            }
                        )

                        Spacer(modifier = Modifier.height(16.dp))


                        if (viewModel.selectedCableBouquet.isNotEmpty()) {
                            OutlinedTextField(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .wrapContentSize()
                                    .clickable() {},
                                value = viewModel.selectedBouquetPriceOption,
                                onValueChange = { newText ->
                                    viewModel.selectedBouquetPriceOption = newText
                                },
                                placeholder = {
                                    Text(
                                        "Select Price Option",
                                        fontSize = 18.sp,
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clickable() {
                                                Timber.d("Placeholder Clicked")
                                                viewModel.showCableBouquetPricesDialog()
                                            }
                                    )
                                },
                                readOnly = true,
                                maxLines = 2,
                                colors = OutlinedTextFieldDefaults.colors(
                                    unfocusedBorderColor = WayaOrange
                                ),
                                textStyle = TextStyle(fontSize = 18.sp),
                                trailingIcon = {
                                    IconButton(onClick = {
                                        Timber.d("Icon Clicked")
                                        viewModel.showCableBouquetPricesDialog()
                                    }) {
                                        Icon(imageVector = Icons.Filled.KeyboardArrowDown, contentDescription = "Select Bank")
                                    }
                                }
                            )

                            Spacer(modifier = Modifier.height(16.dp))


                            if(viewModel.selectedBouquetPriceOption.isNotEmpty())  {
                                OutlinedTextField(
                                    modifier = Modifier
                                        .fillMaxWidth(),
                                    value = viewModel.customerEmail,
                                    onValueChange = { newText ->
                                        viewModel.customerEmail = newText
                                    },
                                    placeholder = {
                                        Text("Enter Email", fontSize = 18.sp)
                                    },
                                    maxLines = 1,
                                    colors = OutlinedTextFieldDefaults.colors(
                                        unfocusedBorderColor = WayaOrange
                                    ),
                                    textStyle = TextStyle(fontSize = 18.sp),
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email, imeAction = ImeAction.Done),
                                    keyboardActions = KeyboardActions(onDone = { controller?.hide() })
                                )
                                Spacer(modifier = Modifier.height(16.dp))

                                Row(modifier = Modifier) {
                                    Button(
                                        modifier = Modifier.height(54.dp).fillMaxWidth().padding(horizontal = 24.dp),
                                        onClick = {
                                            viewModel.confirmPaymentDetails(
                                                customerName = result.customerName,
                                                smartCardNumber = result.smartCardNumber,
                                                accountStatus = result.accountStatus,
                                                customerEmail = viewModel.customerEmail,
                                                serviceProvider = viewModel.selectedCableProvider,
                                                serviceType = viewModel.selectedCableServiceType,
                                                bouquet = viewModel.selectedCableBouquet,
                                                priceOption = viewModel.selectedBouquetPriceOption
                                            )
                                        }
                                    ) {
                                        Text("Confirm Details", fontSize = 16.sp)
                                    }
                                }

                                Spacer(Modifier.height(24.dp))
                            }
                        }


                    }
                }
                is CablePaymentUiState.ConfirmPaymentDetails -> {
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
                            Text(result.customerName, textAlign = TextAlign.End, fontWeight = FontWeight.Bold)
                        }
                        Spacer(modifier = Modifier.height(16.dp))
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(IntrinsicSize.Min),
                        ) {
                            Text("SmartCard/IUC Number:", textAlign = TextAlign.Start)
                            Spacer(modifier = Modifier.weight(1f))
                            Text(result.smartCardNumber, textAlign = TextAlign.End, fontWeight = FontWeight.Bold)
                        }
                        Spacer(modifier = Modifier.height(16.dp))
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(IntrinsicSize.Min),
                        ) {
                            Text("Provider:", textAlign = TextAlign.Start)
                            Spacer(modifier = Modifier.weight(1f))
                            Text(result.serviceProvider, textAlign = TextAlign.End, fontWeight = FontWeight.Bold)
                        }

                        Spacer(modifier = Modifier.height(16.dp))

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(IntrinsicSize.Min),
                        ) {
                            Text("Bouquet:", textAlign = TextAlign.Start)
                            Spacer(modifier = Modifier.weight(1f))
                            Text(result.bouquet, textAlign = TextAlign.End, fontWeight = FontWeight.Bold)
                        }

                        Spacer(modifier = Modifier.height(16.dp))

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(IntrinsicSize.Min),
                        ) {
                            Text("Price Option:", textAlign = TextAlign.Start)
                            Spacer(modifier = Modifier.weight(1f))
                            Text(result.priceOption, textAlign = TextAlign.End, fontWeight = FontWeight.Bold)
                        }

                        Spacer(modifier = Modifier.height(16.dp))

                        Row(modifier = Modifier) {
                            Button(
                                modifier = Modifier.height(54.dp).fillMaxWidth().padding(horizontal = 24.dp),
                                onClick = {
                                    viewModel.makeCablePayment()
                                }
                            ) {
                                Text("Make Payment", fontSize = 16.sp)
                            }
                        }
                    }
                }
                is CablePaymentUiState.StatusWithDualAction -> {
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