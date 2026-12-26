package com.pharmaflow.ams.dashboard

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun DashboardScreen(
    onNewAdjustmentClick: () -> Unit
) {

    Column(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding()
            .padding(
                start = 16.dp,
                end = 16.dp,
                top = 16.dp,
                bottom = 12.dp
            ),

        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {

        Text(
            text = "PharmaFlow AMS",
            fontSize = 24.sp,
            fontWeight = FontWeight.Bold
        )

        DashboardCard(
            title = "📋 New Adjustment",
            onClick = onNewAdjustmentClick
        )

        DashboardCard(
            title = "📂 Pending Adjustments"
        )

        DashboardCard(
            title = "💰 Settlement"
        )

        DashboardCard(
            title = "📊 Reports"
        )
    }
}

@Composable
fun DashboardCard(
    title: String,
    onClick: () -> Unit = {}
) {

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() },

        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.primaryContainer
        )
    ) {

        Text(
            text = title,
            fontSize = 18.sp,
            fontWeight = FontWeight.Medium,
            modifier = Modifier.padding(
                horizontal = 16.dp,
                vertical = 14.dp
            )
        )
    }
}