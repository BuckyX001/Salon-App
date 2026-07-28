package com.saloon.app.data.db.entities

import androidx.room.ColumnInfo

/** Aggregated per-day statistics returned by the dashboard query. */
data class DailyStats(
    @ColumnInfo(name = "date_label") val dateLabel: String,  // "YYYY-MM-DD"
    @ColumnInfo(name = "count") val count: Int,
    @ColumnInfo(name = "earnings") val earnings: Long         // LKR
)
