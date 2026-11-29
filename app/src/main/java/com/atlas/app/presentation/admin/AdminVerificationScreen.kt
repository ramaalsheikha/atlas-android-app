package com.atlas.app.presentation.admin

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.atlas.app.R
import com.atlas.app.domain.model.IdMatchRow
import com.atlas.app.domain.model.VerificationQueueItem
import com.atlas.app.presentation.common.AtlasCard
import com.atlas.app.presentation.common.EmptyContent
import com.atlas.app.presentation.common.ErrorContent
import com.atlas.app.presentation.common.GhostButton
import com.atlas.app.presentation.common.LoadingContent
import com.atlas.app.presentation.common.PrimaryButton
import com.atlas.app.presentation.common.ScreenHeader
import com.atlas.app.presentation.common.SectionLabel
import com.atlas.app.presentation.common.UiState
import com.atlas.app.presentation.portal.TextPill
import com.atlas.app.presentation.portal.titleCase
import com.atlas.app.presentation.portal.RefreshOnResume

@Composable
fun AdminVerificationScreen(
    onBack: () -> Unit,
    viewModel: AdminVerificationViewModel = hiltViewModel()
) {
    RefreshOnResume(viewModel::load)

    val state by viewModel.uiState.collectAsStateWithLifecycle()

    Column(modifier = Modifier.fillMaxSize().padding(horizontal = 24.dp)) {
        ScreenHeader(
            sectionLabel = stringResource(R.string.portal_admin),
            title = stringResource(R.string.admin_verification_title),
            onBack = onBack
        )
        when (val current = state) {
            is UiState.Loading -> LoadingContent()
            is UiState.Error -> ErrorContent(message = current.message, onRetry = viewModel::load)
            is UiState.Success -> if (current.data.queue.isEmpty()) {
                EmptyContent(
                    title = stringResource(R.string.admin_verification_empty),
                    subtitle = stringResource(R.string.admin_verification_empty_sub)
                )
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(top = 16.dp, bottom = 32.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(current.data.queue, key = { it.accountId }) { item ->
                        VerificationCard(
                            item = item,
                            busy = current.data.decidingId == item.accountId,
                            onDecide = { approve, notes ->
                                viewModel.decide(item.accountId, approve, notes)
                            }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun VerificationCard(
    item: VerificationQueueItem,
    busy: Boolean,
    onDecide: (Boolean, String?) -> Unit
) {
    var notes by remember(item.accountId) { mutableStateOf("") }

    AtlasCard(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = item.profileName?.takeIf { it.isNotBlank() } ?: item.email,
                        style = MaterialTheme.typography.titleSmall
                    )
                    Text(
                        text = "${item.email} · ${titleCase(item.accountType)}",
                        modifier = Modifier.padding(top = 4.dp),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                TextPill(text = item.submittedAt.take(10))
            }

            if (item.documents.isNotEmpty()) {
                Spacer(modifier = Modifier.height(14.dp))
                SectionLabel(text = stringResource(R.string.admin_verification_documents))
                item.documents.forEach { document ->
                    Text(
                        text = "${document.name} · ${titleCase(document.type)}",
                        modifier = Modifier.padding(top = 6.dp),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            MatchSection(
                title = stringResource(R.string.admin_verification_owner_match),
                rows = item.ownerIdMatch
            )
            MatchSection(
                title = stringResource(R.string.admin_verification_officer_match),
                rows = item.officerIdMatch
            )

            Spacer(modifier = Modifier.height(14.dp))
            OutlinedTextField(
                value = notes,
                onValueChange = { notes = it },
                modifier = Modifier.fillMaxWidth(),
                label = { Text(text = stringResource(R.string.common_notes)) },
                singleLine = false,
                minLines = 2
            )

            Spacer(modifier = Modifier.height(12.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                PrimaryButton(
                    text = stringResource(R.string.admin_verification_approve),
                    onClick = { onDecide(true, notes) },
                    modifier = Modifier.weight(1f),
                    loading = busy
                )
                GhostButton(
                    text = stringResource(R.string.admin_verification_reject),
                    onClick = { onDecide(false, notes) },
                    modifier = Modifier.weight(1f),
                    enabled = !busy
                )
            }
        }
    }
}

@Composable
private fun MatchSection(title: String, rows: List<IdMatchRow>) {
    if (rows.isEmpty()) return
    Spacer(modifier = Modifier.height(14.dp))
    SectionLabel(text = title)
    rows.forEach { row ->
        Row(modifier = Modifier.fillMaxWidth().padding(top = 6.dp)) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = titleCase(row.field),
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    text = "${stringResource(R.string.admin_verification_entered)}: ${row.entered}",
                    style = MaterialTheme.typography.bodySmall
                )
                Text(
                    text = "${stringResource(R.string.admin_verification_extracted)}: ${row.extracted}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            TextPill(text = if (row.match) "Match" else "Mismatch")
        }
    }
}
