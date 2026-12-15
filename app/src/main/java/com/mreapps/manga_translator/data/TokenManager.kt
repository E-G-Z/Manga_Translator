package com.mreapps.manga_translator.data

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

val Context.dataStore by preferencesDataStore(name = "auth_prefs")

class TokenManager(private val context: Context) {
    private val ACCESS_TOKEN_KEY = stringPreferencesKey("access_token")
    private val REFRESH_TOKEN_KEY = stringPreferencesKey("refresh_token")

    private val prefs = context.getSharedPreferences("auth", Context.MODE_PRIVATE)

    val accessToken: Flow<String?> = context.dataStore.data.map { prefs -> prefs[ACCESS_TOKEN_KEY] }
    val refreshToken: Flow<String?> = context.dataStore.data.map { prefs -> prefs[REFRESH_TOKEN_KEY] }

    suspend fun saveToken(accessToken: String, refreshToken: String){
        context.dataStore.edit { prefs ->
            prefs[ACCESS_TOKEN_KEY]
            prefs[REFRESH_TOKEN_KEY]
        }
    }

    suspend fun removeToken(accessToken: String, refreshToken: String){
        context.dataStore.edit { prefs ->
            prefs.remove(ACCESS_TOKEN_KEY)
            prefs.remove(REFRESH_TOKEN_KEY)
        }
    }

    fun getAccessToken() : String? {
        return prefs.getString("access_token", null)
    }

    fun getRefreshToken() : String? {
        return prefs.getString("refresh_token", null)
    }

}