package com.example.sipengembangandiridtedi.data.local

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "auth_prefs")

/**
 * Pengelola penyimpanan token autentikasi (Bearer token dari Laravel Sanctum) dan role pengguna
 * menggunakan DataStore Preferences.
 */
class TokenManager(private val context: Context) {

    companion object {
        private val SANCTUM_TOKEN_KEY = stringPreferencesKey("sanctum_bearer_token")
        private val USER_ROLE_KEY = stringPreferencesKey("user_role")
    }

    /**
     * Flow untuk mendapatkan token Sanctum (Bearer token).
     */
    val tokenFlow: Flow<String?> = context.dataStore.data.map { preferences ->
        preferences[SANCTUM_TOKEN_KEY]
    }

    /**
     * Flow untuk mendapatkan role pengguna.
     */
    val userRoleFlow: Flow<String?> = context.dataStore.data.map { preferences ->
        preferences[USER_ROLE_KEY]
    }

    /**
     * Menyimpan Bearer token dari Laravel Sanctum dan role pengguna ke DataStore.
     */
    suspend fun saveToken(token: String, role: String? = null) {
        context.dataStore.edit { preferences ->
            preferences[SANCTUM_TOKEN_KEY] = token
            if (role != null) {
                preferences[USER_ROLE_KEY] = role
            }
        }
    }

    /**
     * Menghapus token dan role dari DataStore (logout).
     */
    suspend fun clearToken() {
        context.dataStore.edit { preferences ->
            preferences.remove(SANCTUM_TOKEN_KEY)
            preferences.remove(USER_ROLE_KEY)
        }
    }
}
