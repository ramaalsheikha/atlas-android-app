package com.atlas.app.data.auth

import com.atlas.app.data.remote.AtlasApi
import com.atlas.app.data.remote.dto.RefreshRequestDto
import com.atlas.app.data.remote.dto.toDomain
import com.atlas.app.domain.model.Session
import dagger.Lazy
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import okhttp3.Authenticator
import okhttp3.Request
import okhttp3.Response
import okhttp3.Route

@Singleton
class TokenAuthenticator @Inject constructor(
    private val tokenStore: TokenStore,
    private val api: Lazy<AtlasApi>
) : Authenticator {

    private val lock = Any()

    override fun authenticate(route: Route?, response: Response): Request? {
        if (response.request.url.encodedPath.endsWith("/Auth/refresh")) return null
        if (responseCount(response) >= 3) return null

        synchronized(lock) {
            val currentToken = tokenStore.cachedToken
            val failedToken = response.request.header("Authorization")?.removePrefix("Bearer ")
            if (!currentToken.isNullOrBlank() && currentToken != failedToken) {
                return response.request.withToken(currentToken)
            }

            val refreshToken = runBlocking { tokenStore.refreshToken.first() }
            if (refreshToken.isNullOrBlank()) {
                tokenStore.expireSession()
                return null
            }

            val session = refresh(refreshToken)
            if (session == null) {
                tokenStore.expireSession()
                return null
            }

            runBlocking { tokenStore.save(session) }
            return response.request.withToken(session.token)
        }
    }

    private fun refresh(refreshToken: String): Session? = try {
        val result = api.get().refresh(RefreshRequestDto(refreshToken)).execute()
        if (result.isSuccessful) result.body()?.toDomain(fallbackEmail = "") else null
    } catch (e: Exception) {
        null
    }

    private fun Request.withToken(token: String): Request = newBuilder()
        .header("Authorization", "Bearer $token")
        .build()

    private fun responseCount(response: Response): Int {
        var count = 1
        var prior = response.priorResponse
        while (prior != null) {
            count++
            prior = prior.priorResponse
        }
        return count
    }
}
