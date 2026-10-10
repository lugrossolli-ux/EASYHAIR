package com.example.myapp1.data

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

val Context.dataStore by preferencesDataStore(name = "auth_prefs")

object TokenDataStore {

    private val TOKEN_KEY = stringPreferencesKey("jwt_token")
    private val ROLES_KEY = stringPreferencesKey("user_roles")

    // Guarda el token y los roles
    suspend fun saveToken(context: Context, token: String, roles: List<String>) {
        context.dataStore.edit { prefs ->
            prefs[TOKEN_KEY] = token
            prefs[ROLES_KEY] = roles.joinToString(",")
        }
    }

    // Lee el token
    fun getToken(context: Context): Flow<String?> {
        return context.dataStore.data.map { prefs ->
            prefs[TOKEN_KEY]
        }
    }

    // Lee los roles
    fun getRoles(context: Context): Flow<List<String>> {
        return context.dataStore.data.map { prefs ->
            prefs[ROLES_KEY]?.split(",") ?: emptyList()
        }
    }

    // Borra todo (logout)
    suspend fun clearToken(context: Context) {
        context.dataStore.edit { it.clear() }
    }
}