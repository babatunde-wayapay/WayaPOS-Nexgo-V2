package com.nexgo.wayapos.presentation.keyexchange

import android.widget.Toast
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.sp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import com.nexgo.wayapos.presentation.screens.StatusScreen
import timber.log.Timber

@Composable
fun KeyExchangeScreenUi(
    terminalId: String,
    modifier: Modifier = Modifier,
    viewModel: KeyExchangeViewModel = hiltViewModel(),
    navigateToHomeScreen: () -> Unit
) {
    val state by viewModel.uiState.collectAsState()
    val context = LocalContext.current

    LaunchedEffect(Unit) {
    }
    LaunchedEffect(Unit) {
        Timber.d("Key Screen called $terminalId")
        viewModel.uiEvents.collect { event ->
            when (event) {
                is KeyExchangeViewModel.UiEvent.ShowToast -> {
                    Toast.makeText(context, event.message, Toast.LENGTH_SHORT).show()
                }
                is KeyExchangeViewModel.UiEvent.Success -> {
                    navigateToHomeScreen.invoke()
                }
                is KeyExchangeViewModel.UiEvent.GoHome -> {
                    navigateToHomeScreen.invoke()
                }
            }
        }
    }



    Box(modifier = modifier.fillMaxSize()) {
        when(val result = state) {
            is KeyExchangeUiState.Loading -> {
                Text(
                    text = "Performing Key Exchange for $terminalId",
                    fontSize = 14.sp,
                    modifier = Modifier.align(alignment = Alignment.Center)
                )
            }
            is KeyExchangeUiState.Status -> {
                when((state as KeyExchangeUiState.Status).isSuccessful) {
                    true -> {
                        Column(Modifier.align(alignment = Alignment.Center), horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(
                                text = "Key Exchange Successful for $terminalId",
                                fontSize = 14.sp,
                            )
                            Text(
                                text = result.title,
                                fontSize = 14.sp,
                            )
                        }
                    }
                    else -> {
                        Column(Modifier.align(alignment = Alignment.Center), horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(
                                text = "Key Exchange Failed for $terminalId",
                                fontSize = 14.sp,
                            )
                            Text(
                                text = result.title,
                                fontSize = 14.sp,
                            )
                        }
                    }
                }
            }
            is KeyExchangeUiState.StatusWithDualAction -> {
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