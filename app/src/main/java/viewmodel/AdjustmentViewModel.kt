package com.pharmaflow.ams.viewmodel

import android.util.Log
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.pharmaflow.ams.data.entity.AdjustmentEntity
import com.pharmaflow.ams.data.entity.AdjustmentProductEntity
import com.pharmaflow.ams.data.repository.AdjustmentRepository
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch

/** saved is null when the save failed. */
data class SaveResult(val saved: AdjustmentEntity?)

class AdjustmentViewModel(
    private val repository: AdjustmentRepository
) : ViewModel() {

    var saving by mutableStateOf(false)
        private set

    var saveResult by mutableStateOf<SaveResult?>(null)
        private set

    fun saveDraft(
        adjustment: AdjustmentEntity,
        products: List<AdjustmentProductEntity>
    ) {
        if (saving) return
        saving = true

        viewModelScope.launch {
            saveResult = try {
                SaveResult(repository.saveDraft(adjustment, products))
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e("PharmaFlow", "Could not save draft", e)
                SaveResult(null)
            }
            saving = false
        }
    }

    fun saveResultShown() {
        saveResult = null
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