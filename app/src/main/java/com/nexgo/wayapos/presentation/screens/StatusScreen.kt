package com.nexgo.wayapos.presentation.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.nexgo.wayapos.presentation.components.NormalButton
import com.nexgo.wayapos.presentation.components.PulsatingIcon
import com.nexgo.wayapos.ui.theme.WayaOrange
import com.nexgo.wayapos.ui.theme.WayaOrangeLight
import com.nexgo.wayapos.ui.theme.White
import com.nexgo.wayapos.ui.theme.gray_700
import com.nexgo.wayapos.ui.theme.green
import com.nexgo.wayapos.ui.theme.green_300
import com.nexgo.wayapos.ui.theme.transparent


@Composable
fun StatusScreen(
    title: String = "",
    message: String = "",
    isSuccess: Boolean = true,
    positiveAction: StatusAction? = null,
    negativeAction: StatusAction? = null
) {

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(color = White)
            .padding(horizontal = 16.dp, vertical = 10.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.SpaceBetween
    ) {

        Column(
            modifier = Modifier.fillMaxSize()
                .weight(5f),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            PulsatingIcon (
                icon = if (isSuccess) Icons.Filled.Check else Icons.Filled.Close,
                innerColor = if (isSuccess) green else WayaOrange,
                outerColor = if (isSuccess) green_300 else WayaOrangeLight
            )

            Text(
                modifier = Modifier
                    .padding(top = 10.dp),
                text = title,
                textAlign = TextAlign.Center,
                style = MaterialTheme.typography.titleMedium
            )
            Text(
                modifier = Modifier
                    .padding(vertical = 5.dp),
                text = message,
                textAlign = TextAlign.Center,
                style = MaterialTheme.typography.bodySmall
            )
        }

        Column(
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            if (positiveAction != null) {
                NormalButton(
                    modifier = Modifier
                        .fillMaxWidth(),
                    text = positiveAction.title,
                    onClick = positiveAction.action
                )
            }

            if (negativeAction != null) {
                NormalButton(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 16.dp),
                    colors = ButtonDefaults.buttonColors(
                        contentColor = MaterialTheme.colorScheme.onBackground,
                        containerColor = gray_700,
                        disabledContainerColor = transparent,
                        disabledContentColor = MaterialTheme.colorScheme.secondary
                    ),
                    text = negativeAction.title,
                    onClick = negativeAction.action
                )
            }
        }


    }

}

@Composable
fun StatusIcon(icon: ImageVector, innerColor: Color, outerColor: Color) {
    Box(
        modifier = Modifier
            .size(100.dp, 100.dp)
            .clip(shape = CircleShape)
            .background(color = outerColor),
        contentAlignment = Alignment.Center
    ) {
        Box(
            modifier = Modifier
                .size(60.dp, 60.dp)
                .padding(10.dp)
                .clip(CircleShape)
                .background(color = innerColor),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                tint = MaterialTheme.colorScheme.background,
                contentDescription = "Status Icon"
            )
        }
    }
}

data class StatusAction(
    val title: String,
    val action: () -> Unit
)

@Preview
@Composable
private fun StatusScreen_Preview() {
    StatusScreen(
        isSuccess = true,
        title = "Success",
        message = "Dow you wish to print receipt?",
        positiveAction = StatusAction(
            title = "Yes",
            action = {
                println("Click action received...")
            }
        )
    )
}