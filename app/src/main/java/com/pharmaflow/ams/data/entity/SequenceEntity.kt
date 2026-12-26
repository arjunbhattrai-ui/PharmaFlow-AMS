package com.pharmaflow.ams.data.entity

import androidx.room.Entity

@Entity(
    tableName = "sequences",
    primaryKeys = ["hqCode", "year"]
)
data class SequenceEntity(

    val hqCode: String,

    val year: Int,

    val lastNumber: Int

)