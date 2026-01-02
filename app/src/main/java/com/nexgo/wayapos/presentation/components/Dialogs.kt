package com.nexgo.wayapos.presentation.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.nexgo.wayapos.presentation.screens.StatusAction
import com.nexgo.wayapos.ui.theme.transparentButtonColors
import com.nexgo.wayapos.ui.theme.transparentPrimaryButtonColors


@Composable
fun StatusDialog(
    title: String,
    message: String,
    positiveAction: StatusAction,
    onDismiss: () -> Unit = {}
) {

    Dialog(
        onDismissRequest = {
            onDismiss()
        },
        properties = DialogProperties()
    ) {
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 16.dp, horizontal = 7.dp)
                .background(color = MaterialTheme.colorScheme.background, shape = RoundedCornerShape(10.dp)),
            elevation = CardDefaults.cardElevation(defaultElevation = 3.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(7.dp))
                    .padding(vertical = 10.dp, horizontal = 7.dp)
            ) {

                Text(
                    style = MaterialTheme.typography.titleMedium.copy(fontSize = 18.sp),
                    text = title
                )

                Text(
                    modifier = Modifier
                        .padding(vertical = 10.dp),
                    style = MaterialTheme.typography.bodySmall,
                    text = message
                )

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 5.dp),
                    horizontalArrangement = Arrangement.End,

                    ) {
                    TextButton(
                        modifier = Modifier,
                        colors = transparentPrimaryButtonColors,
                        onClick = {
                            positiveAction.action()
                        },
                    ) {
                        Text(text = positiveAction.title)
                    }
                }

            }

        }
    }

}


@Composable
fun DialogWithDualAction(
    title: String,
    message: String,
    positiveAction: StatusAction = StatusAction("Try again", {}),
    onDismiss: () -> Unit = {}
) {
    Dialog(
        onDismissRequest = {

        },

        ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(7.dp))
                .background(color = MaterialTheme.colorScheme.background)
                .padding(vertical = 10.dp, horizontal = 10.dp)
        ) {

            Text(
                style = MaterialTheme.typography.titleMedium.copy(fontSize = 18.sp),
                text = title
            )

            Text(
                modifier = Modifier
                    .padding(vertical = 10.dp),
                style = MaterialTheme.typography.bodySmall,
                text = message
            )

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 5.dp),
                horizontalArrangement = Arrangement.End,

                ) {
                TextButton(
                    modifier = Modifier
                        .padding(end = 5.dp),
                    colors = transparentButtonColors,
                    onClick = {
                        onDismiss()
                    }
                ) {
                    Text(text = "Cancel")
                }

                TextButton(
                    modifier = Modifier,
                    colors = transparentPrimaryButtonColors,
                    onClick = {
                        positiveAction.action()
                    },
                ) {
                    Text(text = positiveAction.title)
                }
            }

        }
    }

}

@Preview
@Composable
fun DialogsPreview() {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(color = Color.White)
    ) {
        StatusDialog(
            title = "Successful",
            message = "Printing successful",
            positiveAction = StatusAction(
                title = "Okay",
                action = {}
            )
        )
    }
}