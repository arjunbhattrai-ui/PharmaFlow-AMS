package com.pharmaflow.ams.data.database

import android.content.Context
import androidx.room.Room

object DatabaseProvider {

    @Volatile
    private var INSTANCE: PharmaFlowDatabase? = null

    fun getDatabase(context: Context): PharmaFlowDatabase {

        return INSTANCE ?: synchronized(this) {

            val instance = Room.databaseBuilder(
                context.applicationContext,
                PharmaFlowDatabase::class.java,
                "pharmaflow_database"
            )
                .build()

            INSTANCE = instance

            instance
        }
    }
}