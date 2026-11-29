package com.atlas.app.presentation.admin

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.atlas.app.R
import com.atlas.app.domain.model.AdminUser
import com.atlas.app.presentation.common.AtlasCard
import com.atlas.app.presentation.common.EmptyContent
import com.atlas.app.presentation.common.ErrorContent
import com.atlas.app.presentation.common.LoadingContent
import com.atlas.app.presentation.common.ScreenHeader
import com.atlas.app.presentation.common.SectionLabel
import com.atlas.app.presentation.common.UiState
import com.atlas.app.presentation.portal.TextPill
import com.atlas.app.presentation.portal.titleCase
import com.atlas.app.presentation.portal.RefreshOnResume

@Composable
fun AdminUsersScreen(
    onBack: () -> Unit,
    viewModel: AdminUsersViewModel = hiltViewModel()
) {
    RefreshOnResume(viewModel::load)

    val state by viewModel.uiState.collectAsStateWithLifecycle()

    Column(modifier = Modifier.fillMaxSize().padding(horizontal = 24.dp)) {
        ScreenHeader(
            sectionLabel = stringResource(R.string.portal_admin),
            title = stringResource(R.string.admin_users_title),
            onBack = onBack
        )
        when (val current = state) {
            is UiState.Loading -> LoadingContent()
            is UiState.Error -> ErrorContent(message = current.message, onRetry = viewModel::load)
            is UiState.Success -> {
                if (current.data.users.isEmpty()) {
                    EmptyContent(
                        title = stringResource(R.string.admin_users_empty),
                        subtitle = stringResource(R.string.admin_users_empty_sub)
                    )
                } else {
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = androidx.compose.foundation.layout.PaddingValues(
                            top = 16.dp,
                            bottom = 32.dp
                        ),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        items(current.data.users, key = { it.accountId }) { user ->
                            UserCard(
                                user = user,
                                busy = current.data.updatingId == user.accountId,
                                onStatus = { viewModel.updateStatus(user.accountId, it) }
                            )
                        }
                        if (current.data.audit.isNotEmpty()) {
                            item {
                                Spacer(modifier = Modifier.height(16.dp))
                                SectionLabel(text = stringResource(R.string.admin_audit_title))
                            }
                            items(current.data.audit, key = { "audit-${it.id}" }) { entry ->
                                AtlasCard(modifier = Modifier.fillMaxWidth()) {
                                    Column(modifier = Modifier.padding(14.dp)) {
                                        Text(
                                            text = "${titleCase(entry.action)} · ${titleCase(entry.entityType)}",
                                            style = MaterialTheme.typography.titleSmall
                                        )
                                        Text(
                                            text = entry.detail ?: entry.timestamp,
                                            modifier = Modifier.padding(top = 4.dp),
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun UserCard(
    user: AdminUser,
    busy: Boolean,
    onStatus: (String) -> Unit
) {
    AtlasCard(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = user.profileName?.takeIf { it.isNotBlank() } ?: user.email,
                        style = MaterialTheme.typography.titleSmall
                    )
                    Text(
                        text = "${user.email} · ${titleCase(user.accountType)}",
                        modifier = Modifier.padding(top = 4.dp),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                TextPill(text = titleCase(user.accountStatus))
            }
            Row(modifier = Modifier.padding(top = 4.dp)) {
                TextButton(onClick = { onStatus("verify") }, enabled = !busy) {
                    Text(text = stringResource(R.string.admin_users_verify))
                }
                TextButton(onClick = { onStatus("review") }, enabled = !busy) {
                    Text(text = stringResource(R.string.admin_users_review))
                }
                TextButton(onClick = { onStatus("suspend") }, enabled = !busy) {
                    Text(text = stringResource(R.string.admin_users_suspend))
                }
            }
        }
    }
}
