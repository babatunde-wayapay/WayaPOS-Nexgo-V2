package com.nexgo.wayapos.presentation.billpayment.airtime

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
import com.nexgo.wayapos.presentation.billpayment.section.BillPaymentEnterAmountSection
import com.nexgo.wayapos.presentation.components.WayaAppBar
import com.nexgo.wayapos.presentation.components.WayaDialog
import com.nexgo.wayapos.presentation.eod.section.formatAmount
import com.nexgo.wayapos.presentation.screens.StatusScreen
import com.nexgo.wayapos.R
import com.nexgo.wayapos.ui.theme.WayaOrange
import com.nexgo.wayapos.ui.theme.White
import timber.log.Timber


@Composable
fun AirtimePaymentScreen(
    modifier: Modifier = Modifier,
    viewModel: AirtimePaymentViewModel = hiltViewModel(),
    onBackClicked: () -> Unit,
    onGoHome: () -> Unit
) {

    val state = viewModel.airtimePaymentUiState.value

    var phoneNumber by remember { mutableStateOf("") } //TODO: To be removed
    var selectedNetworkProvider by remember { mutableStateOf("") }
    var selectedServiceType by remember { mutableStateOf("") }
    var narration by remember { mutableStateOf("") }

    val context = LocalContext.current
    val controller = LocalSoftwareKeyboardController.current


    LaunchedEffect(Unit) {
        viewModel.getAirtimeProviders()
        viewModel.uiEvents.collect { event ->
            when (event) {
                is AirtimePaymentViewModel.UiEvent.ShowToast -> {
                    Toast.makeText(context, event.message, Toast.LENGTH_SHORT).show()
                }
                is AirtimePaymentViewModel.UiEvent.Success -> {

                }

                is AirtimePaymentViewModel.UiEvent.GoHome -> {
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
            onConfirmation = {

            },
            onAirtimeProviderSelected = { provider ->
                selectedNetworkProvider = provider.name ?: ""
                selectedServiceType = provider.serviceType ?: ""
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
                title = "Airtime",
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
                is AirtimePaymentUiState.Initialized -> {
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
                            value = selectedNetworkProvider,
                            onValueChange = { newText ->
                                selectedNetworkProvider = newText
                            },
                            placeholder = {
                                Text(
                                    "Select Network Provider",
                                    fontSize = 18.sp,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clickable() {
                                            Timber.d("Placeholder Clicked")
                                            viewModel.showAirtimeProvidersDialog()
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
                                    viewModel.showAirtimeProvidersDialog()

                                }) {
                                    Icon(imageVector = Icons.Filled.KeyboardArrowDown,  contentDescription = "Select Bank")
                                }
                            }
                        )

                        Spacer(Modifier.height(24.dp))

                        OutlinedTextField(
                            modifier = Modifier
                                .fillMaxWidth()
                                .wrapContentSize(),
                            value = phoneNumber,
                            onValueChange = { newText ->
                                if (newText.length > 11) return@OutlinedTextField
                                phoneNumber = newText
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

                        Spacer(Modifier.height(24.dp))

                        BillPaymentEnterAmountSection(
                            viewModel = viewModel,
                            otherDetailsValid = phoneNumber.isNotBlank() && selectedNetworkProvider.isNotBlank(),
                            onConfirmDetailsClicked = {
                                viewModel.confirmAirtimePurchaseDetails(
                                    selectedNetwork = selectedNetworkProvider,
                                    phoneNumber = phoneNumber,
                                    selectedServiceType = selectedServiceType,
                                    amount = it.amount,
                                    customerName = it.narration
                                )
                            }
                        )

                        Spacer(Modifier.height(24.dp))
                    }

                }

                is AirtimePaymentUiState.ConfirmationDetails -> {
                    Column(
                        modifier = modifier
                            .fillMaxSize()
                            .padding(horizontal = 16.dp, vertical = 16.dp)
                            .verticalScroll(rememberScrollState()),
                    ) {

                        Text("Confirm Airtime Details", fontSize = 18.sp, modifier = Modifier.padding(vertical = 16.dp))

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(IntrinsicSize.Min),
                        ) {
                            Text("Network:", textAlign = TextAlign.Start)
                            Spacer(modifier = Modifier.weight(1f))
                            Text(result.selectedNetworkProvider, textAlign = TextAlign.End, fontWeight = FontWeight.Bold)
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
                            Text("Amount:", textAlign = TextAlign.Start)
                            Spacer(modifier = Modifier.weight(1f))
                            Text("N${formatAmount(result.amount.toDouble())}", textAlign = TextAlign.End, fontWeight = FontWeight.Bold)
                        }
                        Spacer(modifier = Modifier.height(24.dp))


                        Row(modifier = Modifier) {
                            Button(
                                modifier = Modifier.height(54.dp).fillMaxWidth().padding(horizontal = 24.dp),
                                onClick = {
                                    viewModel.makeAirtimePurchase(
                                        selectedNetwork = result.selectedNetworkProvider,
                                        phoneNumber = result.phoneNumber,
                                        selectedServiceType = result.serviceType,
                                        amount = result.amount,
                                        customerName = result.customerName
                                    )
                                }
                            ) {
                                Text("Make Purchase", fontSize = 16.sp)
                            }
                        }

                        Spacer(modifier = Modifier.height(24.dp))
                    }
                }

                is AirtimePaymentUiState.StatusWithDualAction -> {
                    StatusScreen(
                        isSuccess = result.isSuccessful,
                        title = result.title,
                        message = result.message,
                        positiveAction = result.positiveAction,
                        negativeAction = result.negativeAction
                    )
                }

                is AirtimePaymentUiState.Loading -> {
                    Text(
                        result.message,
                        modifier = Modifier
                            .padding(horizontal = 16.dp, vertical = 16.dp)
                            .align(Alignment.Center)
                    )
                }
            }
        }
    }




}