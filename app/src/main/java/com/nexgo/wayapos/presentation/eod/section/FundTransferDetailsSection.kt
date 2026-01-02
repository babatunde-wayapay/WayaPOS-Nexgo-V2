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
import com.nexgo.wayapos.presentation.eod.model.FundTransferDetails
import com.nexgo.wayapos.ui.theme.WayaOrange

@Composable
fun FundTransferDetailsSection(
    showReprintButton: Boolean,
    modifier: Modifier = Modifier,
    fundTransferDetails: FundTransferDetails,
    onPrintButtonClicked: (() -> Unit)? = null
) {
    Column(modifier = modifier.fillMaxSize().verticalScroll(rememberScrollState())) {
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
            text = "N${fundTransferDetails.amount}",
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
            Text("Account Name:", textAlign = TextAlign.Start)
            Spacer(modifier = Modifier.weight(1f))
            Text(fundTransferDetails.accountName, textAlign = TextAlign.End, fontWeight = FontWeight.Bold)
        }
        Spacer(modifier = Modifier.height(16.dp))
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(IntrinsicSize.Min),
        ) {
            Text("Account Number:", textAlign = TextAlign.Start)
            Spacer(modifier = Modifier.weight(1f))
            Text(fundTransferDetails.receiverAccountNumber, textAlign = TextAlign.End, fontWeight = FontWeight.Bold)
        }
        Spacer(modifier = Modifier.height(16.dp))
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(IntrinsicSize.Min),
        ) {
            Text("Bank:", textAlign = TextAlign.Start)
            Spacer(modifier = Modifier.weight(1f))
            Text(fundTransferDetails.receiverBank, textAlign = TextAlign.End, fontWeight = FontWeight.Bold)
        }
        Spacer(modifier = Modifier.height(16.dp))
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(IntrinsicSize.Min),
        ) {
            Text("Date/Time:", textAlign = TextAlign.Start)
            Spacer(modifier = Modifier.weight(1f))
            Text(fundTransferDetails.dateTime, textAlign = TextAlign.End, fontWeight = FontWeight.Bold)
        }
        Spacer(modifier = Modifier.height(16.dp))
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(IntrinsicSize.Min),
        ) {
            Text("Reference:", textAlign = TextAlign.Start)
            Spacer(modifier = Modifier.weight(1f))
            Text(fundTransferDetails.receiverAccountNumber, textAlign = TextAlign.End, fontWeight = FontWeight.Bold)
        }
        Spacer(modifier = Modifier.height(16.dp))
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(IntrinsicSize.Min),
        ) {
            Text("Narration:", textAlign = TextAlign.Start)
            Spacer(modifier = Modifier.weight(1f))
            Text(fundTransferDetails.narration, textAlign = TextAlign.End, fontWeight = FontWeight.Bold)
        }
        Spacer(modifier = Modifier.height(16.dp))
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(IntrinsicSize.Min),
        ) {
            Text("Status:", textAlign = TextAlign.Start)
            Spacer(modifier = Modifier.weight(1f))
            Text(fundTransferDetails.responseMessage, textAlign = TextAlign.End, fontWeight = FontWeight.Bold)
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