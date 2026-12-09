package com.example.ternakku.data.local

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore by preferencesDataStore(
    name = "user_preferences"
)

class TokenManager(context: Context) {

    private val dataStore = context.dataStore

    companion object {
        private val TOKEN_KEY = stringPreferencesKey("jwt_token")
        private val USER_ID_KEY = intPreferencesKey("user_id")
        private val USERNAME_KEY = stringPreferencesKey("username")
    }

    // Menyimpan token dan informasi pengguna
    suspend fun saveToken(
        token: String,
        userId: Int,
        username: String
    ) {
        dataStore.edit { preferences ->
            preferences[TOKEN_KEY] = token
            preferences[USER_ID_KEY] = userId
            preferences[USERNAME_KEY] = username
        }
    }

    // Mengambil token
    val token: Flow<String?> = dataStore.data.map {
        it[TOKEN_KEY]
    }

    // Mengambil ID pengguna
    val userId: Flow<Int?> = dataStore.data.map {
        it[USER_ID_KEY]
    }

    // Mengambil username
    val username: Flow<String?> = dataStore.data.map {
        it[USERNAME_KEY]
    }

    // Menghapus data login saat logout
    suspend fun clearToken() {
        dataStore.edit { preferences ->
            preferences.clear()
        }
    }
}
