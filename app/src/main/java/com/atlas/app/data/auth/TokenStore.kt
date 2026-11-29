package com.atlas.app.data.auth

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.atlas.app.domain.model.Session
import com.atlas.app.domain.model.SessionState
import com.atlas.app.domain.model.UserRole
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

private val Context.sessionDataStore: DataStore<Preferences> by preferencesDataStore(name = "atlas_session")

@Singleton
class TokenStore @Inject constructor(@ApplicationContext context: Context) {

    private val dataStore = context.sessionDataStore
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    val sessionState: StateFlow<SessionState> = dataStore.data
        .map { prefs ->
            val stored = prefs[KEY_TOKEN]
            if (stored.isNullOrBlank()) {
                SessionState.LoggedOut
            } else {
                val claims = JwtDecoder.decode(stored)
                SessionState.LoggedIn(
                    token = stored,
                    role = UserRole.fromClaim(prefs[KEY_ROLE] ?: claims?.role),
                    providerLabel = prefs[KEY_PROVIDER_LABEL]
                        ?: UserRole.providerLabel(claims?.role),
                    email = prefs[KEY_EMAIL] ?: claims?.email.orEmpty()
                )
            }
        }
        .stateIn(scope, SharingStarted.Eagerly, SessionState.Loading)

    val token: Flow<String?> = dataStore.data.map { it[KEY_TOKEN] }
    val refreshToken: Flow<String?> = dataStore.data.map { it[KEY_REFRESH_TOKEN] }
    val accountId: Flow<Int?> = dataStore.data.map { it[KEY_ACCOUNT_ID] }
    val email: Flow<String?> = dataStore.data.map { it[KEY_EMAIL] }

    val cachedToken: String?
        get() = (sessionState.value as? SessionState.LoggedIn)?.token

    val role: Flow<UserRole> = dataStore.data.map { UserRole.fromClaim(it[KEY_ROLE]) }

    suspend fun save(session: Session) {
        dataStore.edit {
            it[KEY_TOKEN] = session.token
            it[KEY_REFRESH_TOKEN] = session.refreshToken
            it[KEY_ACCOUNT_ID] = session.accountId
            it[KEY_EMAIL] = session.email
            it[KEY_ROLE] = session.role.name
            it[KEY_PROVIDER_LABEL] = session.providerLabel
        }
    }

    suspend fun clear() {
        dataStore.edit { it.clear() }
    }

    fun expireSession() {
        scope.launch { clear() }
    }

    private companion object {
        val KEY_TOKEN = stringPreferencesKey("token")
        val KEY_REFRESH_TOKEN = stringPreferencesKey("refresh_token")
        val KEY_ACCOUNT_ID = intPreferencesKey("account_id")
        val KEY_EMAIL = stringPreferencesKey("email")
        val KEY_ROLE = stringPreferencesKey("role")
        val KEY_PROVIDER_LABEL = stringPreferencesKey("provider_label")
    }
}