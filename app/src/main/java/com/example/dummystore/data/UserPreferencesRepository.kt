package com.example.dummystore.data

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class UserPreferencesRepository @Inject constructor(
    private val dataStore: DataStore<Preferences>
) {
    private object Keys {
        val TOKEN = stringPreferencesKey("auth_token")
        val USER_ID = intPreferencesKey("user_id")
        val USERNAME = stringPreferencesKey("username")
        val GENDER = stringPreferencesKey("gender")
        val EMAIL = stringPreferencesKey("email")
        val IMAGE = stringPreferencesKey("user_image")
    }

    val userData: Flow<User?> = dataStore.data.map { prefs ->
        val token = prefs[Keys.TOKEN] ?: return@map null
        User(
            id = prefs[Keys.USER_ID] ?: 0,
            username = prefs[Keys.USERNAME] ?: "",
            email = prefs[Keys.EMAIL] ?: "",
            firstName = "",
            lastName = "",
            gender = "",
            image = prefs[Keys.IMAGE] ?: "",
            accessToken = token,
            refreshToken = ""
        )
    }

    suspend fun saveUser(user: User) {
        dataStore.edit { prefs ->
            prefs[Keys.TOKEN] = user.accessToken
            prefs[Keys.USER_ID] = user.id
            prefs[Keys.USERNAME] = user.username
            prefs[Keys.EMAIL] = user.email
            prefs[Keys.IMAGE] = user.image
        }
    }

    suspend fun clearSession() {
        dataStore.edit { it.clear() }
    }
}