package com.saloon.app.data.db.entities

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey
import java.util.UUID

enum class StockReason { SERVICE_USE, MANUAL_RESTOCK, CORRECTION }

@Entity(tableName = "stock_adjustments")
data class StockAdjustmentEntity(
    @PrimaryKey
    @ColumnInfo(name = "id")
    val id: String = UUID.randomUUID().toString(),

    @ColumnInfo(name = "product_id")
    val productId: String,

    /**
     * Amount added (positive) or removed (negative) from stock.
     * e.g. -30 for 30 ml consumed, +500 for a restock of 500 ml.
     */
    @ColumnInfo(name = "quantity_changed")
    val quantityChanged: Double,

    @ColumnInfo(name = "reason")
    val reason: StockReason,

    @ColumnInfo(name = "timestamp")
    val timestamp: Long = System.currentTimeMillis(),

    /** Null for manual restocks / corrections; set to Transaction.id for service-use deductions. */
    @ColumnInfo(name = "transaction_id")
    val transactionId: String? = null,

    @ColumnInfo(name = "synced")
    val synced: Boolean = false
)
