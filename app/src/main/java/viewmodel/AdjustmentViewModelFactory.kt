package com.pharmaflow.ams.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.pharmaflow.ams.data.repository.AdjustmentRepository

class AdjustmentViewModelFactory(
    private val repository: AdjustmentRepository
) : ViewModelProvider.Factory {

    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(
        modelClass: Class<T>
    ): T {

        if (modelClass.isAssignableFrom(AdjustmentViewModel::class.java)) {

            return AdjustmentViewModel(
                repository
            ) as T
        }

        throw IllegalArgumentException(
            "Unknown ViewModel class"
        )
    }
}