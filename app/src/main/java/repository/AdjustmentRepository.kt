package com.pharmaflow.ams.data.repository

import com.pharmaflow.ams.data.dao.AdjustmentDao
import com.pharmaflow.ams.data.dao.SequenceDao
import com.pharmaflow.ams.data.entity.AdjustmentEntity
import com.pharmaflow.ams.data.entity.AdjustmentProductEntity
import com.pharmaflow.ams.data.entity.SequenceEntity

class AdjustmentRepository(

    private val adjustmentDao: AdjustmentDao,
    private val sequenceDao: SequenceDao

) {

    suspend fun saveAdjustment(
        adjustment: AdjustmentEntity
    ) {
        adjustmentDao.insertAdjustment(adjustment)
    }

    suspend fun saveProducts(
        products: List<AdjustmentProductEntity>
    ) {
        adjustmentDao.insertProducts(products)
    }

    suspend fun getAllAdjustments() =
        adjustmentDao.getAllAdjustments()

    suspend fun getProducts(
        adjustmentNo: String
    ) =
        adjustmentDao.getProducts(adjustmentNo)

    suspend fun getSequence(
        hqCode: String,
        year: Int
    ) =
        sequenceDao.getSequence(hqCode, year)

    suspend fun insertSequence(
        sequence: SequenceEntity
    ) =
        sequenceDao.insertSequence(sequence)

    suspend fun updateSequence(
        sequence: SequenceEntity
    ) =
        sequenceDao.updateSequence(sequence)
}