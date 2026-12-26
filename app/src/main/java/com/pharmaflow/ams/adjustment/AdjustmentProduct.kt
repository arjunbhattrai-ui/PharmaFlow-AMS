package com.pharmaflow.ams.adjustment

data class AdjustmentProduct(
    val productName: String,
    val salesQty: Int,
    val adjustmentPercent: Double,
    val adjustmentQty: Int
)