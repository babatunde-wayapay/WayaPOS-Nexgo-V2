package com.nexgo.wayapos.presentation.fundtransfer

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import com.nexgo.wayapos.R
import com.nexgo.wayapos.presentation.components.WayaAppBar
import com.nexgo.wayapos.presentation.fundtransfer.model.FundTransferCategory
import com.nexgo.wayapos.presentation.fundtransfer.section.FundTransferItem
import com.nexgo.wayapos.ui.theme.White

@Composable
fun FundTransferScreen(
    modifier: Modifier = Modifier,
    viewModel: FundTransferViewModel = hiltViewModel(),
    goToWayaBank: () -> Unit,
    goToInterBank: () -> Unit,
    onBackClicked: () -> Unit
) {
    LaunchedEffect(Unit) {
        viewModel.getCommercialBanks()
    }
    Scaffold(
        modifier = modifier
            .background(color = White)
            .fillMaxSize(),
        topBar = {
            WayaAppBar(
                modifier = Modifier.background(color = White),
                title = "Fund Transfer",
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
        Column(
            modifier = Modifier.fillMaxSize().padding(innerPadding)
        ) {
            Text(
                modifier = Modifier
                    .padding(horizontal = 16.dp, vertical = 16.dp),
                text = "What bank would you like to transfer fund to?",
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onBackground
            )
            LazyColumn {
                items(viewModel.fundTransferList) { model ->
                    FundTransferItem(
                        model,
                        modifier = Modifier,
                    ) {
                        when(model.category) {
                            FundTransferCategory.WAYA_BANK -> goToWayaBank.invoke()
                            FundTransferCategory.COMMERCIAL_BANKS -> goToInterBank.invoke()
                        }
                    }
                }
            }
        }
    }
}