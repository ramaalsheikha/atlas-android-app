package com.atlas.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.ui.Modifier
import com.atlas.app.data.auth.TokenStore
import com.atlas.app.domain.model.SessionState
import com.atlas.app.domain.model.UserRole
import com.atlas.app.presentation.navigation.AtlasNavRoot
import com.atlas.app.presentation.theme.AtlasTheme
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject

@AndroidEntryPoint
class MainActivity : ComponentActivity() {

    @Inject
    lateinit var tokenStore: TokenStore

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            AtlasTheme {
                val session by tokenStore.sessionState.collectAsState()
                when (session) {
                    SessionState.Loading -> Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(MaterialTheme.colorScheme.background)
                    )
                    else -> {
                        val loggedIn = session as? SessionState.LoggedIn
                        key(loggedIn?.role) {
                            AtlasNavRoot(
                                startLoggedIn = loggedIn != null,
                                role = loggedIn?.role ?: UserRole.SME,
                                providerLabel = loggedIn?.providerLabel ?: "Company"
                            )
                        }
                    }
                }
            }
        }
    }
}