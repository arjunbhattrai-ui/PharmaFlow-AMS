package com.pharmaflow.ams.data.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "adjustments")
data class AdjustmentEntity(

    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,

    val adjustmentNo: String,

    val adjustmentDate: String,

    val hqName: String,

    val hqCode: String,

    val stockist: String,

    val chemist: String,

    val invoiceNo: String,

    val invoiceDay: Int,

    val invoiceMonth: Int,

    val invoiceYear: Int,

    val invoiceImage: String,

    val status: String
)