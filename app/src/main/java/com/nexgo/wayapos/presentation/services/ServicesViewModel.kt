package com.nexgo.wayapos.presentation.services

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.nexgo.wayapos.R
import com.nexgo.wayapos.presentation.services.model.ServicesCategory
import com.nexgo.wayapos.presentation.services.model.ServicesItemModel
import com.nexgo.wayapos.data.local.SessionManager
import com.nexgo.wayapos.ui.theme.cream
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class ServicesViewModel @Inject constructor(
    private val sessionManager: SessionManager
): ViewModel() {

    private val _uiEvents = Channel<UiEvent>()
    val uiEvents = _uiEvents.receiveAsFlow()


    fun performLogout() {
        sessionManager.setTerminalSerialNumber("")
        sessionManager.saveTerminalId("")
        sessionManager.saveTerminalIdFromLogin("")
        sessionManager.saveUserId("")
        sessionManager.saveUserAccountNumber("")
        sessionManager.setAuthRefreshToken("")
        sessionManager.setAuthToken("")
        sessionManager.saveMerchantId("")
        sessionManager.saveCanUserTransaction(false)

        viewModelScope.launch {
            _uiEvents.send(UiEvent.LogOut)
        }

    }


    sealed class UiEvent {
        data class ShowToast(val message: String) : UiEvent()
        data object Success: UiEvent()
        data object GoHome: UiEvent()
        data object LogOut: UiEvent()
    }

    val servicesList = listOf(
//        ServicesItemModel(
//            name = "Key Exchange",
//            color = cream,
//            category = ServicesCategory.KEY_EXCHANGE,
//            icon = R.drawable.ic_key_exchange
//        ),
//        ServicesItemModel(
//            name = "Pos Pin",
//            color = cream,
//            category =  ServicesCategory.POS_PIN,
//            icon = R.drawable.withdraw_icon
//        ),
        ServicesItemModel(
            name = "Log Out",
            color = cream,
            category = ServicesCategory.LOGOUT,
            icon = R.drawable.ic_close
        ),
    )
}