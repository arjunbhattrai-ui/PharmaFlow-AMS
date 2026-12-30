package com.pharmaflow.ams.data.dao

import androidx.room.*
import com.pharmaflow.ams.data.entity.AdjustmentEntity
import com.pharmaflow.ams.data.entity.AdjustmentProductEntity

@Dao
interface AdjustmentDao {

    // -----------------------------
    // Adjustment Header
    // -----------------------------

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAdjustment(
        adjustment: AdjustmentEntity
    ): Long

    @Update
    suspend fun updateAdjustment(
        adjustment: AdjustmentEntity
    )

    @Delete
    suspend fun deleteAdjustment(
        adjustment: AdjustmentEntity
    )

    @Query("SELECT * FROM adjustments ORDER BY id DESC")
    suspend fun getAllAdjustments(): List<AdjustmentEntity>

    @Query("SELECT adjustmentNo FROM adjustments")
    suspend fun getAdjustmentNumbers(): List<String>

    @Query("SELECT * FROM adjustments WHERE id = :id")
    suspend fun getAdjustmentById(
        id: Int
    ): AdjustmentEntity?

    // -----------------------------
    // Product Details
    // -----------------------------

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertProducts(
        products: List<AdjustmentProductEntity>
    )

    @Query("""
    SELECT * FROM adjustment_products
    WHERE adjustmentNo = :adjustmentNo
    ORDER BY id
""")
    suspend fun getProducts(
        adjustmentNo: String
    ): List<AdjustmentProductEntity>

    @Query("""
    DELETE FROM adjustment_products
    WHERE adjustmentNo = :adjustmentNo
""")
    suspend fun deleteProducts(
        adjustmentNo: String
    )
}