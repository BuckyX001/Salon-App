package com.saloon.app.data.db

import androidx.room.AutoMigration
import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import com.saloon.app.data.db.dao.ProductDao
import com.saloon.app.data.db.dao.ServiceTypeDao
import com.saloon.app.data.db.dao.StockAdjustmentDao
import com.saloon.app.data.db.dao.TransactionDao
import com.saloon.app.data.db.entities.*

@Database(
    entities = [
        ServiceTypeEntity::class,
        ProductEntity::class,
        ServiceProductCrossRef::class,
        TransactionEntity::class,
        StockAdjustmentEntity::class
    ],
    version = 3,
    exportSchema = true,
    autoMigrations = [
        AutoMigration(from = 1, to = 2),
        AutoMigration(from = 2, to = 3)
    ]
)
@TypeConverters(Converters::class)
abstract class SaloonDatabase : RoomDatabase() {

    abstract fun serviceTypeDao(): ServiceTypeDao
    abstract fun productDao(): ProductDao
    abstract fun transactionDao(): TransactionDao
    abstract fun stockAdjustmentDao(): StockAdjustmentDao

    companion object {
        const val DATABASE_NAME = "saloon_db"
    }
}
