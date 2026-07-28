package com.saloon.app.notifications

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.ActivityCompat
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import com.saloon.app.R
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class NotificationHelper @Inject constructor(
    @ApplicationContext private val context: Context
) {
    companion object {
        const val CHANNEL_LOW_STOCK = "low_stock_channel"

        fun createChannels(context: Context) {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                val channel = NotificationChannel(
                    CHANNEL_LOW_STOCK,
                    context.getString(R.string.channel_low_stock),
                    NotificationManager.IMPORTANCE_HIGH
                ).apply {
                    description = context.getString(R.string.channel_low_stock_desc)
                }
                val manager = context.getSystemService(NotificationManager::class.java)
                manager?.createNotificationChannel(channel)
            }
        }
    }

    /**
     * Post a local low-stock notification immediately — works fully offline.
     * Uses the product name's hash as the notification ID so repeated
     * deductions for the same product update the existing notification
     * rather than spamming new ones.
     */
    fun postLowStockNotification(productName: String, currentStock: Double, unit: String) {
        if (ActivityCompat.checkSelfPermission(
                context, Manifest.permission.POST_NOTIFICATIONS
            ) != PackageManager.PERMISSION_GRANTED
        ) return

        val stockDisplay = if (currentStock == currentStock.toLong().toDouble()) {
            currentStock.toLong().toString()
        } else {
            "%.1f".format(currentStock)
        }

        val notification = NotificationCompat.Builder(context, CHANNEL_LOW_STOCK)
            .setSmallIcon(R.drawable.ic_warning)
            .setContentTitle(context.getString(R.string.low_stock_title))
            .setContentText("$productName is running low: $stockDisplay $unit remaining")
            .setStyle(
                NotificationCompat.BigTextStyle()
                    .bigText("$productName stock is at $stockDisplay $unit — consider restocking soon.")
            )
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setAutoCancel(true)
            .build()

        NotificationManagerCompat.from(context)
            .notify(productName.hashCode(), notification)
    }
}
