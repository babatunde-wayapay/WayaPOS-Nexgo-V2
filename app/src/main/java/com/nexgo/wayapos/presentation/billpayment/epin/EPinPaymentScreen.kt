package com.nexgo.wayapos.presentation.billpayment.epin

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
import com.nexgo.wayapos.presentation.components.WayaAppBar
import com.nexgo.wayapos.presentation.components.WayaDialog
import com.nexgo.wayapos.presentation.eod.section.formatAmount
import com.nexgo.wayapos.presentation.screens.StatusScreen
import com.nexgo.wayapos.ui.theme.WayaOrange
import com.nexgo.wayapos.ui.theme.White

import timber.log.Timber

@Composable
fun EPinPaymentScreen(
    modifier: Modifier = Modifier,
    viewModel: EPinPaymentViewModel = hiltViewModel(),
    onBackClicked: () -> Unit,
    onGoHome: () -> Unit
) {

    val state = viewModel.ePinPaymentUiState.value

    val context = LocalContext.current
    val controller = LocalSoftwareKeyboardController.current


    LaunchedEffect(Unit) {
        viewModel.getEPinProviders()
        viewModel.uiEvents.collect { event ->
            when (event) {
                is EPinPaymentViewModel.UiEvent.ShowToast -> {
                    Toast.makeText(context, event.message, Toast.LENGTH_SHORT).show()
                }
                is EPinPaymentViewModel.UiEvent.Success -> {

                }

                is EPinPaymentViewModel.UiEvent.GoHome -> {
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
            onEPinProviderSelected = {
                viewModel.selectedEPinProvider = it.name ?: ""
                viewModel.selectedEPinProviderServiceType = it.serviceType ?: ""
                viewModel.dismissDialog(model, selectedServiceType = it.serviceType ?: "")
            },
            onEPinBundleSelected = { bundle ->
                val details = "${bundle.description} for N${formatAmount(bundle.amount?.toDouble() ?: 0.0)}"
                viewModel.selectedEPinProviderBundle = details
                viewModel.selectedEPinBundleAmount = bundle.amount.toString()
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
                title = "E-Pin",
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
                is EPinPaymentUiState.Loading -> {
                    Text(
                        result.message,
                        modifier = Modifier
                            .padding(horizontal = 16.dp, vertical = 16.dp)
                            .align(Alignment.Center)
                    )
                }
                is EPinPaymentUiState.Initialized ->  {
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
                            value = viewModel.selectedEPinProvider,
                            onValueChange = { newText ->
                                viewModel.selectedEPinProvider = newText
                            },
                            placeholder = {
                                Text(
                                    "Select E-Pin Provider",
                                    fontSize = 18.sp,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clickable() {
                                            Timber.d("Placeholder Clicked")
                                            viewModel.showEPinProvidersDialog()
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
                                    viewModel.showEPinProvidersDialog()

                                }) {
                                    Icon(imageVector = Icons.Filled.KeyboardArrowDown, contentDescription = "Select Bank")
                                }
                            }
                        )

                        Spacer(Modifier.height(24.dp))

                        if (viewModel.isBundlesLoaded) {
                            OutlinedTextField(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .wrapContentSize()
                                    .clickable() {},
                                value = viewModel.selectedEPinProviderBundle,
                                onValueChange = { newText ->
                                    viewModel.selectedEPinProviderBundle = newText
                                },
                                placeholder = {
                                    Text(
                                        "Select Bundle",
                                        fontSize = 18.sp,
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clickable() {
                                                Timber.d("Placeholder Clicked")
                                                viewModel.showEPinBundleDialog()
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
                                        viewModel.showEPinBundleDialog()

                                    }) {
                                        Icon(imageVector = Icons.Filled.KeyboardArrowDown, contentDescription = "Select Bank")
                                    }
                                }
                            )

                        }

                        if (viewModel.selectedEPinProvider.isNotEmpty() && viewModel.selectedEPinProviderBundle.isNotEmpty()) {
                            Spacer(Modifier.height(16.dp))

                            OutlinedTextField(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .wrapContentSize(),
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

                            OutlinedTextField(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .wrapContentSize(),
                                value = viewModel.customerEmail,
                                onValueChange = { newText ->
                                    viewModel.customerEmail = newText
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

                            Spacer(Modifier.height(16.dp))


                            Row(modifier = Modifier) {
                                Button(
                                    modifier = Modifier.height(54.dp).fillMaxWidth().padding(horizontal = 24.dp),
                                    enabled = viewModel.isValidPurchase(),
                                    onClick = {
                                        viewModel.confirmPurchaseDetails()
                                    }
                                ) {
                                    Text("Confirm Details", fontSize = 16.sp)
                                }
                            }
                            Spacer(modifier = Modifier.height(16.dp))
                        }

                    }
                }
                is EPinPaymentUiState.ConfirmPaymentDetails -> {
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
                            Text("Provider:", textAlign = TextAlign.Start)
                            Spacer(modifier = Modifier.weight(1f))
                            Text(result.selectedEPinProvider, textAlign = TextAlign.End, fontWeight = FontWeight.Bold)
                        }
                        Spacer(modifier = Modifier.height(16.dp))
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(IntrinsicSize.Min),
                        ) {
                            Text("Bundle:", textAlign = TextAlign.Start)
                            Spacer(modifier = Modifier.weight(1f))
                            Text(result.selectedEPinBundle, textAlign = TextAlign.End, fontWeight = FontWeight.Bold)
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
                        Spacer(modifier = Modifier.height(16.dp))
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(IntrinsicSize.Min),
                        ) {
                            Text("Customer Email:", textAlign = TextAlign.Start)
                            Spacer(modifier = Modifier.weight(1f))
                            Text(result.customerEmail, textAlign = TextAlign.End, fontWeight = FontWeight.Bold)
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
                                enabled = viewModel.isValidPurchase(),
                                onClick = {
                                    viewModel.makeEPinPayment()
                                }
                            ) {
                                Text("Make Payment", fontSize = 16.sp)
                            }
                        }
                        Spacer(modifier = Modifier.height(16.dp))
                    }

                }
                is EPinPaymentUiState.StatusWithDualAction -> {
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