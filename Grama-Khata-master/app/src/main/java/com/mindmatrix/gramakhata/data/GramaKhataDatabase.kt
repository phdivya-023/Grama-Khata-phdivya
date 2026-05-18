package com.mindmatrix.gramakhata.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [CustomerEntity::class, TransactionEntity::class],
    version = 1,
    exportSchema = true
)
abstract class GramaKhataDatabase : RoomDatabase() {
    abstract fun ledgerDao(): LedgerDao

    companion object {
        fun create(context: Context): GramaKhataDatabase {
            return Room.databaseBuilder(
                context.applicationContext,
                GramaKhataDatabase::class.java,
                "grama-khata.db"
            ).build()
        }
    }
}
