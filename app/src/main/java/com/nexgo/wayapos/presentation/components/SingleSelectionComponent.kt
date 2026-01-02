package com.nexgo.wayapos.presentation.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.nexgo.wayapos.presentation.defaultAccountTypeList
import com.nexgo.wayapos.data.SingleSelectionMenuItem


@Composable
fun ItemSelectionUI(
    items: List<SingleSelectionMenuItem> = defaultAccountTypeList,
    onSelection: (Int) -> Unit = {}
) {

    val selection = remember { mutableStateOf<String?>(null) }

    Column {

        items.forEachIndexed { index, accountSelectionMenuItem ->
            SingleSelectionMenuItem(
                item = accountSelectionMenuItem,
                isSelected = selection.value == accountSelectionMenuItem.title
            ) {
                selection.value = accountSelectionMenuItem.title
                onSelection(index)
            }
        }

    }
}

@Composable
private fun SingleSelectionMenuItem(
    item: SingleSelectionMenuItem,
    isSelected: Boolean = false,
    onSelected: () -> Unit = {}
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(color = handleBackgroundSelectionChange(isSelected = isSelected))
            .clickable(role = Role.Button) {
                onSelected()
            }
            .padding(vertical = 16.dp, horizontal = 24.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
        ) {
            IconButton(
                modifier = Modifier
                    .padding(end = 16.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.background),
                onClick = { },
                enabled = false
            ) {
                Icon(
                    painter = painterResource(id = item.icon),
                    contentDescription = "Menu Item",
                    tint = MaterialTheme.colorScheme.primary
                )
            }

            Text(
                modifier = Modifier.padding(bottom = 5.dp),
                text = item.title,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight(600),
                color = handleOnBackgroundSelectionChange(isSelected = isSelected)
            )
        }
    }
}


@Preview
@Composable
fun SingleSelectionPreview() {
    ItemSelectionUI()
}

@Composable
private fun handleBackgroundSelectionChange(isSelected: Boolean): Color {
    return if (isSelected) {
        MaterialTheme.colorScheme.primary
    } else {
        MaterialTheme.colorScheme.background
    }
}

@Composable
private fun handleOnBackgroundSelectionChange(isSelected: Boolean): Color {
    return if (isSelected) {
        MaterialTheme.colorScheme.primary
    } else {
        MaterialTheme.colorScheme.onBackground
    }
}