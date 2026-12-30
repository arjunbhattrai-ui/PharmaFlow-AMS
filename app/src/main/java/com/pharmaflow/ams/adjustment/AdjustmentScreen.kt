package com.pharmaflow.ams.adjustment

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import androidx.compose.foundation.layout.statusBarsPadding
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

    var showLeaveDialog by rememberSaveable { mutableStateOf(false) }

    BackHandler {
        if (territory.isBlank() && stockist.isBlank()) onBack() else showLeaveDialog = true
    }

    val currentDate = SimpleDateFormat(
        "dd MMM yyyy",
        Locale.getDefault()
    ).format(Date())

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding()
            .padding(
                start = 16.dp,
                end = 16.dp,
                top = 16.dp,
                bottom = 12.dp
            )
    ) {

        item {

            Text(
                text = "New Adjustment",
                style = MaterialTheme.typography.headlineSmall
            )

            Spacer(modifier = Modifier.height(10.dp))

            OutlinedTextField(
                value = "Given when saved",
                onValueChange = {},
                label = { Text("Adjustment No.") },
                enabled = false,
                singleLine = true,
                modifier = Modifier
                    .fillMaxWidth()

            )

            Spacer(modifier = Modifier.height(8.dp))

            OutlinedTextField(
                value = currentDate,
                onValueChange = {},
                label = { Text("Date") },
                enabled = false,
                singleLine = true,
                modifier = Modifier
                    .fillMaxWidth()

            )

            Spacer(modifier = Modifier.height(8.dp))

            OutlinedTextField(
                value = territory,
                onValueChange = { territory = it },
                label = { Text("Territory") },
                singleLine = true,
                modifier = Modifier
                    .fillMaxWidth()

            )

            Spacer(modifier = Modifier.height(8.dp))

            OutlinedTextField(
                value = stockist,
                onValueChange = { stockist = it },
                label = { Text("Stockist") },
                singleLine = true,
                modifier = Modifier
                    .fillMaxWidth()

            )

            Spacer(modifier = Modifier.height(16.dp))

            Button(
                onClick = {
                    onNextClick(
                        currentDate,
                        territory.trim(),
                        stockist.trim()
                    )
                },
                enabled = territory.isNotBlank() && stockist.isNotBlank(),
                modifier = Modifier
                    .fillMaxWidth()
            ) {
                Text("Next")
            }

            Spacer(modifier = Modifier.height(8.dp))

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
