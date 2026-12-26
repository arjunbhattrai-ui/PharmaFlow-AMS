package com.pharmaflow.ams.data.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "adjustment_products")
data class AdjustmentProductEntity(

    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,

    val adjustmentNo: String,

    val productName: String,

    val salesQty: Int,

    val adjustmentPercent: Double,

    val adjustmentQty: Int
)