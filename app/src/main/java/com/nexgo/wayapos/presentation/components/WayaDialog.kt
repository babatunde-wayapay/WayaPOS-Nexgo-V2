package com.nexgo.wayapos.presentation.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.wrapContentSize
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Card
import androidx.compose.material3.Divider
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.nexgo.wayapos.presentation.components.model.WaysDialogModel
import com.nexgo.wayapos.presentation.eod.section.formatAmount
import com.nexgo.wayapos.data.remote.model.billpayment.AirtimeProvider
import com.nexgo.wayapos.data.remote.model.billpayment.AvailablePricingOption
import com.nexgo.wayapos.data.remote.model.billpayment.BettingProvider
import com.nexgo.wayapos.data.remote.model.billpayment.CableTvBouquet
import com.nexgo.wayapos.data.remote.model.billpayment.CableTvProvider
import com.nexgo.wayapos.data.remote.model.billpayment.DataBundle
import com.nexgo.wayapos.data.remote.model.billpayment.DataProvider
import com.nexgo.wayapos.data.remote.model.billpayment.EPinBundle
import com.nexgo.wayapos.data.remote.model.billpayment.EPinProvider
import com.nexgo.wayapos.data.remote.model.billpayment.ElectricityProvider
import com.nexgo.wayapos.data.remote.model.fundtransfer.transfer.CommercialBank
import com.nexgo.wayapos.ui.theme.WayaOrange

