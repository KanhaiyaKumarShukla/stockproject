package com.example.stockplatform.data.local.database

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.example.stockplatform.data.local.dao.StockDao
import com.example.stockplatform.data.local.dao.WatchlistDao
import com.example.stockplatform.data.local.entity.StockEntity
import com.example.stockplatform.data.local.entity.WatchlistEntity
import com.example.stockplatform.data.model.WatchlistStockCrossRef

// data/local/StockDatabase.kt
@Database(
    entities = [StockEntity::class, WatchlistEntity::class, WatchlistStockCrossRef::class],
    version = 2,
    exportSchema = false
)
abstract class StockDatabase : RoomDatabase() {
    abstract fun stockDao(): StockDao
    abstract fun watchlistDao(): WatchlistDao

    companion object {
        @Volatile
        private var Instance: StockDatabase? = null

        fun getDatabase(context: Context): StockDatabase {
            return Instance ?: synchronized(this) {
                Room.databaseBuilder(
                    context.applicationContext,
                    StockDatabase::class.java,
                    "stock_db"
                )
                    .fallbackToDestructiveMigration()
                    .build()
                    .also { Instance = it }
            }
        }
    }
}
