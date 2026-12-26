package com.pharmaflow.ams.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.pharmaflow.ams.data.entity.AdjustmentEntity
import com.pharmaflow.ams.data.entity.AdjustmentProductEntity
import com.pharmaflow.ams.data.repository.AdjustmentRepository
import kotlinx.coroutines.launch

class AdjustmentViewModel(
    private val repository: AdjustmentRepository
) : ViewModel() {

    fun saveAdjustment(
        adjustment: AdjustmentEntity,
        products: List<AdjustmentProductEntity>
    ) {
        viewModelScope.launch {

            repository.saveAdjustment(adjustment)

            repository.saveProducts(products)
        }
    }

    fun loadAdjustments(
        onResult: (List<AdjustmentEntity>) -> Unit
    ) {
        viewModelScope.launch {

            val adjustments =
                repository.getAllAdjustments()

            onResult(adjustments)
        }
    }

    fun loadProducts(
        adjustmentNo: String,
        onResult: (List<AdjustmentProductEntity>) -> Unit
    ) {
        viewModelScope.launch {

            val products =
                repository.getProducts(adjustmentNo)

            onResult(products)
        }
    }
}