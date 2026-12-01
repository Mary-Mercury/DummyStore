package com.example.dummystore.data

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.stringPreferencesKey
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import java.io.IOException
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Хранилище сессии: здесь лежит только access-токен.
 * Данные пользователя намеренно не кэшируются — они запрашиваются через /auth/me.
 */
@Singleton
class UserPreferencesRepository @Inject constructor(
    private val dataStore: DataStore<Preferences>
) {
    private object Keys {
        val TOKEN = stringPreferencesKey("token")
    }

    /** Сохранённый access-токен или null, если пользователь не авторизован. */
    val token: Flow<String?> = dataStore.data
        .catch { e ->
            // Битый/недоступный файл DataStore не должен ронять приложение
            if (e is IOException) emit(emptyPreferences()) else throw e
        }
        .map { prefs -> prefs[Keys.TOKEN] }

    suspend fun saveToken(token: String) {
        dataStore.edit { prefs ->
            prefs[Keys.TOKEN] = token
        }
    }

    suspend fun clearSession() {
        dataStore.edit { prefs ->
            prefs.remove(Keys.TOKEN)
        }
    }
}
