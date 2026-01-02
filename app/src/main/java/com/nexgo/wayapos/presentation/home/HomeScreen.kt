package com.nexgo.wayapos.presentation.home

import android.Manifest
import android.content.Context
import android.content.Intent
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.wrapContentSize
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import com.nexgo.wayapos.R
import com.nexgo.wayapos.presentation.eod.section.formatAmount
import com.nexgo.wayapos.presentation.home.model.HomeScreenUiState
import com.nexgo.wayapos.presentation.home.model.MenuCategory
import com.nexgo.wayapos.presentation.home.section.MenuItem
import com.nexgo.wayapos.service.MqttTransactionService
import com.nexgo.wayapos.ui.theme.WayaOrangeLight
import com.nexgo.wayapos.ui.theme.White


@Composable
fun HomeScreen(
    viewModel: HomeViewModel = hiltViewModel(),
    modifier: Modifier = Modifier,
    onButtonClicked: (String) -> Unit,
    onMenuItemClicked:(MenuCategory) -> Unit,
) {
    val state = viewModel.homeScreenUiState.value

    val context = LocalContext.current

    // 1. Permission Launcher for Android 13+
    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { isGranted ->
        if (isGranted) {
            startMqttService(context)
        }
    }

    LaunchedEffect(Unit) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            // Request permission (if granted, it calls startMqttService)
            permissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
        } else {
            // No runtime permission needed for older versions
            startMqttService(context)
        }
        viewModel.getAccountBalance()

    }



    Column(
        modifier = modifier.fillMaxSize().padding(horizontal = 16.dp),
    ) {
        Image(
            painter = painterResource(R.drawable.wayaposlogoend),
            contentDescription = "Waya POS Logo",
            alignment = Alignment.Center,
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(modifier = Modifier.height(16.dp))
        Text(text = "Hello, WayaPos Customer")
        Spacer(modifier = Modifier.height(8.dp))
        Card(modifier = Modifier.wrapContentSize().fillMaxWidth().background(
            color = Color.Unspecified,
            shape = RoundedCornerShape(8.dp)
        ), colors = CardDefaults.cardColors().copy(containerColor = WayaOrangeLight
        )) {
            Row(
                modifier = Modifier.padding(8.dp), verticalAlignment = Alignment.CenterVertically
            ) {
                when(state) {
                    is HomeScreenUiState.Loading -> {
                        Column {
                            Text(text = "Available Balance", color = White, fontSize = 10.sp)
                            CircularProgressIndicator(modifier = Modifier.size(16.dp))
                        }
                    }
                    is HomeScreenUiState.AccountDetails -> {
                        Column {
                            Text(text = "Available Balance", color = White, fontSize = 10.sp)
                            Text(text = "₦${formatAmount(state.accountBalance.toDouble())}", color = White, fontSize = 18.sp)
                        }
                    }
                }

                Spacer(modifier = Modifier.weight(1f))
                Row (verticalAlignment = Alignment.CenterVertically){
                    Text(text = "History", color = White, fontSize = 14.sp)
                    Icon(
                        painter = painterResource(R.drawable.arrow_forward_24px),
                        contentDescription = null,
                        tint = White,
                        modifier = Modifier.size(16.dp)
                    )
                }
            }
        }
        Spacer(modifier = Modifier.height(8.dp))
        Text(text = "Menu", fontSize = 16.sp, fontWeight = FontWeight.Bold)
        LazyVerticalGrid(columns = GridCells.Fixed(2), verticalArrangement = Arrangement.spacedBy(8.dp), horizontalArrangement =
            Arrangement.spacedBy(8.dp)) {
            itemsIndexed(viewModel.menuList) { index, model ->
                MenuItem(
                    model = model,
                ) {
                    onMenuItemClicked.invoke(model.category)
                }
            }
        }
    }
}

/**
 * Helper function to launch the foreground service
 */
private fun startMqttService(context: Context) {
    val intent = Intent(context, MqttTransactionService::class.java)
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
        context.startForegroundService(intent)
    } else {
        context.startService(intent)
    }
}

@Preview(showBackground = true)
@Composable
fun HomeScreenPreview(){
    HomeScreen(onButtonClicked = {}, onMenuItemClicked = {})
}