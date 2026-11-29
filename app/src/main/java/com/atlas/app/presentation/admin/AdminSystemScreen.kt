package com.atlas.app.presentation.admin

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.atlas.app.R
import com.atlas.app.presentation.common.AtlasCard
import com.atlas.app.presentation.common.ErrorContent
import com.atlas.app.presentation.common.LoadingContent
import com.atlas.app.presentation.common.ScreenHeader
import com.atlas.app.presentation.common.SectionLabel
import com.atlas.app.presentation.common.UiState
import com.atlas.app.presentation.portal.MetricRow
import com.atlas.app.presentation.portal.titleCase

@Composable
fun AdminSystemScreen(
    onBack: () -> Unit,
    viewModel: AdminSystemViewModel = hiltViewModel()
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 24.dp)
    ) {
        ScreenHeader(
            sectionLabel = stringResource(R.string.portal_admin),
            title = stringResource(R.string.admin_system_title),
            onBack = onBack
        )
        when (val current = state) {
            is UiState.Loading -> LoadingContent()
            is UiState.Error -> ErrorContent(message = current.message, onRetry = viewModel::load)
            is UiState.Success -> {
                val status = current.data
                Spacer(modifier = Modifier.height(20.dp))
                AtlasCard(modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        MetricRow(
                            label = stringResource(R.string.admin_system_database),
                            value = if (status.databaseReachable) {
                                stringResource(R.string.admin_system_online)
                            } else {
                                stringResource(R.string.admin_system_offline)
                            }
                        )
                        MetricRow(
                            label = stringResource(R.string.admin_system_uptime),
                            value = formatUptime(status.uptimeSeconds)
                        )
                        status.lastAuditEventAt?.let {
                            MetricRow(
                                label = stringResource(R.string.admin_system_last_event),
                                value = it.take(19).replace('T', ' ')
                            )
                        }
                    }
                }

                if (status.counts.isNotEmpty()) {
                    Spacer(modifier = Modifier.height(24.dp))
                    SectionLabel(text = stringResource(R.string.admin_system_records))
                    Spacer(modifier = Modifier.height(8.dp))
                    AtlasCard(modifier = Modifier.fillMaxWidth()) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            status.counts.entries.sortedBy { it.key }.forEach { (key, value) ->
                                MetricRow(label = titleCase(key), value = value.toString())
                            }
                        }
                    }
                }
                Spacer(modifier = Modifier.height(32.dp))
            }
        }
    }
}

private fun formatUptime(seconds: Long): String {
    val hours = seconds / 3600
    val minutes = (seconds % 3600) / 60
    return when {
        hours >= 24 -> "${hours / 24}d ${hours % 24}h"
        hours > 0 -> "${hours}h ${minutes}m"
        else -> "${minutes}m"
    }
}
