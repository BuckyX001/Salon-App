package com.saloon.app.data.db.entities

import androidx.room.ColumnInfo

/** Flat result of a JOIN between service_product_cross_ref and products. */
data class ServiceProductRef(
    @ColumnInfo(name = "product_id") val productId: String,
    @ColumnInfo(name = "product_name") val productName: String,
    @ColumnInfo(name = "unit") val unit: String,
    @ColumnInfo(name = "quantity_per_use") val quantityPerUse: Double,
    @ColumnInfo(name = "current_stock") val currentStock: Double
)
