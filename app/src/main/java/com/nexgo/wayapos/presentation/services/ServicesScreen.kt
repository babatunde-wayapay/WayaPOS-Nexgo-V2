package com.nexgo.wayapos.presentation.services

import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.res.painterResource
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import com.nexgo.wayapos.R
import com.nexgo.wayapos.presentation.components.WayaAppBar
import com.nexgo.wayapos.presentation.services.model.ServicesCategory
import com.nexgo.wayapos.presentation.services.section.ServicesItem
import com.nexgo.wayapos.ui.theme.White
import timber.log.Timber

@Composable
fun ServicesScreen(
    modifier: Modifier = Modifier,
    viewModel: ServicesViewModel = hiltViewModel(),
    onLogOut: () -> Unit,
    onBackClicked: () -> Unit
) {

    val context = LocalContext.current
    val controller = LocalSoftwareKeyboardController.current

    LaunchedEffect(Unit) {
        viewModel.uiEvents.collect { event ->
            when (event) {
                is ServicesViewModel.UiEvent.ShowToast -> {
                    Toast.makeText(context, event.message, Toast.LENGTH_SHORT).show()
                }
                is ServicesViewModel.UiEvent.Success -> {

                }

                is ServicesViewModel.UiEvent.GoHome -> {
                }
                is ServicesViewModel.UiEvent.LogOut -> {
                    onLogOut.invoke()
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
                title = "Services",
                icon = painterResource(R.drawable.arrow_back)
            ) {
                onBackClicked.invoke() //TODO Handle This
            }
        },
        bottomBar = {
            Row(modifier = Modifier.background(color = White).fillMaxWidth()) {
                Text("Powered by WayaPOS")
            }
        }
    ) { innerPadding ->
        Box(modifier = Modifier.padding(innerPadding)) {
            LazyColumn {
                items(viewModel.servicesList) { model ->
                    ServicesItem(
                        model,
                        modifier = Modifier,
                    ) {
                        when(model.category) {
                            ServicesCategory.KEY_EXCHANGE -> {

                            }
                            ServicesCategory.LOGOUT -> {
                                Timber.d("")
                                viewModel.performLogout()
                            }
                            ServicesCategory.POS_PIN -> {

                            }
                        }
                    }
                }
            }
        }
    }
}