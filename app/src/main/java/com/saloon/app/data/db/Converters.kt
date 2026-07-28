package com.saloon.app.data.db

import androidx.room.TypeConverter
import com.saloon.app.data.db.entities.StockReason

class Converters {
    @TypeConverter
    fun fromStockReason(reason: StockReason): String = reason.name

    @TypeConverter
    fun toStockReason(name: String): StockReason = StockReason.valueOf(name)
}
