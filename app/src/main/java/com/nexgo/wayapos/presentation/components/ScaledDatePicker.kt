package com.nexgo.wayapos.presentation.components

import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.requiredHeight
import androidx.compose.foundation.layout.requiredWidth
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerColors
import androidx.compose.material3.DatePickerDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.SelectableDates
import androidx.compose.material3.Text
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.filterNotNull
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import kotlin.math.min

/**
 * A Material3 [DatePicker] that automatically scales itself to fit within the
 * constraints of its parent layout while preserving its aspect ratio.
 *
 * This component is useful when displaying a DatePicker inside dialogs,
 * sheets, small screens, or any layout where the available space might be
 * smaller than the picker's natural size. Scaling is computed from a pair of
 * baseline dimensions that represent how the DatePicker is typically rendered
 * on a large, unconstrained screen.
 *
 * The content is first measured using the baseline width and height, then
 * uniformly scaled down so it fits within the maximum width and height provided
 * by [BoxWithConstraints]. If the available space is larger than the baseline,
 * no scaling is applied.
 *
 * Date selection is restricted to the inclusive range between [minValue] and
 * [maxValue]. The currently selected date is reported through [onValueChange].
 *
 * @param initialValue The initial date displayed by the picker.
 * @param minValue The minimum selectable date.
 * @param maxValue The maximum selectable date.
 * @param onValueChange Called whenever the user selects a new date.
 * @param modifier Optional [Modifier] for this component.
 * @param baselineWidth The baseline width used to compute scaling.
 *        These are the DatePicker’s natural dimensions on large screens.
 * @param baselineHeight The baseline height used to compute scaling.
 */
@Composable
@OptIn(ExperimentalMaterial3Api::class)
fun ScaledDatePicker(
    initialValue: LocalDate,
    minValue: LocalDate,
    maxValue: LocalDate,
    onValueChange: (LocalDate) -> Unit,
    modifier: Modifier = Modifier,
    colors: DatePickerColors = DatePickerDefaults.colors(),
    baselineWidth: Dp = 360.dp,
    baselineHeight: Dp = 512.dp,
) {
    val datePickerState = rememberDatePickerState(
        selectableDates = object : SelectableDates {
            override fun isSelectableDate(utcTimeMillis: Long): Boolean {
                return Instant.ofEpochMilli(utcTimeMillis).atZone(ZoneId.systemDefault()).toLocalDate() in minValue..maxValue
            }

            override fun isSelectableYear(year: Int): Boolean {
                return year in minValue.year..maxValue.year
            }
        },
        yearRange = minValue.year..maxValue.year,
    )

    BoxWithConstraints(
        modifier = modifier.aspectRatio(baselineWidth / baselineHeight),
        contentAlignment = Alignment.Center,
    ) {
        DatePicker(
            modifier = Modifier
                .requiredWidth(baselineWidth)
                .requiredHeight(baselineHeight)
                .scale(min(maxWidth / baselineWidth, maxHeight / baselineHeight).coerceAtMost(1f)),
            state = datePickerState,
            colors = colors,
            title = {
                Text("Selected Date of Transaction History:", textAlign = TextAlign.Start, modifier = Modifier.padding(16.dp))

            }
        )
    }

    LaunchedEffect(key1 = Unit) {
        snapshotFlow { datePickerState.selectedDateMillis }.filterNotNull().collectLatest {
            onValueChange(Instant.ofEpochMilli(it).atZone(ZoneId.systemDefault()).toLocalDate())
        }
    }
}