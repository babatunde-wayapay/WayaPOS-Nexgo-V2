package com.nexgo.wayapos.presentation.components

import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.nexgo.wayapos.ui.theme.WayaOrange

@OptIn(ExperimentalMaterial3Api::class)
@Preview
@Composable
fun WayaAppBar(
    modifier: Modifier = Modifier,
    title: String = "Title",
    icon: Painter? = null,
    onNavIconClicked: () -> Unit = {}
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = modifier
            .height(40.dp)
            .fillMaxWidth()
    ) {
        icon?.let{icon ->
            IconButton(
                onClick = { onNavIconClicked() }
            ) {
                Icon(
                    painter = icon,
                    contentDescription = "Navigation Icon",
                    tint =  WayaOrange
                )
            }
        }
        Text(
            text = title,
            style = MaterialTheme.typography.headlineLarge
        )
    }
}