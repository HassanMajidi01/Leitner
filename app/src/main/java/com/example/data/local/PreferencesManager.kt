package com.example.data.local

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore by preferencesDataStore(name = "user_settings")

class PreferencesManager(private val context: Context) {

    companion object {
        private val API_BASE_URL_KEY = stringPreferencesKey("api_base_url")
        private val POSTGRES_DB_URL_KEY = stringPreferencesKey("postgres_db_url")
        private val AUTH_TOKEN_KEY = stringPreferencesKey("auth_token")
        private val USER_ROLE_KEY = stringPreferencesKey("user_role")
        private val USER_ID_KEY = stringPreferencesKey("user_id")

        const val DEFAULT_BASE_URL = "https://leitner-backend.liara.run"
        const val DEFAULT_POSTGRES_URL = "postgresql://root:jf1qmyZQTBSv2lGHb33ScQSJ@leitner:5432/postgres"
    }

    val apiBaseUrl: Flow<String> = context.dataStore.data.map { prefs ->
        prefs[API_BASE_URL_KEY] ?: DEFAULT_BASE_URL
    }

    val postgresDbUrl: Flow<String> = context.dataStore.data.map { prefs ->
        prefs[POSTGRES_DB_URL_KEY] ?: DEFAULT_POSTGRES_URL
    }

    val authToken: Flow<String?> = context.dataStore.data.map { prefs ->
        prefs[AUTH_TOKEN_KEY]
    }

    val userRole: Flow<String?> = context.dataStore.data.map { prefs ->
        prefs[USER_ROLE_KEY]
    }

    val userId: Flow<String?> = context.dataStore.data.map { prefs ->
        prefs[USER_ID_KEY]
    }

    suspend fun saveSession(token: String, role: String, userId: String) {
        context.dataStore.edit { prefs ->
            prefs[AUTH_TOKEN_KEY] = token
            prefs[USER_ROLE_KEY] = role
            prefs[USER_ID_KEY] = userId
        }
    }

    suspend fun updateBaseUrl(url: String) {
        context.dataStore.edit { prefs ->
            prefs[API_BASE_URL_KEY] = url.trimEnd('/')
        }
    }

    suspend fun updatePostgresUrl(url: String) {
        context.dataStore.edit { prefs ->
            prefs[POSTGRES_DB_URL_KEY] = url.trim()
        }
    }

    suspend fun clearSession() {
        context.dataStore.edit { prefs ->
            prefs.remove(AUTH_TOKEN_KEY)
            prefs.remove(USER_ROLE_KEY)
            prefs.remove(USER_ID_KEY)
        }
    }
}
