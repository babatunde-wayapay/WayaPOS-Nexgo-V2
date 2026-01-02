package com.nexgo.wayapos.presentation.keyexchange

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.nexgo.wayapos.domain.usescase.KeyExchangeUseCase
import com.nexgo.wayapos.navigation.KeyExchangeScreen
import com.nexgo.wayapos.presentation.screens.StatusAction
import com.nexgo.wayapos.utils.Field62ToTerminalParamsMap
import dagger.assisted.Assisted
import dagger.assisted.AssistedFactory
import dagger.assisted.AssistedInject
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.launch
import timber.log.Timber

@HiltViewModel(assistedFactory = KeyExchangeViewModel.Factory::class)
class KeyExchangeViewModel @AssistedInject constructor(
    private val keyExchangeUseCase: KeyExchangeUseCase,
    @Assisted val navKey: KeyExchangeScreen
): ViewModel() {

    @AssistedFactory
    interface Factory {
        fun create(navKey: KeyExchangeScreen): KeyExchangeViewModel
    }
    private val _uiState: MutableStateFlow<KeyExchangeUiState> = MutableStateFlow(
        KeyExchangeUiState.Loading(
        "Key Exchange",
        "Loading"
    ))
    val uiState: StateFlow<KeyExchangeUiState> = _uiState.asStateFlow()

    private val _uiEvents = Channel<UiEvent>()
    val uiEvents = _uiEvents.receiveAsFlow()

    init {
        Timber.d("Key Exchange Init Called")
        viewModelScope.launch(Dispatchers.IO) {
            println("Key Exchange Init Called")
            val result = keyExchangeUseCase.invoke(navKey.terminalId)
            if (result.first) {
                val params = Field62ToTerminalParamsMap.parse(result.second)
                Timber.d("$params")
                _uiState.value = KeyExchangeUiState.Status(isSuccessful = true, params.toString(), message = "")
                _uiEvents.send(UiEvent.Success)
            } else {
                _uiState.value = KeyExchangeUiState.StatusWithDualAction(
                    isSuccessful = false,
                    title = "Key Exchange Failed",
                    message = result.second,
                    positiveAction = StatusAction(
                        title = "Try Again",
                        action = {
                            viewModelScope.launch(Dispatchers.IO) {
                                performKeyExchange()
                            }
                        }
                    ),
                    negativeAction = StatusAction(
                        title = "Go Home",
                        action = {
                            viewModelScope.launch {
                                _uiEvents.send(UiEvent.GoHome)
                            }
                        }
                    )
                )
            }
        }
    }

    private fun performKeyExchange() {
        Timber.d("Key Exchange Init Called")
        viewModelScope.launch(Dispatchers.IO) {
            println("Key Exchange Init Called")
            _uiState.value = KeyExchangeUiState.Loading("Key Exchange", "Loading")
            val result = keyExchangeUseCase.invoke(navKey.terminalId)
            if (result.first) {
                val params = Field62ToTerminalParamsMap.parse(result.second)
                Timber.d("$params")
                _uiState.value = KeyExchangeUiState.Status(isSuccessful = true, params.toString(), message = "")
                _uiEvents.send(UiEvent.Success)
            } else {
                _uiState.value = KeyExchangeUiState.StatusWithDualAction(
                    isSuccessful = false,
                    title = "Key Exchange Failed",
                    message = result.second,
                    positiveAction = StatusAction(
                        title = "Try Again",
                        action = {
                            viewModelScope.launch(Dispatchers.IO) {

                            }
                        }
                    ),
                    negativeAction = StatusAction(
                        title = "Go Home",
                        action = {
                            viewModelScope.launch {
                                _uiEvents.send(UiEvent.GoHome)
                            }
                        }
                    )
                )
            }
        }
    }

    sealed class UiEvent {
        data class ShowToast(val message: String) : UiEvent()
        data object Success: UiEvent()
        data object GoHome: UiEvent()
    }

}