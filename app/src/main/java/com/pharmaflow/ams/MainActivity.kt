package com.pharmaflow.ams

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.lifecycle.viewmodel.compose.viewModel
import com.pharmaflow.ams.data.database.DatabaseProvider
import com.pharmaflow.ams.data.repository.AdjustmentRepository
import com.pharmaflow.ams.viewmodel.AdjustmentViewModel
import com.pharmaflow.ams.viewmodel.AdjustmentViewModelFactory
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.*
import com.pharmaflow.ams.adjustment.AdjustmentScreen
import com.pharmaflow.ams.dashboard.DashboardScreen
import com.pharmaflow.ams.ui.theme.PharmaFlowAMSTheme
import com.pharmaflow.ams.adjustment.ClaimEntryScreen
class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        enableEdgeToEdge()

        setContent {
            val database = DatabaseProvider.getDatabase(
                applicationContext
            )

            val repository = AdjustmentRepository(
                adjustmentDao = database.adjustmentDao(),
                sequenceDao = database.sequenceDao()
            )

            val adjustmentViewModel: AdjustmentViewModel = viewModel(
                factory = AdjustmentViewModelFactory(
                    repository
                )
            )
            PharmaFlowAMSTheme {

                var currentScreen by remember {
                    mutableStateOf("dashboard")
                }
                var adjustmentNo by remember {
                    mutableStateOf("")
                }

                var adjustmentDate by remember {
                    mutableStateOf("")
                }

                var territory by remember {
                    mutableStateOf("")
                }

                var stockist by remember {
                    mutableStateOf("")
                }

                when (currentScreen) {

                    "dashboard" -> DashboardScreen(
                        onNewAdjustmentClick = {
                            currentScreen = "adjustment"
                        }
                    )

                    "adjustment" -> AdjustmentScreen(
                        onNextClick = { no, date, selectedTerritory, selectedStockist ->

                            adjustmentNo = no
                            adjustmentDate = date
                            territory = selectedTerritory
                            stockist = selectedStockist

                            currentScreen = "claim"
                        }
                    )
                    "claim" -> ClaimEntryScreen(
                            viewModel = adjustmentViewModel,
                    adjustmentNo = adjustmentNo,
                    adjustmentDate = adjustmentDate,
                    territory = territory,
                    stockist = stockist
                        )


                }

            }
        }
    }
}