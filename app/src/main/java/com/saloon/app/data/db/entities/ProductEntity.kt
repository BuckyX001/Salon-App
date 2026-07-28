package com.saloon.app.data.db.entities

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey
import java.util.UUID

@Entity(tableName = "products")
data class ProductEntity(
    @PrimaryKey
    @ColumnInfo(name = "id")
    val id: String = UUID.randomUUID().toString(),

    @ColumnInfo(name = "name")
    val name: String,

    /** Category of the product. Empty string means uncategorised. */
    @ColumnInfo(name = "category", defaultValue = "")
    val category: String = "",

    /** Unit of measure: ml, g, pcs, etc. */
    @ColumnInfo(name = "unit")
    val unit: String,

    @ColumnInfo(name = "current_stock")
    val currentStock: Double,

    @ColumnInfo(name = "low_stock_threshold")
    val lowStockThreshold: Double,

    @ColumnInfo(name = "is_active")
    val isActive: Boolean = true,

    /**
     * True once a low-stock notification has been fired for this crossing.
     * Reset to false when stock is restocked above threshold.
     */
    @ColumnInfo(name = "low_stock_notified")
    val lowStockNotified: Boolean = false,

    @ColumnInfo(name = "is_deleted")
    val isDeleted: Boolean = false,

    @ColumnInfo(name = "updated_at")
    val updatedAt: Long = System.currentTimeMillis(),

    @ColumnInfo(name = "synced")
    val synced: Boolean = false
)
