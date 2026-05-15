package com.suryashakti.solar.data.db

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.suryashakti.solar.data.model.Appliance
import com.suryashakti.solar.data.model.EnergyLog
import com.suryashakti.solar.data.model.SaleTransaction

@Database(entities = [EnergyLog::class, Appliance::class, SaleTransaction::class], version = 6, exportSchema = false)
abstract class AppDatabase : RoomDatabase() {

    abstract fun energyDao(): EnergyDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getInstance(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.getApplicationContext(),
                    AppDatabase::class.java,
                    "surya_shakti_db"
                ).fallbackToDestructiveMigration().build()
                INSTANCE = instance
                instance
            }
        }
    }
}
