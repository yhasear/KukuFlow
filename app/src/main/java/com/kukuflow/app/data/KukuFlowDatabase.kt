package com.kukuflow.app.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [
        Batch::class,
        Expense::class,
        Sale::class,
        MortalityLog::class,
        FeedLog::class,
        VaccineTask::class
    ],
    version = 1,
    exportSchema = false
)
abstract class KukuFlowDatabase : RoomDatabase() {
    abstract fun dao(): KukuFlowDao

    companion object {
        @Volatile
        private var INSTANCE: KukuFlowDatabase? = null

        fun getInstance(context: Context): KukuFlowDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    KukuFlowDatabase::class.java,
                    "kukuflow.db"
                ).build().also { INSTANCE = it }
            }
        }
    }
}
