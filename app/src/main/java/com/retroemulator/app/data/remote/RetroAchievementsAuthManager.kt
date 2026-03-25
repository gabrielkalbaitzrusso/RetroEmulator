package com.retroemulator.app.data.remote

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.retroemulator.app.RetroEmulatorApp
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

/**
 * DataStore para preferências
 */
val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "settings")

/**
 * Gerenciador de autenticação do RetroAchievements
 */
class RetroAchievementsAuthManager {

    private val context = RetroEmulatorApp.appContext
    
    companion object {
        val USERNAME_KEY = stringPreferencesKey("ra_username")
        val TOKEN_KEY = stringPreferencesKey("ra_token")
        val IS_LOGGED_IN_KEY = stringPreferencesKey("ra_is_logged_in")
    }

    /**
     * Flow que indica se está logado
     */
    val isLoggedIn: Flow<Boolean> = context.dataStore.data.map { preferences ->
        preferences[TOKEN_KEY] != null
    }

    /**
     * Flow com o username salvo
     */
    val username: Flow<String?> = context.dataStore.data.map { preferences ->
        preferences[USERNAME_KEY]
    }

    /**
     * Salva credenciais
     */
    suspend fun saveCredentials(username: String, token: String) {
        context.dataStore.edit { preferences ->
            preferences[USERNAME_KEY] = username
            preferences[TOKEN_KEY] = token
            preferences[IS_LOGGED_IN_KEY] = "true"
        }
    }

    /**
     * Limpa credenciais (logout)
     */
    suspend fun clearCredentials() {
        context.dataStore.edit { preferences ->
            preferences.remove(USERNAME_KEY)
            preferences.remove(TOKEN_KEY)
            preferences.remove(IS_LOGGED_IN_KEY)
        }
    }

    /**
     * Obtém credenciais salvas
     */
    suspend fun getCredentials(): Pair<String?, String?> {
        return context.dataStore.data.map { preferences ->
            preferences[USERNAME_KEY] to preferences[TOKEN_KEY]
        }.first()
    }

    /**
     * Verifica se está logado (síncrono para uso rápido)
     */
    fun isLoggedInSync(): Boolean {
        return context.getSharedPreferences("ra_prefs", Context.MODE_PRIVATE)
            .getString("token", null) != null
    }

    /**
     * Salva credenciais de forma síncrona (fallback)
     */
    fun saveCredentialsSync(username: String, token: String) {
        context.getSharedPreferences("ra_prefs", Context.MODE_PRIVATE)
            .edit()
            .putString("username", username)
            .putString("token", token)
            .putBoolean("is_logged_in", true)
            .apply()
    }

    /**
     * Limpa credenciais de forma síncrona
     */
    fun clearCredentialsSync() {
        context.getSharedPreferences("ra_prefs", Context.MODE_PRIVATE)
            .edit()
            .clear()
            .apply()
    }

    /**
     * Obtém token salvo (síncrono)
     */
    fun getTokenSync(): String? {
        return context.getSharedPreferences("ra_prefs", Context.MODE_PRIVATE)
            .getString("token", null)
    }

    /**
     * Obtém username salvo (síncrono)
     */
    fun getUsernameSync(): String? {
        return context.getSharedPreferences("ra_prefs", Context.MODE_PRIVATE)
            .getString("username", null)
    }
}
