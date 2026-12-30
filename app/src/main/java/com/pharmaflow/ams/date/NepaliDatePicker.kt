package com.pharmaflow.ams.date

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.pharmaflow.ams.R
import java.time.LocalDate

/** Month calendar in Bikram Sambat. Weeks start on Sunday, as on Nepali calendars. */
@Composable
fun NepaliDatePickerDialog(
    initialDate: LocalDate,
    onDismiss: () -> Unit,
    onConfirm: (LocalDate) -> Unit
) {
    val today = LocalDate.now()
    val lastYear = NepaliCalendar.years.last

    // Months are counted from Baishakh of year 0 so that moving by one is simple
    fun monthIndex(date: LocalDate): Int =
        (NepaliCalendar.fromAd(date) ?: NepaliDate(lastYear, 12, 1)).let { it.year * 12 + it.month - 1 }

    var selectedDay by rememberSaveable { mutableStateOf(initialDate.toEpochDay()) }
    var shownMonth by rememberSaveable { mutableStateOf(monthIndex(initialDate)) }

    val selected = LocalDate.ofEpochDay(selectedDay)
    val year = shownMonth / 12
    val month = shownMonth % 12 + 1

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier
                .padding(16.dp)
                .widthIn(max = 360.dp),
            shape = MaterialTheme.shapes.extraLarge,
            color = MaterialTheme.colorScheme.surfaceContainerHigh
        ) {
            Column(
                modifier = Modifier
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 12.dp, vertical = 16.dp)
            ) {
                Column(modifier = Modifier.padding(horizontal = 12.dp)) {
                    Text(
                        text = selected.formatBs(),
                        style = MaterialTheme.typography.headlineSmall
                    )
                    Text(
                        text = selected.formatAd(),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                Row(
                    modifier = Modifier.padding(top = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(
                        onClick = { shownMonth-- },
                        enabled = shownMonth > NepaliCalendar.years.first * 12
                    ) {
                        Icon(painterResource(R.drawable.ic_chevron_left), "Previous month")
                    }
                    Text(
                        text = "${NepaliCalendar.monthName(month)} $year",
                        style = MaterialTheme.typography.titleMedium,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.weight(1f)
                    )
                    IconButton(
                        onClick = { shownMonth++ },
                        enabled = shownMonth < lastYear * 12 + 11
                    ) {
                        Icon(painterResource(R.drawable.ic_chevron_right), "Next month")
                    }
                }

                MonthGrid(
                    year = year,
                    month = month,
                    selected = selected,
                    today = today,
                    onSelect = { selectedDay = it.toEpochDay() }
                )

                Row(modifier = Modifier.padding(top = 8.dp)) {
                    TextButton(
                        onClick = {
                            selectedDay = today.toEpochDay()
                            shownMonth = monthIndex(today)
                        }
                    ) { Text("Today") }
                    Spacer(modifier = Modifier.weight(1f))
                    TextButton(onClick = onDismiss) { Text("Cancel") }
                    TextButton(onClick = { onConfirm(selected) }) { Text("OK") }
                }
            }
        }
    }
}

@Composable
private fun MonthGrid(
    year: Int,
    month: Int,
    selected: LocalDate,
    today: LocalDate,
    onSelect: (LocalDate) -> Unit
) {
    val first = NepaliCalendar.toAd(NepaliDate(year, month, 1))
    val blanks = first.dayOfWeek.value % 7 // Sunday = 0
    val length = NepaliCalendar.monthLength(year, month)

    // Screen readers get the full date from each day instead
    Row(modifier = Modifier.clearAndSetSemantics {}) {
        listOf("Sun", "Mon", "Tue", "Wed", "Thu", "Fri", "Sat").forEach {
            Text(
                text = it,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
                maxLines = 1,
                softWrap = false,
                modifier = Modifier.weight(1f)
            )
        }
    }

    // Always six weeks, so the buttons below do not jump between months
    repeat(6) { week ->
        Row {
            repeat(7) { weekday ->
                val day = week * 7 + weekday - blanks + 1

                if (day in 1..length) {
                    val date = first.plusDays(day - 1L)
                    DayCell(
                        day = day,
                        description = "$day ${NepaliCalendar.monthName(month)} $year",
                        isSelected = date == selected,
                        isToday = date == today,
                        onClick = { onSelect(date) },
                        modifier = Modifier.weight(1f)
                    )
                } else {
                    Spacer(modifier = Modifier.weight(1f).height(CELL_HEIGHT))
                }
            }
        }
    }
}

private val CELL_HEIGHT = 48.dp

@Composable
private fun DayCell(
    day: Int,
    description: String,
    isSelected: Boolean,
    isToday: Boolean,
    onClick: () -> Unit,
    modifier: Modifier
) {
    val colors = MaterialTheme.colorScheme

    Box(
        modifier = modifier
            .height(CELL_HEIGHT)
            .selectable(selected = isSelected, role = Role.Button, onClick = onClick)
            .semantics { contentDescription = if (isToday) "$description, today" else description },
        contentAlignment = Alignment.Center
    ) {
        Box(
            modifier = Modifier
                .size(40.dp)
                .clip(CircleShape)
                .then(if (isSelected) Modifier.background(colors.primary) else Modifier)
                .then(
                    if (isToday && !isSelected) Modifier.border(1.dp, colors.primary, CircleShape)
                    else Modifier
                ),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = day.toString(),
                style = MaterialTheme.typography.bodyLarge,
                color = if (isSelected) colors.onPrimary else colors.onSurface,
                modifier = Modifier.clearAndSetSemantics {}
            )
        }
    }
}
