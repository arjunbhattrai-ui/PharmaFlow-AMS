package com.pharmaflow.ams.adjustment

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import com.pharmaflow.ams.date.formatAd
import com.pharmaflow.ams.date.formatBs
import com.pharmaflow.ams.ui.components.AppScreen
import com.pharmaflow.ams.ui.components.DetailRow
import com.pharmaflow.ams.ui.components.FormField
import com.pharmaflow.ams.ui.components.Section
import java.time.LocalDate

@Composable
fun AdjustmentScreen(
    onNextClick: (
        adjustmentDate: String,
        territory: String,
        stockist: String
    ) -> Unit,
    onBack: () -> Unit
) {

    var territory by rememberSaveable { mutableStateOf("") }
    var stockist by rememberSaveable { mutableStateOf("") }
    var showErrors by rememberSaveable { mutableStateOf(false) }
    var showLeaveDialog by rememberSaveable { mutableStateOf(false) }

    val today = LocalDate.now()

    fun leave() {
        if (territory.isBlank() && stockist.isBlank()) onBack() else showLeaveDialog = true
    }

    BackHandler { leave() }

    AppScreen(
        title = "New adjustment",
        onBack = { leave() },
        bottomBar = {
            Button(
                onClick = {
                    if (territory.isBlank() || stockist.isBlank()) {
                        showErrors = true
                    } else {
                        onNextClick(today.formatAd(), territory.trim(), stockist.trim())
                    }
                },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Next")
            }
        }
    ) {

        Section(title = "Where is this claim from?") {

            FormField(
                value = territory,
                onValueChange = { territory = it },
                label = "Territory",
                error = if (showErrors && territory.isBlank()) "Enter the territory" else null,
                keyboardOptions = KeyboardOptions(
                    capitalization = KeyboardCapitalization.Words,
                    imeAction = ImeAction.Next
                )
            )

            FormField(
                value = stockist,
                onValueChange = { stockist = it },
                label = "Stockist",
                error = if (showErrors && stockist.isBlank()) "Enter the stockist" else null,
                keyboardOptions = KeyboardOptions(
                    capitalization = KeyboardCapitalization.Words,
                    imeAction = ImeAction.Done
                )
            )
        }

        Section {
            DetailRow("Date", today.formatBs())
            DetailRow("International date", today.formatAd())
            DetailRow("Adjustment no.", "Given when saved")
        }
    }

    if (showLeaveDialog) {

        AlertDialog(
            onDismissRequest = { showLeaveDialog = false },
            title = { Text("Leave this claim?") },
            text = { Text("Anything you have not saved as a draft will be lost.") },
            confirmButton = {
                TextButton(
                    onClick = {
                        showLeaveDialog = false
                        onBack()
                    }
                ) { Text("Leave") }
            },
            dismissButton = {
                TextButton(onClick = { showLeaveDialog = false }) { Text("Stay") }
            }
        )
    }
}
