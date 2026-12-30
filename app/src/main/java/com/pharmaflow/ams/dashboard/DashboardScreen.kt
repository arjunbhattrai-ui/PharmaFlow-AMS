package com.pharmaflow.ams.dashboard

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import com.pharmaflow.ams.R
import com.pharmaflow.ams.ui.components.AppScreen
import com.pharmaflow.ams.ui.components.UpcomingSection

@Composable
fun DashboardScreen(
    onNewAdjustmentClick: () -> Unit
) {
    AppScreen(title = "PharmaFlow AMS") {

        Surface(
            onClick = onNewAdjustmentClick,
            modifier = Modifier.fillMaxWidth(),
            shape = MaterialTheme.shapes.medium,
            color = MaterialTheme.colorScheme.primary
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 20.dp),
                horizontalArrangement = Arrangement.spacedBy(16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(painterResource(R.drawable.ic_post_add), contentDescription = null)

                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(
                        text = "New adjustment",
                        style = MaterialTheme.typography.titleLarge
                    )
                    Text(
                        text = "Record a chemist's claim",
                        style = MaterialTheme.typography.bodyMedium
                    )
                }

                Icon(painterResource(R.drawable.ic_chevron_right), contentDescription = null)
            }
        }

        UpcomingSection(
            R.drawable.ic_pending_actions to "Pending adjustments",
            R.drawable.ic_payments to "Settlement",
            R.drawable.ic_bar_chart to "Reports"
        )
    }
}
