package com.example.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.model.AuthSession
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "nmh_prefs")

class SessionStore(private val context: Context) {

    private object Keys {
        val LANG = stringPreferencesKey("nmh_lang")
        val UID = stringPreferencesKey("auth_uid")
        val EMAIL = stringPreferencesKey("auth_email")
        val DISPLAY_NAME = stringPreferencesKey("auth_display_name")
        val ID_TOKEN = stringPreferencesKey("auth_id_token")
        val REFRESH_TOKEN = stringPreferencesKey("auth_refresh_token")
        val EXPIRY_MS = longPreferencesKey("auth_expiry_ms")
    }

    val languageFlow: Flow<String> = context.dataStore.data.map { prefs ->
        prefs[Keys.LANG] ?: "bn"
    }

    val sessionFlow: Flow<AuthSession?> = context.dataStore.data.map { prefs ->
        val uid = prefs[Keys.UID]
        val token = prefs[Keys.ID_TOKEN]
        val refresh = prefs[Keys.REFRESH_TOKEN]
        if (uid.isNullOrBlank() || token.isNullOrBlank() || refresh.isNullOrBlank()) {
            null
        } else {
            AuthSession(
                uid = uid,
                email = prefs[Keys.EMAIL].orEmpty(),
                displayName = prefs[Keys.DISPLAY_NAME].orEmpty(),
                idToken = token,
                refreshToken = refresh,
                expiryEpochMs = prefs[Keys.EXPIRY_MS] ?: 0L
            )
        }
    }

    suspend fun getLanguage(): String = languageFlow.first()

    suspend fun setLanguage(lang: String) {
        context.dataStore.edit { it[Keys.LANG] = lang }
    }

    suspend fun getSession(): AuthSession? = sessionFlow.first()

    suspend fun saveSession(session: AuthSession) {
        context.dataStore.edit { prefs ->
            prefs[Keys.UID] = session.uid
            prefs[Keys.EMAIL] = session.email
            prefs[Keys.DISPLAY_NAME] = session.displayName
            prefs[Keys.ID_TOKEN] = session.idToken
            prefs[Keys.REFRESH_TOKEN] = session.refreshToken
            prefs[Keys.EXPIRY_MS] = session.expiryEpochMs
        }
    }

    suspend fun clearSession() {
        context.dataStore.edit { prefs ->
            prefs.remove(Keys.UID)
            prefs.remove(Keys.EMAIL)
            prefs.remove(Keys.DISPLAY_NAME)
            prefs.remove(Keys.ID_TOKEN)
            prefs.remove(Keys.REFRESH_TOKEN)
            prefs.remove(Keys.EXPIRY_MS)
        }
    }
}
