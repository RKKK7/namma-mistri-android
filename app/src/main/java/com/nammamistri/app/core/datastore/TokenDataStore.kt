package com.nammamistri.app.core.datastore

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

private val Context.dataStore by preferencesDataStore(name = "namma_mistri_prefs")

@Singleton
class TokenDataStore @Inject constructor(
    @ApplicationContext private val context: Context
) {
    companion object {
        val TOKEN_KEY    = stringPreferencesKey("jwt_token")
        val ROLE_KEY     = stringPreferencesKey("user_role")
        val USER_ID_KEY  = stringPreferencesKey("user_id")
        val NAME_KEY     = stringPreferencesKey("user_name")
        val LANGUAGE_KEY = stringPreferencesKey("language")
    }

    suspend fun saveLoginData(token: String, userId: String, role: String, name: String) {
        context.dataStore.edit {
            it[TOKEN_KEY]   = token
            it[USER_ID_KEY] = userId
            it[ROLE_KEY]    = role
            it[NAME_KEY]    = name
        }
    }

    suspend fun saveLanguage(lang: String) {
        context.dataStore.edit { it[LANGUAGE_KEY] = lang }
    }

    suspend fun clearAll() {
        context.dataStore.edit { it.clear() }
    }

    val tokenFlow:    Flow<String?> = context.dataStore.data.map { it[TOKEN_KEY] }
    val roleFlow:     Flow<String?> = context.dataStore.data.map { it[ROLE_KEY] }
    val userIdFlow:   Flow<String?> = context.dataStore.data.map { it[USER_ID_KEY] }
    val nameFlow:     Flow<String?> = context.dataStore.data.map { it[NAME_KEY] }
    val languageFlow: Flow<String?> = context.dataStore.data.map { it[LANGUAGE_KEY] }
}