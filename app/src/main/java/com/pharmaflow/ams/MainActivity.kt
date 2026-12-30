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
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.saveable.rememberSaveableStateHolder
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

            val repository = AdjustmentRepository(database)

            val adjustmentViewModel: AdjustmentViewModel = viewModel(
                factory = AdjustmentViewModelFactory(
                    repository
                )
            )
            PharmaFlowAMSTheme {

                var currentScreen by rememberSaveable {
                    mutableStateOf("dashboard")
                }

                var adjustmentDate by rememberSaveable {
                    mutableStateOf("")
                }

                var territory by rememberSaveable {
                    mutableStateOf("")
                }

                var stockist by rememberSaveable {
                    mutableStateOf("")
                }

                // Keeps what was typed on each screen when moving between them
                val screenStates = rememberSaveableStateHolder()

                screenStates.SaveableStateProvider(currentScreen) {

                    when (currentScreen) {

                        "dashboard" -> DashboardScreen(
                            onNewAdjustmentClick = {
                                screenStates.removeState("adjustment")
                                screenStates.removeState("claim")
                                currentScreen = "adjustment"
                            }
                        )

                        "adjustment" -> AdjustmentScreen(
                            onNextClick = { date, selectedTerritory, selectedStockist ->

                                adjustmentDate = date
                                territory = selectedTerritory
                                stockist = selectedStockist

                                currentScreen = "claim"
                            },
                            onBack = { currentScreen = "dashboard" }
                        )

                        "claim" -> ClaimEntryScreen(
                            viewModel = adjustmentViewModel,
                            adjustmentDate = adjustmentDate,
                            territory = territory,
                            stockist = stockist,
                            onBack = { currentScreen = "adjustment" }
                        )
                    }
                }

            }
        }
    }
}