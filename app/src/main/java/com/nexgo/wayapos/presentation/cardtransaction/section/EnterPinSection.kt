package com.nexgo.wayapos.presentation.cardtransaction.section

import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp

@Preview
@Composable
fun EnterPinScreen(
    trialsLeft: Int = 3,
    pinEnteredLength: Int = 3,
    isOnlinePin: Boolean = true
) {

    Column(
        verticalArrangement = Arrangement.Top,
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(
            modifier = Modifier.padding(vertical = 24.dp),
            text = "Kindly Enter Card PIN",
            style = MaterialTheme.typography.titleMedium,
        )

        Text(
            modifier = Modifier
                .padding(vertical = 5.dp)
                .animateContentSize(
                    spring(
                        dampingRatio = Spring.DampingRatioHighBouncy,
                        stiffness = Spring.StiffnessMedium
                    )
                ),
            text = determineMessageForTrials(isOnlinePin, trialsLeft),
            style = MaterialTheme.typography.titleMedium,
            color = if (isOnlinePin || trialsLeft > 2) MaterialTheme.colorScheme.onBackground else MaterialTheme.colorScheme.error
        )
        Spacer(modifier = Modifier.height(16.dp))
        PinRow(pinEnteredLength)
    }
}

private fun determineMessageForTrials(isOnlinePin: Boolean, attempts: Int): String {
    if (isOnlinePin) return "(Online PIN)"
    return when {
        attempts > 2 -> "You have $attempts attempts"
        attempts == 2 -> "You have $attempts attempts left"
        attempts == 1 -> "This is your last attempt"
        else -> ""
    }
}

@Composable
fun PinRow(pinEnteredLength: Int) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.Top
    ) {
        val pinLength = maxOf(4, pinEnteredLength)
        for (index in 0..pinLength - 1) {
            PinItem(pinEnteredLength > index)
            if (index != pinLength - 1) {
                Spacer(modifier = Modifier.width(8.dp))
            }
        }
    }
}

@Composable
fun PinItem(isEntered: Boolean) {
    val input = if (isEntered) "*" else ""
    Text(
        modifier = Modifier
            .padding(10.dp),
        text = input,
        color = MaterialTheme.colorScheme.onBackground,
        style = MaterialTheme.typography.titleLarge,
        fontWeight = FontWeight.ExtraBold
    )
}