package com.pharmaflow.ams.adjustment

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import androidx.compose.foundation.layout.statusBarsPadding
@Composable
fun AdjustmentScreen(
    onNextClick: (
        adjustmentNo: String,
        adjustmentDate: String,
        territory: String,
        stockist: String
    ) -> Unit
) {

    var territory by remember { mutableStateOf("") }
    var stockist by remember { mutableStateOf("") }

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
                value = "AUTO-000001",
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
                        "AUTO-000001",
                        currentDate,
                        territory,
                        stockist
                    )
                },
                modifier = Modifier
                    .fillMaxWidth()
            ) {
                Text("Next")
            }

            Spacer(modifier = Modifier.height(8.dp))

        }
    }
}