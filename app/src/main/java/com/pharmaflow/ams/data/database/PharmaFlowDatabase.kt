package com.pharmaflow.ams.data.database

import androidx.room.Database
import androidx.room.RoomDatabase
import com.pharmaflow.ams.data.dao.AdjustmentDao
import com.pharmaflow.ams.data.dao.SequenceDao
import com.pharmaflow.ams.data.entity.AdjustmentEntity
import com.pharmaflow.ams.data.entity.AdjustmentProductEntity
import com.pharmaflow.ams.data.entity.SequenceEntity

@Database(
    entities = [
        AdjustmentEntity::class,
        AdjustmentProductEntity::class,
        SequenceEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class PharmaFlowDatabase : RoomDatabase() {

    abstract fun adjustmentDao(): AdjustmentDao

    abstract fun sequenceDao(): SequenceDao
}