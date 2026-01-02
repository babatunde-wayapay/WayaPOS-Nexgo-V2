package com.nexgo.wayapos.presentation.eod.section

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.nexgo.wayapos.presentation.eod.model.AirtimeDetails
import com.nexgo.wayapos.presentation.eod.model.BettingDetails
import com.nexgo.wayapos.presentation.eod.model.CableTvDetails
import com.nexgo.wayapos.presentation.eod.model.DataBillDetails
import com.nexgo.wayapos.presentation.eod.model.ElectricityDetails
import com.nexgo.wayapos.presentation.eod.model.EpinDetails
import com.nexgo.wayapos.ui.theme.WayaOrange

@Composable
fun BillsPaymentDetailsSection(
    showReprintButton: Boolean,
    modifier: Modifier = Modifier,
    airtimeDetails: AirtimeDetails? = null,
    dataBillDetails: DataBillDetails? = null,
    cableTvDetails: CableTvDetails? = null,
    electricityDetails: ElectricityDetails? = null,
    bettingDetails: BettingDetails? = null,
    epinDetails: EpinDetails? = null,
    onPrintButtonClicked: (() -> Unit)? = null
) {
    Column(modifier = modifier.fillMaxSize().verticalScroll(rememberScrollState())) {
        airtimeDetails?.let { airtimeDetails ->
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "AMOUNT",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onBackground,
                fontSize = 18.sp,
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "N${airtimeDetails.amount}",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onBackground,
                fontSize = 36.sp,
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(modifier = Modifier.height(8.dp))
            HorizontalDivider(thickness = 2.dp, modifier = Modifier.fillMaxWidth(), color = WayaOrange)
            Spacer(modifier = Modifier.height(16.dp))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(IntrinsicSize.Min),
            ) {
                Text("Network:", textAlign = TextAlign.Start)
                Spacer(modifier = Modifier.weight(1f))
                Text(airtimeDetails.network, textAlign = TextAlign.End, fontWeight = FontWeight.Bold)
            }
            Spacer(modifier = Modifier.height(16.dp))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(IntrinsicSize.Min),
            ) {
                Text("Phone Number:", textAlign = TextAlign.Start)
                Spacer(modifier = Modifier.weight(1f))
                Text(airtimeDetails.phoneNumber, textAlign = TextAlign.End, fontWeight = FontWeight.Bold)
            }
            Spacer(modifier = Modifier.height(16.dp))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(IntrinsicSize.Min),
            ) {
                Text("Name:", textAlign = TextAlign.Start)
                Spacer(modifier = Modifier.weight(1f))
                Text(airtimeDetails.customerName, textAlign = TextAlign.End, fontWeight = FontWeight.Bold)
            }
            Spacer(modifier = Modifier.height(16.dp))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(IntrinsicSize.Min),
            ) {
                Text("Date/Time:", textAlign = TextAlign.Start)
                Spacer(modifier = Modifier.weight(1f))
                Text(airtimeDetails.dateTime, textAlign = TextAlign.End, fontWeight = FontWeight.Bold)
            }
            Spacer(modifier = Modifier.height(16.dp))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(IntrinsicSize.Min),
            ) {
                Text("Reference:", textAlign = TextAlign.Start)
                Spacer(modifier = Modifier.weight(1f))
                Text(airtimeDetails.reference, textAlign = TextAlign.End, fontWeight = FontWeight.Bold)
            }
            Spacer(modifier = Modifier.height(16.dp))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(IntrinsicSize.Min),
            ) {
                Text("Status:", textAlign = TextAlign.Start)
                Spacer(modifier = Modifier.weight(1f))
                Text(airtimeDetails.status, textAlign = TextAlign.End, fontWeight = FontWeight.Bold)
            }
        }
        dataBillDetails?.let { dataBillDetails ->
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "AMOUNT",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onBackground,
                fontSize = 18.sp,
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "N${dataBillDetails.amount}",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onBackground,
                fontSize = 36.sp,
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(modifier = Modifier.height(8.dp))
            HorizontalDivider(thickness = 2.dp, modifier = Modifier.fillMaxWidth(), color = WayaOrange)
            Spacer(modifier = Modifier.height(16.dp))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(IntrinsicSize.Min),
            ) {
                Text("Provider:", textAlign = TextAlign.Start)
                Spacer(modifier = Modifier.weight(1f))
                Text(dataBillDetails.provider, textAlign = TextAlign.End, fontWeight = FontWeight.Bold)
            }
            Spacer(modifier = Modifier.height(16.dp))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(IntrinsicSize.Min),
            ) {
                Text("Plan:", textAlign = TextAlign.Start)
                Spacer(modifier = Modifier.weight(1f))
                Text(dataBillDetails.dataPlan, textAlign = TextAlign.End, fontWeight = FontWeight.Bold)
            }
            Spacer(modifier = Modifier.height(16.dp))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(IntrinsicSize.Min),
            ) {
                Text("Phone Number:", textAlign = TextAlign.Start)
                Spacer(modifier = Modifier.weight(1f))
                Text(dataBillDetails.phoneNumber, textAlign = TextAlign.End, fontWeight = FontWeight.Bold)
            }
            Spacer(modifier = Modifier.height(16.dp))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(IntrinsicSize.Min),
            ) {
                Text("Name:", textAlign = TextAlign.Start)
                Spacer(modifier = Modifier.weight(1f))
                Text(dataBillDetails.customerName, textAlign = TextAlign.End, fontWeight = FontWeight.Bold)
            }
            Spacer(modifier = Modifier.height(16.dp))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(IntrinsicSize.Min),
            ) {
                Text("Date/Time:", textAlign = TextAlign.Start)
                Spacer(modifier = Modifier.weight(1f))
                Text(dataBillDetails.dateTime, textAlign = TextAlign.End, fontWeight = FontWeight.Bold)
            }
            Spacer(modifier = Modifier.height(16.dp))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(IntrinsicSize.Min),
            ) {
                Text("Reference:", textAlign = TextAlign.Start)
                Spacer(modifier = Modifier.weight(1f))
                Text(dataBillDetails.reference, textAlign = TextAlign.End, fontWeight = FontWeight.Bold)
            }
            Spacer(modifier = Modifier.height(16.dp))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(IntrinsicSize.Min),
            ) {
                Text("Status:", textAlign = TextAlign.Start)
                Spacer(modifier = Modifier.weight(1f))
                Text(dataBillDetails.status, textAlign = TextAlign.End, fontWeight = FontWeight.Bold)
            }
        }
        cableTvDetails?.let { cableTvDetails ->
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "AMOUNT",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onBackground,
                fontSize = 18.sp,
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "N${cableTvDetails.amount}",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onBackground,
                fontSize = 36.sp,
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(modifier = Modifier.height(8.dp))
            HorizontalDivider(thickness = 2.dp, modifier = Modifier.fillMaxWidth(), color = WayaOrange)
            Spacer(modifier = Modifier.height(16.dp))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(IntrinsicSize.Min),
            ) {
                Text("Provider:", textAlign = TextAlign.Start)
                Spacer(modifier = Modifier.weight(1f))
                Text(cableTvDetails.provider, textAlign = TextAlign.End, fontWeight = FontWeight.Bold)
            }
            Spacer(modifier = Modifier.height(16.dp))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(IntrinsicSize.Min),
            ) {
                Text("Bouquet:", textAlign = TextAlign.Start)
                Spacer(modifier = Modifier.weight(1f))
                Text(cableTvDetails.bouquet, textAlign = TextAlign.End, fontWeight = FontWeight.Bold)
            }
            Spacer(modifier = Modifier.height(16.dp))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(IntrinsicSize.Min),
            ) {
                Text("Price:", textAlign = TextAlign.Start)
                Spacer(modifier = Modifier.weight(1f))
                Text(cableTvDetails.priceOption, textAlign = TextAlign.End, fontWeight = FontWeight.Bold)
            }
            Spacer(modifier = Modifier.height(16.dp))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(IntrinsicSize.Min),
            ) {
                Text("Name:", textAlign = TextAlign.Start)
                Spacer(modifier = Modifier.weight(1f))
                Text(cableTvDetails.accountName, textAlign = TextAlign.End, fontWeight = FontWeight.Bold)
            }
            Spacer(modifier = Modifier.height(16.dp))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(IntrinsicSize.Min),
            ) {
                Text("Acct Number:", textAlign = TextAlign.Start)
                Spacer(modifier = Modifier.weight(1f))
                Text(cableTvDetails.accountNumber, textAlign = TextAlign.End, fontWeight = FontWeight.Bold)
            }
            Spacer(modifier = Modifier.height(16.dp))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(IntrinsicSize.Min),
            ) {
                Text("Date/Time:", textAlign = TextAlign.Start)
                Spacer(modifier = Modifier.weight(1f))
                Text(cableTvDetails.dateTime, textAlign = TextAlign.End, fontWeight = FontWeight.Bold)
            }
            Spacer(modifier = Modifier.height(16.dp))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(IntrinsicSize.Min),
            ) {
                Text("Reference:", textAlign = TextAlign.Start)
                Spacer(modifier = Modifier.weight(1f))
                Text(cableTvDetails.reference, textAlign = TextAlign.End, fontWeight = FontWeight.Bold)
            }
            Spacer(modifier = Modifier.height(16.dp))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(IntrinsicSize.Min),
            ) {
                Text("Status:", textAlign = TextAlign.Start)
                Spacer(modifier = Modifier.weight(1f))
                Text(cableTvDetails.status, textAlign = TextAlign.End, fontWeight = FontWeight.Bold)
            }
        }
        electricityDetails?.let { electricityDetails ->
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "AMOUNT",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onBackground,
                fontSize = 18.sp,
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "N${electricityDetails.amount}",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onBackground,
                fontSize = 36.sp,
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(modifier = Modifier.height(8.dp))
            HorizontalDivider(thickness = 2.dp, modifier = Modifier.fillMaxWidth(), color = WayaOrange)
            Spacer(modifier = Modifier.height(16.dp))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(IntrinsicSize.Min),
            ) {
                Text("Provider:", textAlign = TextAlign.Start)
                Spacer(modifier = Modifier.weight(1f))
                Text(electricityDetails.provider, textAlign = TextAlign.End, fontWeight = FontWeight.Bold)
            }
            Spacer(modifier = Modifier.height(16.dp))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(IntrinsicSize.Min),
            ) {
                Text("Name:", textAlign = TextAlign.Start)
                Spacer(modifier = Modifier.weight(1f))
                Text(electricityDetails.name, textAlign = TextAlign.End, fontWeight = FontWeight.Bold)
            }
            Spacer(modifier = Modifier.height(16.dp))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(IntrinsicSize.Min),
            ) {
                Text("Meter Number:", textAlign = TextAlign.Start)
                Spacer(modifier = Modifier.weight(1f))
                Text(electricityDetails.meterNumber, textAlign = TextAlign.End, fontWeight = FontWeight.Bold)
            }
            Spacer(modifier = Modifier.height(16.dp))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(IntrinsicSize.Min),
            ) {
                Text("Address:", textAlign = TextAlign.Start)
                Spacer(modifier = Modifier.weight(1f))
                Text(electricityDetails.address, textAlign = TextAlign.End, fontWeight = FontWeight.Bold)
            }
            Spacer(modifier = Modifier.height(16.dp))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(IntrinsicSize.Min),
            ) {
                Text("Units:", textAlign = TextAlign.Start)
                Spacer(modifier = Modifier.weight(1f))
                Text(electricityDetails.powerUnits, textAlign = TextAlign.End, fontWeight = FontWeight.Bold)
            }
            Spacer(modifier = Modifier.height(16.dp))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(IntrinsicSize.Min),
            ) {
                Text("Token:", textAlign = TextAlign.Start)
                Spacer(modifier = Modifier.weight(1f))
                Text(electricityDetails.tokenCode, textAlign = TextAlign.End, fontWeight = FontWeight.Bold)
            }
            Spacer(modifier = Modifier.height(16.dp))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(IntrinsicSize.Min),
            ) {
                Text("Date/Time:", textAlign = TextAlign.Start)
                Spacer(modifier = Modifier.weight(1f))
                Text(electricityDetails.dateTime, textAlign = TextAlign.End, fontWeight = FontWeight.Bold)
            }
            Spacer(modifier = Modifier.height(16.dp))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(IntrinsicSize.Min),
            ) {
                Text("Reference:", textAlign = TextAlign.Start)
                Spacer(modifier = Modifier.weight(1f))
                Text(electricityDetails.reference, textAlign = TextAlign.End, fontWeight = FontWeight.Bold)
            }
            Spacer(modifier = Modifier.height(16.dp))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(IntrinsicSize.Min),
            ) {
                Text("Status:", textAlign = TextAlign.Start)
                Spacer(modifier = Modifier.weight(1f))
                Text(electricityDetails.status, textAlign = TextAlign.End, fontWeight = FontWeight.Bold)
            }

        }
        bettingDetails?.let { bettingDetails ->
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "AMOUNT",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onBackground,
                fontSize = 18.sp,
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "N${bettingDetails.amount}",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onBackground,
                fontSize = 36.sp,
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(modifier = Modifier.height(8.dp))
            HorizontalDivider(thickness = 2.dp, modifier = Modifier.fillMaxWidth(), color = WayaOrange)
            Spacer(modifier = Modifier.height(16.dp))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(IntrinsicSize.Min),
            ) {
                Text("Provider:", textAlign = TextAlign.Start)
                Spacer(modifier = Modifier.weight(1f))
                Text(bettingDetails.provider, textAlign = TextAlign.End, fontWeight = FontWeight.Bold)
            }
            Spacer(modifier = Modifier.height(16.dp))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(IntrinsicSize.Min),
            ) {
                Text("Name:", textAlign = TextAlign.Start)
                Spacer(modifier = Modifier.weight(1f))
                Text(bettingDetails.accountName, textAlign = TextAlign.End, fontWeight = FontWeight.Bold)
            }
            Spacer(modifier = Modifier.height(16.dp))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(IntrinsicSize.Min),
            ) {
                Text("Acct Number:", textAlign = TextAlign.Start)
                Spacer(modifier = Modifier.weight(1f))
                Text(bettingDetails.accountNumber, textAlign = TextAlign.End, fontWeight = FontWeight.Bold)
            }
            Spacer(modifier = Modifier.height(16.dp))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(IntrinsicSize.Min),
            ) {
                Text("Date/Time:", textAlign = TextAlign.Start)
                Spacer(modifier = Modifier.weight(1f))
                Text(bettingDetails.dateTime, textAlign = TextAlign.End, fontWeight = FontWeight.Bold)
            }
            Spacer(modifier = Modifier.height(16.dp))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(IntrinsicSize.Min),
            ) {
                Text("Reference:", textAlign = TextAlign.Start)
                Spacer(modifier = Modifier.weight(1f))
                Text(bettingDetails.reference, textAlign = TextAlign.End, fontWeight = FontWeight.Bold)
            }
            Spacer(modifier = Modifier.height(16.dp))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(IntrinsicSize.Min),
            ) {
                Text("Status:", textAlign = TextAlign.Start)
                Spacer(modifier = Modifier.weight(1f))
                Text(bettingDetails.status, textAlign = TextAlign.End, fontWeight = FontWeight.Bold)
            }
        }
        epinDetails?.let { epinDetails ->
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "AMOUNT",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onBackground,
                fontSize = 18.sp,
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "N${epinDetails.amount}",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onBackground,
                fontSize = 36.sp,
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(modifier = Modifier.height(8.dp))
            HorizontalDivider(thickness = 2.dp, modifier = Modifier.fillMaxWidth(), color = WayaOrange)
            Spacer(modifier = Modifier.height(16.dp))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(IntrinsicSize.Min),
            ) {
                Text("Provider:", textAlign = TextAlign.Start)
                Spacer(modifier = Modifier.weight(1f))
                Text(epinDetails.provider, textAlign = TextAlign.End, fontWeight = FontWeight.Bold)
            }
            Spacer(modifier = Modifier.height(16.dp))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(IntrinsicSize.Min),
            ) {
                Text("Bundle:", textAlign = TextAlign.Start)
                Spacer(modifier = Modifier.weight(1f))
                Text(epinDetails.bundle, textAlign = TextAlign.End, fontWeight = FontWeight.Bold)
            }
            Spacer(modifier = Modifier.height(16.dp))
            epinDetails.pinData.forEach { pin ->
                Spacer(modifier = Modifier.height(16.dp))
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(IntrinsicSize.Min),
                ) {
                    Text("Pin:", textAlign = TextAlign.Start)
                    Spacer(modifier = Modifier.weight(1f))
                    Text(pin.pin ?: "", textAlign = TextAlign.End, fontWeight = FontWeight.Bold)
                }
                Spacer(modifier = Modifier.height(16.dp))
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(IntrinsicSize.Min),
                ) {
                    Text("S/N:", textAlign = TextAlign.Start)
                    Spacer(modifier = Modifier.weight(1f))
                    Text(pin.serialNumber ?: "", textAlign = TextAlign.End, fontWeight = FontWeight.Bold)
                }

            }
            Spacer(modifier = Modifier.height(16.dp))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(IntrinsicSize.Min),
            ) {
                Text("Name:", textAlign = TextAlign.Start)
                Spacer(modifier = Modifier.weight(1f))
                Text(epinDetails.accountName, textAlign = TextAlign.End, fontWeight = FontWeight.Bold)
            }
            Spacer(modifier = Modifier.height(16.dp))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(IntrinsicSize.Min),
            ) {
                Text("email:", textAlign = TextAlign.Start)
                Spacer(modifier = Modifier.weight(1f))
                Text(epinDetails.email, textAlign = TextAlign.End, fontWeight = FontWeight.Bold)
            }
            Spacer(modifier = Modifier.height(16.dp))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(IntrinsicSize.Min),
            ) {
                Text("Date/Time:", textAlign = TextAlign.Start)
                Spacer(modifier = Modifier.weight(1f))
                Text(epinDetails.dateTime, textAlign = TextAlign.End, fontWeight = FontWeight.Bold)
            }
            Spacer(modifier = Modifier.height(16.dp))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(IntrinsicSize.Min),
            ) {
                Text("Reference:", textAlign = TextAlign.Start)
                Spacer(modifier = Modifier.weight(1f))
                Text(epinDetails.reference, textAlign = TextAlign.End, fontWeight = FontWeight.Bold)
            }
            Spacer(modifier = Modifier.height(16.dp))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(IntrinsicSize.Min),
            ) {
                Text("Status:", textAlign = TextAlign.Start)
                Spacer(modifier = Modifier.weight(1f))
                Text(epinDetails.status, textAlign = TextAlign.End, fontWeight = FontWeight.Bold)
            }
        }
