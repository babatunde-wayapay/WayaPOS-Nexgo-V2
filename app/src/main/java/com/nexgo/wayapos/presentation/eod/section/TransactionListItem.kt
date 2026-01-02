package com.nexgo.wayapos.presentation.eod.section

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Color.Companion.Red
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.nexgo.wayapos.R
import com.nexgo.wayapos.presentation.eod.model.TransactionListItemModel
import com.nexgo.wayapos.data.local.entity.GenericTransaction
import com.nexgo.wayapos.data.models.TransactionStatus
import com.nexgo.wayapos.ui.theme.White
import com.nexgo.wayapos.ui.theme.approvedGreen
import java.text.NumberFormat
import java.util.Locale

@Composable
fun TransactionListItem(
    model: TransactionListItemModel,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {

    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 1.dp, vertical = 5.dp)
            .clickable {
                onClick.invoke()
            }
            .background(
                color = White,
                shape = RoundedCornerShape(10.dp)
            )
            .clip(RoundedCornerShape(10.dp)),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(
            painter = painterResource(id = transactionStatusIcon(model.genericTransaction.transactionStatus)),
            tint = transactionStatusIconColor(model.genericTransaction.transactionStatus),
            contentDescription = model.genericTransaction.transactionStatus.name,
            modifier = Modifier
                .padding(8.dp)
                .size(40.dp)
        )

        Row {
            Column {
                Text(
                    text = "N${formatAmount(model.genericTransaction.amount)}",
                    style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.onBackground,
                    fontSize = 16.sp
                )
                Text(
                    text = getTransactionTypeTitle(model.genericTransaction),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onBackground,
                    fontSize = 14.sp
                )
            }
            Spacer(Modifier.weight(0.5f))
            Column {
                Text(
                    text = model.genericTransaction.transactionStatus.name,
                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                    color = transactionStatusIconColor(model.genericTransaction.transactionStatus),
                    fontSize = 12.sp,
                    textAlign = TextAlign.End,
                    modifier = Modifier.fillMaxWidth()
                )
                Text(
                    text = model.genericTransaction.date,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onBackground,
                    fontSize = 14.sp,
                    textAlign = TextAlign.End,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
    }
}

private fun transactionStatusIcon(transactionStatus: TransactionStatus): Int {
    return when(transactionStatus) {
        TransactionStatus.Approved -> R.drawable.credit_icon
        else -> R.drawable.transaction_failed_icon
    }
}

private fun transactionStatusIconColor(transactionStatus: TransactionStatus): Color {
    return when(transactionStatus) {
        TransactionStatus.Approved -> approvedGreen
        else -> Red
    }
}

fun formatAmount(amountStr: Double): String? {
    val formatter = NumberFormat.getNumberInstance(Locale.US).apply {
        minimumFractionDigits = 2
        maximumFractionDigits = 2
    }

    return formatter.format(amountStr)
}

fun getTransactionTypeTitle(transaction: GenericTransaction): String {
    val paymentChannel = transaction.paymentChannelKey
    return when (paymentChannel) {
        "Card" -> "Card"
        "FUND_TRANSFER" -> "Fund Transfer"
        "BILLS_PAYMENT" -> {
            val transactionType = transaction.transactionData["transactionType"] ?: ""
            when(transactionType) {
                "airtime" -> "Airtime"
                "data" -> "Data"
                "electricity" -> "Electricity"
                "cable" -> "Cable"
                "betting" -> "Betting"
                "epin" -> "E-Pin"
                else -> "Bills Payment"
            }
        }
        else -> ""
    }
}