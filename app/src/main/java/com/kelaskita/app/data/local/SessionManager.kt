package com.kelaskita.app.data.local

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.google.gson.Gson
import com.kelaskita.app.data.model.User
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.onEach

private val Context.sessionStore: DataStore<Preferences> by preferencesDataStore(name = "kelaskita_session")

/**
 * HP hanya menyimpan token sesi + data profil ringkas (cache) di DataStore.
 * Semua data lain (materi, tugas, nilai) selalu diambil dari server.
 */
class SessionManager(private val context: Context) {

    private val gson = Gson()

    @Volatile
    var cachedToken: String? = null
        private set

    val tokenFlow: Flow<String?> = context.sessionStore.data
        .map { it[KEY_TOKEN] }
        .onEach { cachedToken = it }

    val userFlow: Flow<User?> = context.sessionStore.data.map { prefs ->
        prefs[KEY_USER]?.let { json -> runCatching { gson.fromJson(json, User::class.java) }.getOrNull() }
    }

    suspend fun saveSession(token: String, user: User) {
        cachedToken = token
        context.sessionStore.edit {
            it[KEY_TOKEN] = token
            it[KEY_USER] = gson.toJson(user)
        }
    }

    suspend fun saveUser(user: User) {
        context.sessionStore.edit { it[KEY_USER] = gson.toJson(user) }
    }

    suspend fun clear() {
        cachedToken = null
        context.sessionStore.edit { it.clear() }
    }

    private companion object {
        val KEY_TOKEN = stringPreferencesKey("token")
        val KEY_USER = stringPreferencesKey("user")
    }
}