//        Spacer(modifier = Modifier.height(16.dp))
//        Row(
//            modifier = Modifier
//                .fillMaxWidth()
//                .height(IntrinsicSize.Min),
//        ) {
//            Text("Card Exp:", textAlign = TextAlign.Start)
//            Spacer(modifier = Modifier.weight(1f))
//            Text(cardTransactionDetails.cardExpiry, textAlign = TextAlign.End, fontWeight = FontWeight.Bold)
//        }
//        Spacer(modifier = Modifier.height(16.dp))
//        Row(
//            modifier = Modifier
//                .fillMaxWidth()
//                .height(IntrinsicSize.Min),
//        ) {
//            Text("AID:", textAlign = TextAlign.Start)
//            Spacer(modifier = Modifier.weight(1f))
//            Text(cardTransactionDetails.aid, textAlign = TextAlign.End, fontWeight = FontWeight.Bold)
//        }
//        Spacer(modifier = Modifier.height(16.dp))
//        Row(
//            modifier = Modifier
//                .fillMaxWidth()
//                .height(IntrinsicSize.Min),
//        ) {
//            Text("RRN:", textAlign = TextAlign.Start)
//            Spacer(modifier = Modifier.weight(1f))
//            Text(cardTransactionDetails.rrn, textAlign = TextAlign.End, fontWeight = FontWeight.Bold)
//        }
//        Spacer(modifier = Modifier.height(16.dp))
//        Row(
//            modifier = Modifier
//                .fillMaxWidth()
//                .height(IntrinsicSize.Min),
//        ) {
//            Text("STAN:", textAlign = TextAlign.Start)
//            Spacer(modifier = Modifier.weight(1f))
//            Text(cardTransactionDetails.stan, textAlign = TextAlign.End, fontWeight = FontWeight.Bold)
//        }

        Spacer(modifier = Modifier.height(24.dp))
        if (showReprintButton) {
            Button(
                modifier = Modifier.height(54.dp),
                onClick = {
                    onPrintButtonClicked?.invoke()
                }
            ) {
                Text("Reprint Receipt", fontSize = 16.sp)
            }
        }
    }

}