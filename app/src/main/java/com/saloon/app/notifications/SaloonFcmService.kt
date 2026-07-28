package com.saloon.app.notifications

import android.util.Log
import com.google.firebase.messaging.FirebaseMessagingService
import com.google.firebase.messaging.RemoteMessage

/**
 * Handles incoming FCM push notifications (e.g. low-stock alerts triggered server-side).
 *
 * TODO: Implement server-side logic in Firebase Functions / Cloud Messaging to
 *       send notifications when unsynced low-stock events arrive on the server.
 */
class SaloonFcmService : FirebaseMessagingService() {

    override fun onMessageReceived(message: RemoteMessage) {
        super.onMessageReceived(message)
        Log.d(TAG, "FCM message received: ${message.data}")

        // TODO: Parse message.data and post a local notification via NotificationHelper
        //       Example data keys: "product_name", "current_stock", "unit"
    }

    override fun onNewToken(token: String) {
        super.onNewToken(token)
        Log.d(TAG, "New FCM token: $token")
        // TODO: Send this token to your backend / Firestore so the server
        //       can target this device for push notifications.
    }

    companion object {
        private const val TAG = "SaloonFcmService"
    }
}
