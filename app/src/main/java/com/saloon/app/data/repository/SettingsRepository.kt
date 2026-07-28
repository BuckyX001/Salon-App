package com.saloon.app.data.repository

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.*
import androidx.datastore.preferences.preferencesDataStoreFile
import androidx.datastore.preferences.core.edit
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import java.security.MessageDigest
import javax.inject.Inject
import javax.inject.Singleton
import android.content.Context
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.preferencesDataStore
import dagger.hilt.android.qualifiers.ApplicationContext
import androidx.datastore.core.handlers.ReplaceFileCorruptionHandler
import androidx.datastore.preferences.core.PreferenceDataStoreFactory

@Singleton
class SettingsRepository @Inject constructor(
    @ApplicationContext private val context: Context
) {
    private val dataStore: DataStore<Preferences> = PreferenceDataStoreFactory.create(
        corruptionHandler = ReplaceFileCorruptionHandler { emptyPreferences() },
        produceFile = { context.preferencesDataStoreFile("saloon_settings") }
    )

    private object Keys {
        val PIN_HASH = stringPreferencesKey("pin_hash")
        val PIN_SET = booleanPreferencesKey("pin_set")
        val LOW_STOCK_NOTIFICATIONS = booleanPreferencesKey("low_stock_notifications")
        val LAST_SYNCED_AT = longPreferencesKey("last_synced_at")
        val THEME_MODE = intPreferencesKey("theme_mode")
    }

    val isPinSet: Flow<Boolean> = dataStore.data.map { it[Keys.PIN_SET] ?: false }

    val lowStockNotificationsEnabled: Flow<Boolean> =
        dataStore.data.map { it[Keys.LOW_STOCK_NOTIFICATIONS] ?: true }

    val lastSyncedAt: Flow<Long> = dataStore.data.map { it[Keys.LAST_SYNCED_AT] ?: 0L }

    val themeMode: Flow<Int> = dataStore.data.map { it[Keys.THEME_MODE] ?: 0 }

    suspend fun setPinHash(pin: String) {
        val hash = hashPin(pin)
        dataStore.edit { prefs ->
            prefs[Keys.PIN_HASH] = hash
            prefs[Keys.PIN_SET] = true
        }
    }

    suspend fun verifyPin(pin: String): Boolean {
        val hash = hashPin(pin)
        val stored = dataStore.data.first()[Keys.PIN_HASH] ?: return false
        return hash == stored
    }

    suspend fun resetPin() {
        dataStore.edit { prefs ->
            prefs.remove(Keys.PIN_HASH)
            prefs[Keys.PIN_SET] = false
        }
    }

    suspend fun setLowStockNotificationsEnabled(enabled: Boolean) {
        dataStore.edit { prefs -> prefs[Keys.LOW_STOCK_NOTIFICATIONS] = enabled }
    }

    suspend fun setLastSyncedAt(timestamp: Long) {
        dataStore.edit { prefs -> prefs[Keys.LAST_SYNCED_AT] = timestamp }
    }

    suspend fun setThemeMode(mode: Int) {
        dataStore.edit { prefs -> prefs[Keys.THEME_MODE] = mode }
    }

    /**
     * Salted SHA-256 hash of the PIN.
     * The salt is constant per app install — no need for per-user salt
     * on a single-owner barber device (v1 assumption).
     */
    private fun hashPin(pin: String): String {
        val salt = "saloon_pin_v1_\$alt!"
        val digest = MessageDigest.getInstance("SHA-256")
        return digest.digest((salt + pin).toByteArray())
            .joinToString("") { "%02x".format(it) }
    }
}
