package com.atlas.app.presentation.portal

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.atlas.app.R
import com.atlas.app.data.auth.TokenStore
import com.atlas.app.domain.repository.AuthRepository
import com.atlas.app.presentation.common.AtlasCard
import com.atlas.app.presentation.common.GhostButton
import com.atlas.app.presentation.common.SectionLabel
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class PortalLink(
    val title: String,
    val subtitle: String,
    val onClick: () -> Unit
)

@HiltViewModel
class PortalProfileViewModel @Inject constructor(
    private val authRepository: AuthRepository,
    tokenStore: TokenStore
) : ViewModel() {

    val email: StateFlow<String> = tokenStore.email
        .map { it.orEmpty() }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), "")

    private val _signedOut = MutableStateFlow(false)
    val signedOut: StateFlow<Boolean> = _signedOut.asStateFlow()

    fun signOut() {
        viewModelScope.launch {
            authRepository.signOut()
            _signedOut.value = true
        }
    }
}

@Composable
fun PortalProfileScreen(
    portalLabel: String,
    links: List<PortalLink>,
    onSignedOut: () -> Unit,
    viewModel: PortalProfileViewModel = hiltViewModel()
) {
    val email by viewModel.email.collectAsStateWithLifecycle()
    val signedOut by viewModel.signedOut.collectAsStateWithLifecycle()

    LaunchedEffect(signedOut) {
        if (signedOut) onSignedOut()
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 24.dp)
    ) {
        Spacer(modifier = Modifier.height(24.dp))
        PortalHeader(
            sectionLabel = portalLabel,
            title = stringResource(R.string.common_tab_profile)
        )

        Spacer(modifier = Modifier.height(20.dp))
        AtlasCard(modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.padding(16.dp)) {
                SectionLabel(text = stringResource(R.string.portal_signed_in_as))
                Text(
                    text = email.ifBlank { portalLabel },
                    modifier = Modifier.padding(top = 6.dp),
                    style = MaterialTheme.typography.titleMedium
                )
                Text(
                    text = portalLabel,
                    modifier = Modifier.padding(top = 2.dp),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        if (links.isNotEmpty()) {
            Spacer(modifier = Modifier.height(20.dp))
            links.forEach { link ->
                ListRowCard(
                    title = link.title,
                    subtitle = link.subtitle,
                    onClick = link.onClick,
                    modifier = Modifier.padding(bottom = 10.dp)
                )
            }
        }

        Spacer(modifier = Modifier.height(20.dp))
        GhostButton(
            text = stringResource(R.string.portal_sign_out),
            onClick = viewModel::signOut,
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(modifier = Modifier.height(32.dp))
    }
}
