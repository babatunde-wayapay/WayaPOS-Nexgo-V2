package com.nexgo.wayapos.presentation.components

import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonColors
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@Preview
@Composable
fun NormalButton(
    modifier: Modifier = Modifier,
    text: String = "Confirm",
    isEnabled: Boolean = true,
    colors: ButtonColors = ButtonDefaults.buttonColors(),
    onClick: () -> Unit = {}
) {

    val coroutineScope = rememberCoroutineScope()
    var isBufferPeriodExpired by remember { mutableStateOf(true) }
    val bufferedPeriod = 300L

    Button(
        modifier = modifier,
        shape = RoundedCornerShape(4.dp),
        enabled = isEnabled,
        onClick = {
            coroutineScope.launch {
                if (isBufferPeriodExpired) {
                    onClick()
                    isBufferPeriodExpired = false
                    delay(bufferedPeriod)
                    isBufferPeriodExpired = true
                }
            }
        },
        colors = colors
    ) {
        Text(
            modifier = Modifier
                .padding(vertical = 10.dp),
            text = text
        )
    }

}