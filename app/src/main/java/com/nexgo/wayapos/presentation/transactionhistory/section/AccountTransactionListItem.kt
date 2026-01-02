package com.nexgo.wayapos.presentation.transactionhistory.section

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
import com.nexgo.wayapos.data.EXTERNAL_DATE_FORMATTER
import com.nexgo.wayapos.data.remote.model.fundtransfer.accounthistory.TransactionHistoryData
import com.nexgo.wayapos.ui.theme.White
import com.nexgo.wayapos.ui.theme.approvedGreen
import com.nexgo.wayapos.ui.theme.orange

import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun AccountTransactionListItem(
    model: TransactionHistoryData,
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
            painter = painterResource(id = transactionStatusIcon(model.status ?: "", model.transactionNature ?: "")),
            tint = transactionStatusIconColor(model.status ?: ""),
            contentDescription = model.status,
            modifier = Modifier
                .padding(8.dp)
                .size(40.dp)
        )

        Row {
            Column {
                Text(
                    text = "N${formatAmount(model.amount ?: 0.0)}",
                    style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.onBackground,
                    fontSize = 16.sp
                )
                Text(
                    text = getTransactionType(model.transactionType ?: ""),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onBackground,
                    fontSize = 14.sp
                )
            }
            Spacer(Modifier.weight(0.5f))
            Column {
                Text(
                    text = model.status ?: "",
                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                    color = transactionStatusIconColor(model.status ?: ""),
                    fontSize = 12.sp,
                    textAlign = TextAlign.End,
                    modifier = Modifier.fillMaxWidth()
                )
                Text(
                    text = getAccountTransactionDateTime(model.updatedAt ?: ""),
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

private fun transactionStatusIcon(transactionStatus: String, transactionNature: String): Int {
    return when {
        transactionStatus == "SUCCESS" && transactionNature == "DEBIT"-> R.drawable.debit_icon
        transactionStatus == "SUCCESS" && transactionNature == "CREDIT" -> R.drawable.credit_icon
        transactionStatus == "FAILED" && transactionNature == "CREDIT" -> R.drawable.transaction_failed_icon
        else -> R.drawable.withdraw_trans_icon
    }
}

private fun transactionStatusIconColor(transactionStatus: String): Color {
    return when(transactionStatus) {
        "SUCCESS" -> approvedGreen
        "PENDING" -> orange
        else -> Red
    }
}

private fun getTransactionType(type: String): String {
    return when (type) {
        "BILLS_PAYMENT" -> "Bill Payment"
        "INTER_BANK_TRANSFER" -> "Inter Fund Transfer"
        "LOCAL_FUNDS_TRANSFER" -> "Fund Transfer"
        else -> "Card"
    }
}

fun formatAmount(amountStr: Double): String? {
    val formatter = NumberFormat.getNumberInstance(Locale.US).apply {
        minimumFractionDigits = 2
        maximumFractionDigits = 2
    }

    return formatter.format(amountStr)
}

fun getAccountTransactionDateTime(dateTime: String): String {
     val TRANSACTION_DATE_FORMATTER = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss.SSS", Locale.getDefault())
    val formattedDateTime = EXTERNAL_DATE_FORMATTER
        .format(TRANSACTION_DATE_FORMATTER.parse(dateTime) ?: Date())
    return formattedDateTime
}