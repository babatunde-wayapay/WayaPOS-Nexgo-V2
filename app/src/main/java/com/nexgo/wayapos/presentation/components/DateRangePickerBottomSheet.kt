package com.nexgo.wayapos.presentation.components

import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.DatePickerDefaults
import androidx.compose.material3.DateRangePicker
import androidx.compose.material3.DateRangePickerDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.SheetState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDateRangePickerState
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp


@Preview(
    widthDp = 426,
    heightDp = 640
)
@Preview
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DateRangePickerBottomSheet(
    modalBottomSheetState: SheetState = rememberModalBottomSheetState(),
    onDismiss: () -> Unit = {},
    onDateSelected: (Long?, Long?) -> Unit = { _, _ -> }
) {
    val dateRangePickerState = rememberDateRangePickerState()

    ModalBottomSheet(
        onDismissRequest = {
            onDismiss()
        }
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(color = MaterialTheme.colorScheme.background)
                .padding(horizontal = 16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Top
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                IconButton(
                    onClick = {
                        onDismiss()
                    }
                ) {
                    Icon(imageVector = Icons.Filled.Close, contentDescription = null)
                }

                TextButton(
                    onClick = {
                        onDateSelected(
                            dateRangePickerState.selectedStartDateMillis,
                            dateRangePickerState.selectedEndDateMillis
                        )
                    }
                ) {
                    Text(text = "Save")
                }
            }
            DateRangePicker(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                state = dateRangePickerState,
                showModeToggle = false,
                dateFormatter = DatePickerDefaults.dateFormatter(),
                colors = DatePickerDefaults.colors(containerColor = MaterialTheme.colorScheme.background),
                title = {
                    Row {
                        DateRangePickerDefaults.DateRangePickerTitle(
                            displayMode = dateRangePickerState.displayMode,
                        )
                    }
                },
                headline = null
            )
        }
    }

}