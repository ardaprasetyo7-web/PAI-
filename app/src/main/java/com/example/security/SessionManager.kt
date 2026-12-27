package com.example.security

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.sessionDataStore by preferencesDataStore(name = "pai_attend_session")

class SessionManager(private val context: Context) {
    companion object {
        private val KEY_USER_ID = longPreferencesKey("active_user_id")
        private val KEY_DARK_MODE = booleanPreferencesKey("dark_mode_enabled")
    }

    val activeUserIdFlow: Flow<Long?> = context.sessionDataStore.data.map { prefs ->
        val id = prefs[KEY_USER_ID] ?: -1L
        if (id > 0L) id else null
    }

    val darkModeFlow: Flow<Boolean> = context.sessionDataStore.data.map { prefs ->
        prefs[KEY_DARK_MODE] ?: false
    }

    suspend fun saveSession(userId: Long) {
        context.sessionDataStore.edit { prefs ->
            prefs[KEY_USER_ID] = userId
        }
    }

    suspend fun clearSession() {
        context.sessionDataStore.edit { prefs ->
            prefs.remove(KEY_USER_ID)
        }
    }

    suspend fun setDarkMode(enabled: Boolean) {
        context.sessionDataStore.edit { prefs ->
            prefs[KEY_DARK_MODE] = enabled
        }
    }
}
