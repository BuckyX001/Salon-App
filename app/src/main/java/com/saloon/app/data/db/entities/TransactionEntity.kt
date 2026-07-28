package com.saloon.app.data.db.entities

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey
import java.util.UUID

@Entity(tableName = "transactions")
data class TransactionEntity(
    @PrimaryKey
    @ColumnInfo(name = "id")
    val id: String = UUID.randomUUID().toString(),

    @ColumnInfo(name = "service_type_id")
    val serviceTypeId: String,

    /**
     * Snapshot of the service name at the time of check-in.
     * Preserved so history remains accurate even if the service is later renamed/deleted.
     */
    @ColumnInfo(name = "service_type_name")
    val serviceTypeName: String,

    /** Price actually charged, in LKR whole rupees. */
    @ColumnInfo(name = "price_charged")
    val priceCharged: Long,

    @ColumnInfo(name = "timestamp")
    val timestamp: Long = System.currentTimeMillis(),

    /** False until this record has been successfully pushed to Firestore. */
    @ColumnInfo(name = "synced")
    val synced: Boolean = false,

    @ColumnInfo(name = "is_deleted")
    val isDeleted: Boolean = false,

    @ColumnInfo(name = "updated_at")
    val updatedAt: Long = System.currentTimeMillis()
)
