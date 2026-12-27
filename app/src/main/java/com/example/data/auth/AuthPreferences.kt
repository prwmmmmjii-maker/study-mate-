package com.example.data.auth

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.preferencesDataStore
import java.io.IOException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map

private val Context.studyMateAuthDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "studymate_auth_prefs"
)

class AuthPreferences(private val context: Context) {
    private object Keys {
        val HAS_SEEN_INTRO = booleanPreferencesKey("has_seen_intro")
    }

    val hasSeenIntroFlow: Flow<Boolean> = context.applicationContext.studyMateAuthDataStore.data
        .catch { exception ->
            if (exception is IOException) {
                emit(emptyPreferences())
            } else {
                throw exception
            }
        }
        .map { prefs -> prefs[Keys.HAS_SEEN_INTRO] ?: false }

    suspend fun hasSeenIntro(): Boolean = hasSeenIntroFlow.first()

    suspend fun markIntroSeen() {
        context.applicationContext.studyMateAuthDataStore.edit { prefs ->
            prefs[Keys.HAS_SEEN_INTRO] = true
        }
    }
}