@Composable
fun WayaDialog(
    modifier: Modifier = Modifier,
    model: WaysDialogModel,
    onDismissRequest: () -> Unit,
    onConfirmation: (() -> Unit)? = null,
    onBankSelected: ((CommercialBank) -> Unit)? = null,
    onAirtimeProviderSelected: ((AirtimeProvider) -> Unit)? = null,
    onDataProviderSelected: ((DataProvider) -> Unit)? = null,
    onDataBundleSelected: ((DataBundle) -> Unit)? = null,
    onElectricityProviderSelected: ((ElectricityProvider) -> Unit)? = null,
    onCableProviderSelected: ((CableTvProvider) -> Unit)? = null,
    onCableBouquetSelected: ((CableTvBouquet) -> Unit)? = null,
    onCableBouquetPriceSelected: ((AvailablePricingOption) -> Unit)? = null,
    onBettingProviderSelected: ((BettingProvider) -> Unit)? = null,
    onEPinProviderSelected: ((EPinProvider) -> Unit)? = null,
    onEPinBundleSelected: ((EPinBundle) -> Unit)? = null,
) {
    Dialog(
        onDismissRequest = {
            onDismissRequest()
        },
        properties = DialogProperties()
    ) {
        when(model) {
            is WaysDialogModel.CommercialBanksDialog -> {
                var searchQuery by rememberSaveable { mutableStateOf("") }
                val context = LocalContext.current
                val controller = LocalSoftwareKeyboardController.current

                val filteredItems = remember(model.banks, searchQuery) {
                    if (searchQuery.isBlank()) {
                        model.banks
                    } else {
                        model.banks.filter {
                            it.name?.contains(searchQuery, ignoreCase = true) == true
                        }
                    }
                }

                Card(
                    modifier = modifier
                        .fillMaxWidth()
                        .wrapContentSize()
                        .padding(16.dp),
                    shape = RoundedCornerShape(16.dp),
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(color = Color.White),
                    ) {
                        Text(
                            text = "Select Account Bank",
                            style = TextStyle.Default.copy(fontWeight = FontWeight.SemiBold, fontSize = 14.sp),
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
                        )
                        OutlinedTextField(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 8.dp),
                            value = searchQuery,
                            onValueChange = { newText ->
                                searchQuery = newText
                            },
                            placeholder = {
                                Text("Search Bank", fontSize = 14.sp)
                            },
                            maxLines = 1,
                            colors = OutlinedTextFieldDefaults.colors(
                                unfocusedBorderColor = WayaOrange
                            ),
                            leadingIcon = {
                                Icon(
                                    imageVector = Icons.Default.Search,
                                    contentDescription = "Search Icon"
                                )
                            },
                            textStyle = TextStyle(fontSize = 14.sp),
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Text, imeAction = ImeAction.Done),
                            keyboardActions = KeyboardActions(onDone = { controller?.hide() })
                        )

                        LazyColumn (modifier = Modifier.weight(0.8f)){
                            if (filteredItems.isEmpty() && searchQuery.isNotBlank()) {
                                // Show a message if no results are found
                                item {
                                    Text(
                                        text = "No results found for \"$searchQuery\"",
                                        modifier = Modifier.padding(16.dp)
                                    )
                                }
                            } else {
                                items(filteredItems) { bank ->
                                    bank.name?.let {
                                        ListItemRow(bank.name) {
                                            onBankSelected?.invoke(bank)
                                        }
                                    }
                                }
                            }
                        }
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .weight(0.2f),
                            horizontalArrangement = Arrangement.End,
                        ) {
                            TextButton(
                                onClick = { onDismissRequest() },
                                modifier = Modifier.padding(4.dp),
                            ) {
                                Text("Dismiss")
                            }
                        }
                    }
                }
            }
            is WaysDialogModel.AirtimeProvidersDialog -> {
                var searchQuery by rememberSaveable { mutableStateOf("") }
                val context = LocalContext.current
                val controller = LocalSoftwareKeyboardController.current

                val filteredItems = remember(model.providers, searchQuery) {
                    if (searchQuery.isBlank()) {
                        model.providers
                    } else {
                        model.providers.filter {
                            it.name?.contains(searchQuery, ignoreCase = true) == true
                        }
                    }
                }

                Card(
                    modifier = modifier
                        .fillMaxWidth()
                        .wrapContentSize()
                        .padding(16.dp),
                    shape = RoundedCornerShape(16.dp),
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(color = Color.White),
                    ) {
                        Text(
                            text = "Select Network Provider",
                            style = TextStyle.Default.copy(fontWeight = FontWeight.SemiBold, fontSize = 14.sp),
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
                        )
                        OutlinedTextField(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 8.dp),
                            value = searchQuery,
                            onValueChange = { newText ->
                                searchQuery = newText
                            },
                            placeholder = {
                                Text("Search Network Providers", fontSize = 14.sp)
                            },
                            maxLines = 1,
                            colors = OutlinedTextFieldDefaults.colors(
                                unfocusedBorderColor = WayaOrange
                            ),
                            leadingIcon = {
                                Icon(
                                    imageVector = Icons.Default.Search,
                                    contentDescription = "Search Icon"
                                )
                            },
                            textStyle = TextStyle(fontSize = 14.sp),
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Text, imeAction = ImeAction.Done),
                            keyboardActions = KeyboardActions(onDone = { controller?.hide() })
                        )

                        LazyColumn (modifier = Modifier.weight(0.8f)){
                            if (filteredItems.isEmpty() && searchQuery.isNotBlank()) {
                                // Show a message if no results are found
                                item {
                                    Text(
                                        text = "No results found for \"$searchQuery\"",
                                        modifier = Modifier.padding(16.dp)
                                    )
                                }
                            } else {
                                items(filteredItems) { provider ->
                                    provider.name?.let {
                                        ListItemRow(provider.name) {
                                            onAirtimeProviderSelected?.invoke(provider)
                                        }
                                    }
                                }
                            }
                        }
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .weight(0.2f),
                            horizontalArrangement = Arrangement.End,
                        ) {
                            TextButton(
                                onClick = { onDismissRequest() },
                                modifier = Modifier.padding(4.dp),
                            ) {
                                Text("Dismiss")
                            }
                        }
                    }
                }
            }
            is WaysDialogModel.DataProvidersDialog -> {
                var searchQuery by rememberSaveable { mutableStateOf("") }
                val context = LocalContext.current
                val controller = LocalSoftwareKeyboardController.current

                val filteredItems = remember(model.providers, searchQuery) {
                    if (searchQuery.isBlank()) {
                        model.providers
                    } else {
                        model.providers.filter {
                            it.name?.contains(searchQuery, ignoreCase = true) == true
                        }
                    }
                }

                Card(
                    modifier = modifier
                        .fillMaxWidth()
                        .wrapContentSize()
                        .padding(16.dp),
                    shape = RoundedCornerShape(16.dp),
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(color = Color.White),
                    ) {
                        Text(
                            text = "Select Network Data Provider",
                            style = TextStyle.Default.copy(fontWeight = FontWeight.SemiBold, fontSize = 14.sp),
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
                        )
                        OutlinedTextField(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 8.dp),
                            value = searchQuery,
                            onValueChange = { newText ->
                                searchQuery = newText
                            },
                            placeholder = {
                                Text("Search Network Providers", fontSize = 14.sp)
                            },
                            maxLines = 1,
                            colors = OutlinedTextFieldDefaults.colors(
                                unfocusedBorderColor = WayaOrange
                            ),
                            leadingIcon = {
                                Icon(
                                    imageVector = Icons.Default.Search,
                                    contentDescription = "Search Icon"
                                )
                            },
                            textStyle = TextStyle(fontSize = 14.sp),
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Text, imeAction = ImeAction.Done),
                            keyboardActions = KeyboardActions(onDone = { controller?.hide() })
                        )

                        LazyColumn (modifier = Modifier.weight(0.8f)){
                            if (filteredItems.isEmpty() && searchQuery.isNotBlank()) {
                                // Show a message if no results are found
                                item {
                                    Text(
                                        text = "No results found for \"$searchQuery\"",
                                        modifier = Modifier.padding(16.dp)
                                    )
                                }
                            } else {
                                items(filteredItems) { provider ->
                                    provider.name?.let {
                                        ListItemRow(provider.name) {
                                            onDataProviderSelected?.invoke(provider)
                                        }
                                    }
                                }
                            }
                        }
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .weight(0.2f),
                            horizontalArrangement = Arrangement.End,
                        ) {
                            TextButton(
                                onClick = { onDismissRequest() },
                                modifier = Modifier.padding(4.dp),
                            ) {
                                Text("Dismiss")
                            }
                        }
                    }
                }
            }

            is WaysDialogModel.DataBundlesDialog -> {
                var searchQuery by rememberSaveable { mutableStateOf("") }
                val context = LocalContext.current
                val controller = LocalSoftwareKeyboardController.current

                val filteredItems = remember(model.providers, searchQuery) {
                    if (searchQuery.isBlank()) {
                        model.providers
                    } else {
                        model.providers.filter {
                            it.name?.contains(searchQuery, ignoreCase = true) == true
                        }
                    }
                }

                Card(
                    modifier = modifier
                        .fillMaxWidth()
                        .wrapContentSize()
                        .padding(16.dp),
                    shape = RoundedCornerShape(16.dp),
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(color = Color.White),
                    ) {
                        Text(
                            text = "Select Data Bundle",
                            style = TextStyle.Default.copy(fontWeight = FontWeight.SemiBold, fontSize = 14.sp),
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
                        )
                        OutlinedTextField(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 8.dp),
                            value = searchQuery,
                            onValueChange = { newText ->
                                searchQuery = newText
                            },
                            placeholder = {
                                Text("Search Data Bundle", fontSize = 14.sp)
                            },
                            maxLines = 1,
                            colors = OutlinedTextFieldDefaults.colors(
                                unfocusedBorderColor = WayaOrange
                            ),
                            leadingIcon = {
                                Icon(
                                    imageVector = Icons.Default.Search,
                                    contentDescription = "Search Icon"
                                )
                            },
                            textStyle = TextStyle(fontSize = 14.sp),
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Text, imeAction = ImeAction.Done),
                            keyboardActions = KeyboardActions(onDone = { controller?.hide() })
                        )

                        LazyColumn (modifier = Modifier.weight(0.8f)){
                            if (filteredItems.isEmpty() && searchQuery.isNotBlank()) {
                                // Show a message if no results are found
                                item {
                                    Text(
                                        text = "No results found for \"$searchQuery\"",
                                        modifier = Modifier.padding(16.dp)
                                    )
                                }
                            } else {
                                items(filteredItems) { provider ->
                                    provider.name?.let {
                                        ListItemRow("${provider.name} : ${formatAmount(provider.price ?: 0.00)}") {
                                            onDataBundleSelected?.invoke(provider)
                                        }
                                    }
                                }
                            }
                        }
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .weight(0.2f),
                            horizontalArrangement = Arrangement.End,
                        ) {
                            TextButton(
                                onClick = { onDismissRequest() },
                                modifier = Modifier.padding(4.dp),
                            ) {
                                Text("Dismiss")
                            }
                        }
                    }
                }
            }
            is WaysDialogModel.ElectricityProvidersDialog -> {
                var searchQuery by rememberSaveable { mutableStateOf("") }
                val context = LocalContext.current
                val controller = LocalSoftwareKeyboardController.current

                val filteredItems = remember(model.providers, searchQuery) {
                    if (searchQuery.isBlank()) {
                        model.providers
                    } else {
                        model.providers.filter {
                            it.name?.contains(searchQuery, ignoreCase = true) == true
                        }
                    }
                }

                Card(
                    modifier = modifier
                        .fillMaxWidth()
                        .wrapContentSize()
                        .padding(16.dp),
                    shape = RoundedCornerShape(16.dp),
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(color = Color.White),
                    ) {
                        Text(
                            text = "Select Electricity Provider",
                            style = TextStyle.Default.copy(fontWeight = FontWeight.SemiBold, fontSize = 14.sp),
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
                        )
                        OutlinedTextField(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 8.dp),
                            value = searchQuery,
                            onValueChange = { newText ->
                                searchQuery = newText
                            },
                            placeholder = {
                                Text("Search Data Bundle", fontSize = 14.sp)
                            },
                            maxLines = 1,
                            colors = OutlinedTextFieldDefaults.colors(
                                unfocusedBorderColor = WayaOrange
                            ),
                            leadingIcon = {
                                Icon(
                                    imageVector = Icons.Default.Search,
                                    contentDescription = "Search Icon"
                                )
                            },
                            textStyle = TextStyle(fontSize = 14.sp),
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Text, imeAction = ImeAction.Done),
                            keyboardActions = KeyboardActions(onDone = { controller?.hide() })
                        )

                        LazyColumn (modifier = Modifier.weight(0.8f)){
                            if (filteredItems.isEmpty() && searchQuery.isNotBlank()) {
                                // Show a message if no results are found
                                item {
                                    Text(
                                        text = "No results found for \"$searchQuery\"",
                                        modifier = Modifier.padding(16.dp)
                                    )
                                }
                            } else {
                                items(filteredItems) { provider ->
                                    provider.name?.let {
                                        ListItemRow(provider.name) {
                                            onElectricityProviderSelected?.invoke(provider)
                                        }
                                    }
                                }
                            }
                        }
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .weight(0.2f),
                            horizontalArrangement = Arrangement.End,
                        ) {
                            TextButton(
                                onClick = { onDismissRequest() },
                                modifier = Modifier.padding(4.dp),
                            ) {
                                Text("Dismiss")
                            }
                        }
                    }
                }
            }
            is WaysDialogModel.CableProvidersDialog -> {
                var searchQuery by rememberSaveable { mutableStateOf("") }
                val context = LocalContext.current
                val controller = LocalSoftwareKeyboardController.current

                val filteredItems = remember(model.providers, searchQuery) {
                    if (searchQuery.isBlank()) {
                        model.providers
                    } else {
                        model.providers.filter {
                            it.name?.contains(searchQuery, ignoreCase = true) == true
                        }
                    }
                }

                Card(
                    modifier = modifier
                        .fillMaxWidth()
                        .wrapContentSize()
                        .padding(16.dp),
                    shape = RoundedCornerShape(16.dp),
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(color = Color.White),
                    ) {
                        Text(
                            text = "Select Cable Provider",
                            style = TextStyle.Default.copy(fontWeight = FontWeight.SemiBold, fontSize = 14.sp),
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
                        )
                        OutlinedTextField(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 8.dp),
                            value = searchQuery,
                            onValueChange = { newText ->
                                searchQuery = newText
                            },
                            placeholder = {
                                Text("Search Cable Provider", fontSize = 14.sp)
                            },
                            maxLines = 1,
                            colors = OutlinedTextFieldDefaults.colors(
                                unfocusedBorderColor = WayaOrange
                            ),
                            leadingIcon = {
                                Icon(
                                    imageVector = Icons.Default.Search,
                                    contentDescription = "Search Icon"
                                )
                            },
                            textStyle = TextStyle(fontSize = 14.sp),
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Text, imeAction = ImeAction.Done),
                            keyboardActions = KeyboardActions(onDone = { controller?.hide() })
                        )

                        LazyColumn (modifier = Modifier.weight(0.8f)){
                            if (filteredItems.isEmpty() && searchQuery.isNotBlank()) {
                                // Show a message if no results are found
                                item {
                                    Text(
                                        text = "No results found for \"$searchQuery\"",
                                        modifier = Modifier.padding(16.dp)
                                    )
                                }
                            } else {
                                items(filteredItems) { provider ->
                                    provider.name?.let {
                                        ListItemRow(provider.name) {
                                            onCableProviderSelected?.invoke(provider)
                                        }
                                    }
                                }
                            }
                        }
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .weight(0.2f),
                            horizontalArrangement = Arrangement.End,
                        ) {
                            TextButton(
                                onClick = { onDismissRequest() },
                                modifier = Modifier.padding(4.dp),
                            ) {
                                Text("Dismiss")
                            }
                        }
                    }
                }
            }
            is WaysDialogModel.CableBouquetDialog -> {
                var searchQuery by rememberSaveable { mutableStateOf("") }
                val context = LocalContext.current
                val controller = LocalSoftwareKeyboardController.current

                val filteredItems = remember(model.bouquets, searchQuery) {
                    if (searchQuery.isBlank()) {
                        model.bouquets
                    } else {
                        model.bouquets.filter {
                            it.name?.contains(searchQuery, ignoreCase = true) == true
                        }
                    }
                }

                Card(
                    modifier = modifier
                        .fillMaxWidth()
                        .wrapContentSize()
                        .padding(16.dp),
                    shape = RoundedCornerShape(16.dp),
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(color = Color.White),
                    ) {
                        Text(
                            text = "Select Cable Bouquet",
                            style = TextStyle.Default.copy(fontWeight = FontWeight.SemiBold, fontSize = 14.sp),
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
                        )
                        OutlinedTextField(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 8.dp),
                            value = searchQuery,
                            onValueChange = { newText ->
                                searchQuery = newText
                            },
                            placeholder = {
                                Text("Search Cable Bouquet", fontSize = 14.sp)
                            },
                            maxLines = 1,
                            colors = OutlinedTextFieldDefaults.colors(
                                unfocusedBorderColor = WayaOrange
                            ),
                            leadingIcon = {
                                Icon(
                                    imageVector = Icons.Default.Search,
                                    contentDescription = "Search Icon"
                                )
                            },
                            textStyle = TextStyle(fontSize = 14.sp),
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Text, imeAction = ImeAction.Done),
                            keyboardActions = KeyboardActions(onDone = { controller?.hide() })
                        )

                        LazyColumn (modifier = Modifier.weight(0.8f)){
                            if (filteredItems.isEmpty() && searchQuery.isNotBlank()) {
                                // Show a message if no results are found
                                item {
                                    Text(
                                        text = "No results found for \"$searchQuery\"",
                                        modifier = Modifier.padding(16.dp)
                                    )
                                }
                            } else {
                                items(filteredItems) { provider ->
                                    provider.name?.let {
                                        ListItemRow(provider.name) {
                                            onCableBouquetSelected?.invoke(provider)
                                        }
                                    }
                                }
                            }
                        }
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .weight(0.2f),
                            horizontalArrangement = Arrangement.End,
                        ) {
                            TextButton(
                                onClick = { onDismissRequest() },
                                modifier = Modifier.padding(4.dp),
                            ) {
                                Text("Dismiss")
                            }
                        }
                    }
                }
            }
            is WaysDialogModel.CableBouquetPriceDialog -> {
                var searchQuery by rememberSaveable { mutableStateOf("") }
                val context = LocalContext.current
                val controller = LocalSoftwareKeyboardController.current

                Card(
                    modifier = modifier
                        .fillMaxWidth()
                        .wrapContentSize()
                        .padding(16.dp),
                    shape = RoundedCornerShape(16.dp),
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(color = Color.White),
                    ) {
                        Text(
                            text = "Select Price Option",
                            style = TextStyle.Default.copy(fontWeight = FontWeight.SemiBold, fontSize = 14.sp),
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
                        )

                        LazyColumn (modifier = Modifier.weight(0.8f)){
                            items(model.prices) { priceOption ->
                                if (priceOption.monthsPaidFor == 1) {
                                    val price = "N${formatAmount(priceOption.price?.toDouble() ?: 0.0)} for 1 Month"
                                    ListItemRow(price) {
                                        onCableBouquetPriceSelected?.invoke(priceOption)
                                    }
                                } else {
                                    val price = "N${formatAmount(priceOption.price?.toDouble() ?: 0.0)} for ${priceOption.monthsPaidFor} " +
                                            "Months"
                                    ListItemRow(price) {
                                        onCableBouquetPriceSelected?.invoke(priceOption)
                                    }
                                }
                            }
                        }
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .weight(0.2f),
                            horizontalArrangement = Arrangement.End,
                        ) {
                            TextButton(
                                onClick = { onDismissRequest() },
                                modifier = Modifier.padding(4.dp),
                            ) {
                                Text("Dismiss")
                            }
                        }
                    }
                }
            }
            is WaysDialogModel.BettingProvidersDialog -> {
                var searchQuery by rememberSaveable { mutableStateOf("") }
                val context = LocalContext.current
                val controller = LocalSoftwareKeyboardController.current

                val filteredItems = remember(model.providers, searchQuery) {
                    if (searchQuery.isBlank()) {
                        model.providers
                    } else {
                        model.providers.filter {
                            it.name?.contains(searchQuery, ignoreCase = true) == true
                        }
                    }
                }

                Card(
                    modifier = modifier
                        .fillMaxWidth()
                        .wrapContentSize()
                        .padding(16.dp),
                    shape = RoundedCornerShape(16.dp),
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(color = Color.White),
                    ) {
                        Text(
                            text = "Select Betting Provider",
                            style = TextStyle.Default.copy(fontWeight = FontWeight.SemiBold, fontSize = 14.sp),
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
                        )
                        OutlinedTextField(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 8.dp),
                            value = searchQuery,
                            onValueChange = { newText ->
                                searchQuery = newText
                            },
                            placeholder = {
                                Text("Search Betting Provider", fontSize = 14.sp)
                            },
                            maxLines = 1,
                            colors = OutlinedTextFieldDefaults.colors(
                                unfocusedBorderColor = WayaOrange
                            ),
                            leadingIcon = {
                                Icon(
                                    imageVector = Icons.Default.Search,
                                    contentDescription = "Search Icon"
                                )
                            },
                            textStyle = TextStyle(fontSize = 14.sp),
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Text, imeAction = ImeAction.Done),
                            keyboardActions = KeyboardActions(onDone = { controller?.hide() })
                        )

                        LazyColumn (modifier = Modifier.weight(0.8f)){
                            if (filteredItems.isEmpty() && searchQuery.isNotBlank()) {
                                // Show a message if no results are found
                                item {
                                    Text(
                                        text = "No results found for \"$searchQuery\"",
                                        modifier = Modifier.padding(16.dp)
                                    )
                                }
                            } else {
                                items(filteredItems) { provider ->
                                    provider.name?.let {
                                        ListItemRow(provider.name) {
                                            onBettingProviderSelected?.invoke(provider)
                                        }
                                    }
                                }
                            }
                        }
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .weight(0.2f),
                            horizontalArrangement = Arrangement.End,
                        ) {
                            TextButton(
                                onClick = { onDismissRequest() },
                                modifier = Modifier.padding(4.dp),
                            ) {
                                Text("Dismiss")
                            }
                        }
                    }
                }
            }
            is WaysDialogModel.EPinProvidersDialog -> {
                var searchQuery by rememberSaveable { mutableStateOf("") }
                val context = LocalContext.current
                val controller = LocalSoftwareKeyboardController.current

                val filteredItems = remember(model.providers, searchQuery) {
                    if (searchQuery.isBlank()) {
                        model.providers
                    } else {
                        model.providers.filter {
                            it.name?.contains(searchQuery, ignoreCase = true) == true
                        }
                    }
                }

                Card(
                    modifier = modifier
                        .fillMaxWidth()
                        .wrapContentSize()
                        .padding(16.dp),
                    shape = RoundedCornerShape(16.dp),
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(color = Color.White),
                    ) {
                        Text(
                            text = "Select E-Pin Provider",
                            style = TextStyle.Default.copy(fontWeight = FontWeight.SemiBold, fontSize = 14.sp),
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
                        )
                        OutlinedTextField(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 8.dp),
                            value = searchQuery,
                            onValueChange = { newText ->
                                searchQuery = newText
                            },
                            placeholder = {
                                Text("Search E-Pin Provider", fontSize = 14.sp)
                            },
                            maxLines = 1,
                            colors = OutlinedTextFieldDefaults.colors(
                                unfocusedBorderColor = WayaOrange
                            ),
                            leadingIcon = {
                                Icon(
                                    imageVector = Icons.Default.Search,
                                    contentDescription = "Search Icon"
                                )
                            },
                            textStyle = TextStyle(fontSize = 14.sp),
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Text, imeAction = ImeAction.Done),
                            keyboardActions = KeyboardActions(onDone = { controller?.hide() })
                        )

                        LazyColumn (modifier = Modifier.weight(0.8f)){
                            if (filteredItems.isEmpty() && searchQuery.isNotBlank()) {
                                // Show a message if no results are found
                                item {
                                    Text(
                                        text = "No results found for \"$searchQuery\"",
                                        modifier = Modifier.padding(16.dp)
                                    )
                                }
                            } else {
                                items(filteredItems) { provider ->
                                    provider.name?.let {
                                        ListItemRow(provider.name) {
                                            onEPinProviderSelected?.invoke(provider)
                                        }
                                    }
                                }
                            }
                        }
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .weight(0.2f),
                            horizontalArrangement = Arrangement.End,
                        ) {
                            TextButton(
                                onClick = { onDismissRequest() },
                                modifier = Modifier.padding(4.dp),
                            ) {
                                Text("Dismiss")
                            }
                        }
                    }
                }
            }
            is WaysDialogModel.EPinBundlesDialog -> {
                var searchQuery by rememberSaveable { mutableStateOf("") }
                val context = LocalContext.current
                val controller = LocalSoftwareKeyboardController.current

                Card(
                    modifier = modifier
                        .fillMaxWidth()
                        .wrapContentSize()
                        .padding(16.dp),
                    shape = RoundedCornerShape(16.dp),
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(color = Color.White),
                    ) {
                        Text(
                            text = "Select E-Pin Bundle",
                            style = TextStyle.Default.copy(fontWeight = FontWeight.SemiBold, fontSize = 14.sp),
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
                        )
                        LazyColumn (modifier = Modifier.weight(0.8f)){
                            items(model.providers) { bundle ->
                                val price = "${bundle.description} for N${formatAmount(bundle.amount?.toDouble() ?: 0.0)}"
                                ListItemRow(price) {
                                    onEPinBundleSelected?.invoke(bundle)
                                }
                            }
                        }
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .weight(0.2f),
                            horizontalArrangement = Arrangement.End,
                        ) {
                            TextButton(
                                onClick = { onDismissRequest() },
                                modifier = Modifier.padding(4.dp),
                            ) {
                                Text("Dismiss")
                            }
                        }
                    }
                }
            }

        }

    }
}

@Composable
fun ListItemRow(text: String, onItemClicked: () -> Unit) {
    Text(
        text = text,
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 12.dp, horizontal = 16.dp)
            .clickable(onClick = { onItemClicked.invoke() })
        ,
        fontSize = 18.sp
    )
    Divider(color = WayaOrange, thickness = 0.5.dp)
}