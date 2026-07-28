package com.saloon.app.data.db.entities

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey
import java.util.UUID

@Entity(tableName = "service_types")
data class ServiceTypeEntity(
    @PrimaryKey
    @ColumnInfo(name = "id")
    val id: String = UUID.randomUUID().toString(),

    @ColumnInfo(name = "name")
    val name: String,

    /** Main category (e.g. "Hair", "Skin"). Empty string means uncategorised. */
    @ColumnInfo(name = "category", defaultValue = "")
    val category: String = "",

    /** Price in LKR (whole rupees). */
    @ColumnInfo(name = "price_rupees")
    val priceRupees: Long,

    @ColumnInfo(name = "is_active")
    val isActive: Boolean = true,

    /** Soft-delete flag — preserves transaction history. */
    @ColumnInfo(name = "is_deleted")
    val isDeleted: Boolean = false,

    @ColumnInfo(name = "updated_at")
    val updatedAt: Long = System.currentTimeMillis(),

    @ColumnInfo(name = "synced")
    val synced: Boolean = false
)
