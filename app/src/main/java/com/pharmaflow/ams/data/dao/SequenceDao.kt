package com.pharmaflow.ams.data.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.pharmaflow.ams.data.entity.SequenceEntity

@Dao
interface SequenceDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSequence(
        sequence: SequenceEntity
    )

    @Update
    suspend fun updateSequence(
        sequence: SequenceEntity
    )

    @Query("""
        SELECT * FROM sequences
        WHERE hqCode = :hqCode
        AND year = :year
    """)
    suspend fun getSequence(
        hqCode: String,
        year: Int
    ): SequenceEntity?
}