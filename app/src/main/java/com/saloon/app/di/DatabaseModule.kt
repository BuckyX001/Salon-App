package com.saloon.app.di

import android.content.Context
import androidx.room.Room
import com.saloon.app.data.db.SaloonDatabase
import com.saloon.app.data.db.dao.ProductDao
import com.saloon.app.data.db.dao.ServiceTypeDao
import com.saloon.app.data.db.dao.StockAdjustmentDao
import com.saloon.app.data.db.dao.TransactionDao
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {

    @Provides
    @Singleton
    fun provideDatabase(@ApplicationContext context: Context): SaloonDatabase =
        Room.databaseBuilder(context, SaloonDatabase::class.java, SaloonDatabase.DATABASE_NAME)
            .fallbackToDestructiveMigration()
            .build()

    @Provides
    @Singleton
    fun provideServiceTypeDao(db: SaloonDatabase): ServiceTypeDao = db.serviceTypeDao()

    @Provides
    @Singleton
    fun provideProductDao(db: SaloonDatabase): ProductDao = db.productDao()

    @Provides
    @Singleton
    fun provideTransactionDao(db: SaloonDatabase): TransactionDao = db.transactionDao()

    @Provides
    @Singleton
    fun provideStockAdjustmentDao(db: SaloonDatabase): StockAdjustmentDao =
        db.stockAdjustmentDao()
}
