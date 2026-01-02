package com.nexgo.wayapos.presentation.login

import android.os.Build
import androidx.compose.runtime.MutableState
import androidx.compose.runtime.State
import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.nexgo.wayapos.data.remote.model.auth.DeviceInfo
import com.nexgo.wayapos.data.remote.model.auth.TerminalLoginRequest
import com.nexgo.wayapos.domain.usescase.KeyExchangeUseCase
import com.nexgo.wayapos.domain.usescase.wayposUseCases.TerminalLoginUseCase

import com.nexgo.wayapos.presentation.login.model.LoginUiState
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class LoginViewModel @Inject constructor(): ViewModel() {
    @Inject
    lateinit var  keyExchangeUseCase: KeyExchangeUseCase

    @Inject
    lateinit var  terminalLogin: TerminalLoginUseCase
    private val _uiState: MutableState<LoginUiState> = mutableStateOf(LoginUiState.Initialized)
    val uiState: State<LoginUiState> = _uiState

    private val _uiEvents = Channel<UiEvent>()
    val uiEvents = _uiEvents.receiveAsFlow()


    fun isTerminalIdValid(newText: String): Boolean {
        return newText.length == 8
    }

    fun performLogin(loginId: String, password: String) {
        viewModelScope.launch(Dispatchers.IO) {
            println("Performing Login")
            _uiState.value = LoginUiState.Loading
//            val result = keyExchangeUseCase.invoke(terminalId)

            val terminalRequest = TerminalLoginRequest(
                terminalId = loginId,
                password = password,
                ipAddress = "2349018603402",
                deviceInfo = DeviceInfo(
                    deviceId = "TP1A.220624.014",
                    deviceName = "MOREFUN",
                    deviceType = "Terminal",
                    os = "Android",
                    version = "${Build.VERSION.BASE_OS}",
                    ipAddress = "185.132.179.116" //TODO Implement API to get IP ADDRESS
                )
            )

            val result = terminalLogin.invoke(terminalRequest)


            if (result.isSuccess) {
//                val params = Field62ToTerminalParamsMap.parse(result.second)
//                Timber.d("$params")
                _uiState.value = LoginUiState.Success
                _uiEvents.send(UiEvent.ShowToast("Login Successful"))
            } else {
                _uiState.value = LoginUiState.Initialized
               val tu =  result.getOrElse { error ->
                    _uiEvents.send(UiEvent.ShowToast(error.message.toString()))
                }
            }
        }
    }

    sealed class UiEvent {
        data class ShowToast(val message: String) : UiEvent()
        data object Success: UiEvent()
    }



}