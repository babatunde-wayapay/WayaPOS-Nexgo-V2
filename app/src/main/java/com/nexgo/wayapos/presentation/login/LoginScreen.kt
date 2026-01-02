package com.nexgo.wayapos.presentation.login

import android.widget.Toast
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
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
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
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
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import com.nexgo.wayapos.presentation.components.WayaAppBar

import androidx.compose.ui.text.style.TextAlign
import com.nexgo.wayapos.R
import com.nexgo.wayapos.presentation.login.model.LoginUiState
import com.nexgo.wayapos.presentation.screens.StatusScreen
import com.nexgo.wayapos.ui.theme.WayaOrange
import com.nexgo.wayapos.ui.theme.White

@Composable
fun LoginScreen(
    modifier: Modifier = Modifier,
    viewModel: LoginViewModel = hiltViewModel(),
    goToKeyExchangeScreen: (String) -> Unit
) {
    var loginId by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var showPassword by remember { mutableStateOf(false) }

    val context = LocalContext.current
    val controller = LocalSoftwareKeyboardController.current
    val uiState = viewModel.uiState.value

    LaunchedEffect(Unit) {
        viewModel.uiEvents.collect { event ->
            when (event) {
                is LoginViewModel.UiEvent.ShowToast -> {
                    Toast.makeText(context, event.message, Toast.LENGTH_SHORT).show()
                }
                is LoginViewModel.UiEvent.Success -> {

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
                title = "Login",
            ) {

            }
        },
        bottomBar = {
            Row(modifier = Modifier.background(color = White).fillMaxWidth()) {
                Text("Powered by WayaPOS")
            }
        }
    ) { innerPadding ->
        Column(
            modifier = modifier.fillMaxSize()
                .background(color = White)
                .padding(innerPadding)
                .padding(horizontal = 16.dp)
                .verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Image(
                painter = painterResource(R.drawable.wayaposlogoend),
                contentDescription = "Waya POS Logo",
                alignment = Alignment.Center,
                modifier = Modifier.fillMaxWidth()
            )

            when(uiState) {
                LoginUiState.Initialized -> {
                    Spacer(Modifier.height(16.dp))
//                    OutlinedTextField(
//                        modifier = Modifier.fillMaxWidth().wrapContentSize(),
//                        value = value,
//                        onValueChange = { newText ->
//                            if (newText.length < 9) {
//                                value = newText
//                            }
//                        },
//                        placeholder = {
//                            Text("Enter Terminal ID", fontSize = 20.sp)
//                        },
//                        maxLines = 1,
//                        colors = OutlinedTextFieldDefaults.colors(
//                            unfocusedBorderColor = WayaOrange
//                        ),
//                        textStyle = TextStyle(fontSize = 30.sp),
//                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Text, imeAction = ImeAction.Done, capitalization =
//                            KeyboardCapitalization.Characters),
//                        keyboardActions = KeyboardActions(onDone = {
//                            controller?.hide()
//                        })
//                    )
                    Spacer(Modifier.height(24.dp))
                    OutlinedTextField(
                        modifier = Modifier.fillMaxWidth().wrapContentSize(),
                        value = loginId,
                        onValueChange = { newText ->
                            loginId = newText
                        },
                        placeholder = {
                            Text("Enter Terminal ID", fontSize = 20.sp)
                        },
                        maxLines = 1,
                        colors = OutlinedTextFieldDefaults.colors(
                            unfocusedBorderColor = WayaOrange
                        ),
                        textStyle = TextStyle(fontSize = 20.sp),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Text, imeAction = ImeAction.Done),
                        keyboardActions = KeyboardActions(onDone = { controller?.hide() })
                    )
                    Spacer(Modifier.height(24.dp))
                    OutlinedTextField(
                        modifier = Modifier.fillMaxWidth().wrapContentSize(),
                        value = password,
                        onValueChange = { newText ->
                            password = newText
                        },
                        placeholder = {
                            Text("Enter Password", fontSize = 20.sp)
                        },
                        maxLines = 1,
                        colors = OutlinedTextFieldDefaults.colors(
                            unfocusedBorderColor = WayaOrange
                        ),
                        visualTransformation = if(!showPassword) PasswordVisualTransformation() else VisualTransformation.None,
                        trailingIcon = {
                            IconButton(onClick = { showPassword = !showPassword }) {
                                Icon(imageVector = if(showPassword) Icons.Filled.VisibilityOff else Icons.Filled.Visibility, contentDescription = "Show Password")
                            }},
                        textStyle = TextStyle(fontSize = 20.sp),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Text, imeAction = ImeAction.Done),
                        keyboardActions = KeyboardActions(onDone = { controller?.hide() })
                    )

                    Spacer(Modifier.height(24.dp))

                    Row(modifier = Modifier) {
                        Button(
                            modifier = Modifier.height(54.dp).fillMaxWidth().padding(horizontal = 24.dp),
                            enabled = loginId.isNotEmpty() && password.isNotEmpty(),
                            onClick = {
                                viewModel.performLogin(loginId = loginId, password = password)
                            }
                        ) {
                            Text("Login", fontSize = 16.sp)
                        }
                    }
                }
                LoginUiState.Loading -> {
                    StatusSection(
                        modifier = Modifier.fillMaxSize(),
                        title = "Performing Login",
                        message = "Please Wait"
                    )
                }
                LoginUiState.Success -> {
                    goToKeyExchangeScreen("2WPYYZ6I") // TODO to be changed
                }
                is LoginUiState.StatusWithDualAction -> {
                    StatusScreen(
                        isSuccess = uiState.isSuccessful,
                        title = uiState.title,
                        message = uiState.message,
                        positiveAction = uiState.positiveAction,
                        negativeAction = uiState.negativeAction
                    )
                }
            }

        }
    }


}

@Composable
fun StatusSection(modifier: Modifier, title: String, message: String) {
    Column(modifier = modifier, verticalArrangement = Arrangement.Center, horizontalAlignment = Alignment.CenterHorizontally) {
        Text(text = title, fontSize = 20.sp, textAlign = TextAlign.Center)
        Spacer(modifier = Modifier.height(8.dp))
        Text(text = message, textAlign = TextAlign.Center)
    }
}