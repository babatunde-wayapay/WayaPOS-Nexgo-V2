package com.nexgo.wayapos.presentation.billpayment.data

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
import androidx.compose.ui.graphics.Color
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
import com.nexgo.wayapos.presentation.eod.section.formatAmount
import com.nexgo.wayapos.presentation.screens.StatusScreen
import com.nexgo.wayapos.ui.theme.WayaOrange
import com.nexgo.wayapos.ui.theme.White

import timber.log.Timber

@Composable
fun DataPaymentScreen(
    modifier: Modifier = Modifier,
    viewModel: DataPaymentViewModel = hiltViewModel(),
    onBackClicked: () -> Unit,
    onGoHome: () -> Unit
) {


    val state = viewModel.dataPaymentUiState.value

    val context = LocalContext.current
    val controller = LocalSoftwareKeyboardController.current


    LaunchedEffect(Unit) {
        viewModel.getDataProviders()
        viewModel.uiEvents.collect { event ->
            when (event) {
                is DataPaymentViewModel.UiEvent.ShowToast -> {
                    Toast.makeText(context, event.message, Toast.LENGTH_SHORT).show()
                }
                is DataPaymentViewModel.UiEvent.Success -> {

                }

                is DataPaymentViewModel.UiEvent.GoHome -> {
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
                viewModel.dismissDialog(model = model)
            },
            onDataProviderSelected = {
                viewModel.selectedNetworkProvider = it.name ?: ""
                viewModel.selectedServiceType = it.serviceType ?: ""
                viewModel.dismissDialog(
                    model = model,
                    selectedServiceType = it.serviceType ?: "NA"
                )
            },
            onDataBundleSelected = {
                Timber.d("Price: ${it.price}")
                viewModel.selectedDataBundle = "${it.name}"
                viewModel.selectedDataCode = it.datacode ?: ""
                viewModel.selectedDataBundlePrice = "N${formatAmount(it.price ?: 0.00)}"
                viewModel.selectedDataBundlePriceDouble = it.price ?: 0.0
                viewModel.dismissDialog(model = model)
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
                title = "Data",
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
                is DataPaymentUiState.Loading -> {
                    Text(
                        result.message,
                        modifier = Modifier
                            .padding(horizontal = 16.dp, vertical = 16.dp)
                            .align(Alignment.Center)
                    )
                }

                is DataPaymentUiState.Initialized -> {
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
                            value = viewModel.selectedNetworkProvider,
                            onValueChange = { newText ->
                                viewModel.selectedNetworkProvider = newText
                            },
                            placeholder = {
                                Text(
                                    "Select Data Provider",
                                    fontSize = 18.sp,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clickable() {
                                            Timber.d("Placeholder Clicked")
                                            viewModel.showDataProvidersDialog()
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
                                    viewModel.showDataProvidersDialog()

                                }) {
                                    Icon(imageVector = Icons.Filled.KeyboardArrowDown, contentDescription = "Select Bank")
                                }
                            }
                        )

                        Spacer(Modifier.height(24.dp))
                    }
                }
                is DataPaymentUiState.DataProviderSelected -> {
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
                                .clickable() {
                                    Timber.d("Airtime TextField Clicked")

                                },
                            value = viewModel.selectedNetworkProvider,
                            onValueChange = { newText ->
                                viewModel.selectedNetworkProvider = newText
                            },
                            placeholder = {
                                Text(
                                    "Select Network Provider",
                                    fontSize = 18.sp,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clickable() {
                                            Timber.d("Placeholder Clicked")
                                            viewModel.showDataProvidersDialog()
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
                                    viewModel.showDataProvidersDialog()

                                }) {
                                    Icon(imageVector = Icons.Filled.KeyboardArrowDown, contentDescription = "Select Bank")
                                }
                            }
                        )

                        Spacer(Modifier.height(16.dp))

                        OutlinedTextField(
                            modifier = Modifier
                                .fillMaxWidth()
                                .wrapContentSize()
                                .clickable() {
                                    Timber.d("Airtime TextField Clicked")
                                },
                            value = viewModel.selectedDataBundle,
                            onValueChange = { newText ->
                                viewModel.selectedDataBundle = newText
                            },
                            placeholder = {
                                Text(
                                    "Select Data Bundle",
                                    fontSize = 18.sp,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clickable() {
                                            Timber.d("Placeholder Clicked")
                                            viewModel.showDataBundlesDialog()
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
                                    viewModel.showDataBundlesDialog()
                                }) {
                                    Icon(imageVector = Icons.Filled.KeyboardArrowDown, contentDescription = "Select Bank")
                                }
                            }
                        )



                        if (viewModel.selectedServiceType.isNotEmpty() &&
                            viewModel.selectedNetworkProvider.isNotEmpty() &&
                            viewModel.selectedDataBundle.isNotEmpty()) {

                            Spacer(Modifier.height(16.dp))

                            OutlinedTextField(
                                modifier = Modifier
                                    .fillMaxWidth(),
                                value = viewModel.selectedDataBundlePrice,
                                onValueChange = { newText -> },
                                placeholder = {},
                                enabled = false,
                                maxLines = 1,
                                colors = OutlinedTextFieldDefaults.colors(
                                    unfocusedBorderColor = WayaOrange,
                                    disabledTextColor = Color.Black,
                                    disabledBorderColor = WayaOrange
                                ),
                                textStyle = TextStyle(fontSize = 18.sp),
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone, imeAction = ImeAction.Done),
                                keyboardActions = KeyboardActions(onDone = { controller?.hide() })
                            )



                            Spacer(Modifier.height(16.dp))

                            OutlinedTextField(
                                modifier = Modifier
                                    .fillMaxWidth(),
                                value = viewModel.phoneNumber,
                                onValueChange = { newText ->
                                    if (newText.length > 11) return@OutlinedTextField
                                    viewModel.phoneNumber = newText
                                },
                                placeholder = {
                                    Text("Enter Phone Number", fontSize = 18.sp)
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

                            OutlinedTextField(
                                modifier = Modifier
                                    .fillMaxWidth(),
                                value = viewModel.customerName,
                                onValueChange = { newText ->
                                    viewModel.customerName = newText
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

                            Spacer(Modifier.height(16.dp))

                            Row(modifier = Modifier) {
                                Button(
                                    modifier = Modifier.height(54.dp).fillMaxWidth().padding(horizontal = 24.dp),
                                    enabled = viewModel.isFormValid(),
                                    onClick = {
                                        viewModel.confirmDataPurchaseDetails()
                                    }
                                ) {
                                    Text("Confirm Purchase Details", fontSize = 16.sp)
                                }
                            }
                        }
                    }
                }

                is DataPaymentUiState.ConfirmationDetails -> {
                    Column(
                        modifier = modifier
                            .fillMaxSize()
                            .padding(horizontal = 16.dp, vertical = 16.dp)
                            .verticalScroll(rememberScrollState()),
                    ) {

                        Text("Confirm Data Details", fontSize = 18.sp, modifier = Modifier.padding(vertical = 8.dp))

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(IntrinsicSize.Min),
                        ) {
                            Text("Network:", textAlign = TextAlign.Start)
                            Spacer(modifier = Modifier.weight(1f))
                            Text(result.selectedNetwork, textAlign = TextAlign.End, fontWeight = FontWeight.Bold)
                        }
                        Spacer(modifier = Modifier.height(16.dp))
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(IntrinsicSize.Min),
                        ) {
                            Text("Data Bundle:", textAlign = TextAlign.Start)
                            Spacer(modifier = Modifier.weight(1f))
                            Text(result.selectedDataBundle, textAlign = TextAlign.End, fontWeight = FontWeight.Bold)
                        }
                        Spacer(modifier = Modifier.height(16.dp))
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(IntrinsicSize.Min),
                        ) {
                            Text("Data Bundle Price:", textAlign = TextAlign.Start)
                            Spacer(modifier = Modifier.weight(1f))
                            Text(result.selectedDataBundlePrice, textAlign = TextAlign.End, fontWeight = FontWeight.Bold)
                        }
                        Spacer(modifier = Modifier.height(16.dp))
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(IntrinsicSize.Min),
                        ) {
                            Text("Phone Number:", textAlign = TextAlign.Start)
                            Spacer(modifier = Modifier.weight(1f))
                            Text(result.phoneNumber, textAlign = TextAlign.End, fontWeight = FontWeight.Bold)
                        }
                        Spacer(modifier = Modifier.height(16.dp))
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(IntrinsicSize.Min),
                        ) {
                            Text("Customer Name:", textAlign = TextAlign.Start)
                            Spacer(modifier = Modifier.weight(1f))
                            Text(result.customerName, textAlign = TextAlign.End, fontWeight = FontWeight.Bold)
                        }
                        Spacer(modifier = Modifier.height(24.dp))


                        Row(modifier = Modifier) {
                            Button(
                                modifier = Modifier.height(54.dp).fillMaxWidth().padding(horizontal = 24.dp),
                                onClick = {
                                    viewModel.makeDataBundlePayment()
                                }
                            ) {
                                Text("Make Purchase", fontSize = 16.sp)
                            }
                        }

                        Spacer(modifier = Modifier.height(24.dp))
                    }
                }

                is DataPaymentUiState.StatusWithDualAction -> {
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