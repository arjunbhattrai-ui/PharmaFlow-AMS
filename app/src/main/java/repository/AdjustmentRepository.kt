package com.pharmaflow.ams.data.repository

import androidx.room.withTransaction
import com.pharmaflow.ams.data.database.PharmaFlowDatabase
import com.pharmaflow.ams.data.entity.AdjustmentEntity
import com.pharmaflow.ams.data.entity.AdjustmentProductEntity
import com.pharmaflow.ams.data.entity.SequenceEntity

class AdjustmentRepository(

    private val database: PharmaFlowDatabase

) {

    private val adjustmentDao = database.adjustmentDao()
    private val sequenceDao = database.sequenceDao()

    /**
     * Saves the claim and its products together, or not at all.
     * A new claim (blank adjustmentNo) gets the next free number;
     * a claim that already has one is updated in place.
     */
    suspend fun saveDraft(
        adjustment: AdjustmentEntity,
        products: List<AdjustmentProductEntity>
    ): AdjustmentEntity = database.withTransaction {

        val numbered =
            if (adjustment.adjustmentNo.isBlank())
                adjustment.copy(adjustmentNo = nextAdjustmentNo())
            else
                adjustment

        val id = adjustmentDao.insertAdjustment(numbered).toInt()

        adjustmentDao.deleteProducts(numbered.adjustmentNo)
        adjustmentDao.insertProducts(
            products.map { it.copy(adjustmentNo = numbered.adjustmentNo) }
        )

        numbered.copy(id = id)
    }

    // One running number for the whole phone, stored in the sequences table.
    // The first time, it continues after any claims saved by older versions.
    private suspend fun nextAdjustmentNo(): String {

        val last = sequenceDao.getSequence(NUMBER_PREFIX, 0)?.lastNumber
            ?: adjustmentDao.getAdjustmentNumbers()
                .mapNotNull { it.substringAfterLast('-').toIntOrNull() }
                .maxOrNull()
            ?: 0

        val next = last + 1

        sequenceDao.insertSequence(SequenceEntity(NUMBER_PREFIX, 0, next))

        return "$NUMBER_PREFIX-${next.toString().padStart(6, '0')}"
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

    private companion object {
        const val NUMBER_PREFIX = "AUTO"
    }
}
