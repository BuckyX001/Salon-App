package com.saloon.app.data.db.entities

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index

/**
 * Junction table linking a ServiceType to the Products it consumes,
 * including how much of each product is used per service.
 */
@Entity(
    tableName = "service_product_cross_ref",
    primaryKeys = ["service_type_id", "product_id"],
    foreignKeys = [
        ForeignKey(
            entity = ServiceTypeEntity::class,
            parentColumns = ["id"],
            childColumns = ["service_type_id"],
            onDelete = ForeignKey.CASCADE
        ),
        ForeignKey(
            entity = ProductEntity::class,
            parentColumns = ["id"],
            childColumns = ["product_id"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index("product_id")]
)
data class ServiceProductCrossRef(
    @ColumnInfo(name = "service_type_id")
    val serviceTypeId: String,

    @ColumnInfo(name = "product_id")
    val productId: String,

    /** Amount of this product consumed each time the service is performed. */
    @ColumnInfo(name = "quantity_per_use")
    val quantityPerUse: Double
)
