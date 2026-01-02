package com.nexgo.wayapos.presentation.billpayment

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.itemsIndexed
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import com.nexgo.wayapos.R

import com.nexgo.wayapos.presentation.billpayment.model.BillsCategory
import com.nexgo.wayapos.presentation.billpayment.section.BillsItem
import com.nexgo.wayapos.presentation.components.WayaAppBar
import com.nexgo.wayapos.ui.theme.White

@Composable
fun BillPaymentScreen(
    modifier: Modifier = Modifier,
    viewModel: BillPaymentViewModel = hiltViewModel(),
    onBackClicked: () -> Unit,
    onBillItemClicked: (BillsCategory) -> Unit
) {

    Scaffold(
        modifier = modifier
            .background(color = White)
            .fillMaxSize(),
        topBar = {
            WayaAppBar(
                modifier = Modifier.background(color = White),
                title = "Bills Payment",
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
            LazyVerticalGrid(columns = GridCells.Fixed(2), verticalArrangement = Arrangement.spacedBy(8.dp), horizontalArrangement =
                Arrangement.spacedBy(8.dp)) {
                itemsIndexed(viewModel.billsMenu) { index, model ->
                    BillsItem(
                        model = model,
                    ) {
                        onBillItemClicked.invoke(model.category)
                    }
                }
            }
        }
    }
}