package com.upchiapas.kt_demohilt.core.session

import kotlinx.coroutines.runBlocking
import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import dagger.hilt.android.qualifiers.ApplicationContext
import jakarta.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch

private val Context.andaraDataStore by preferencesDataStore(name = "andara_session")

@Singleton
class DataStoreSessionManager @Inject constructor(
    @ApplicationContext private val context: Context,
) : SessionManager {

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private val _token = MutableStateFlow<String?>(null)

    init {
        scope.launch {
            val stored = context.andaraDataStore.data.first()[Keys.TOKEN]
            _token.compareAndSet(null, stored) // no pisar un login que ocurrió mientras cargaba
        }
    }

    /** En frío el token aún puede estar cargándose: se lee de DataStore (hilo de OkHttp). */
    override val currentToken: String?
        get() = _token.value ?: runBlocking { context.andaraDataStore.data.first()[Keys.TOKEN] }

    override val session: Flow<UserSession?> = context.andaraDataStore.data.map { prefs ->
        val token = prefs[Keys.TOKEN] ?: return@map null
        UserSession(
            token = token,
            userId = prefs[Keys.USER_ID].orEmpty(),
            role = prefs[Keys.ROLE]
                ?.let { runCatching { UserRole.valueOf(it) }.getOrNull() }
                ?: UserRole.EXPLORER,
            name = prefs[Keys.NAME].orEmpty(),
            email = prefs[Keys.EMAIL].orEmpty(),
        )
    }

    override suspend fun saveSession(session: UserSession) {
        // Primero en memoria: quien reaccione a la nueva sesión ya encuentra el token.
        _token.value = session.token
        context.andaraDataStore.edit { prefs ->
            prefs[Keys.TOKEN] = session.token
            prefs[Keys.USER_ID] = session.userId
            prefs[Keys.ROLE] = session.role.name
            prefs[Keys.NAME] = session.name
            prefs[Keys.EMAIL] = session.email
        }
    }

    override suspend fun clearSession() {
        _token.value = null
        context.andaraDataStore.edit { it.clear() }
    }

    private object Keys {
        val TOKEN = stringPreferencesKey("token")
        val USER_ID = stringPreferencesKey("user_id")
        val ROLE = stringPreferencesKey("role")
        val NAME = stringPreferencesKey("name")
        val EMAIL = stringPreferencesKey("email")
    }
}
