package com.atlas.app.presentation.gov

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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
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
import com.atlas.app.domain.model.FundingProgram
import com.atlas.app.presentation.common.AtlasCard
import com.atlas.app.presentation.common.EmptyContent
import com.atlas.app.presentation.common.ErrorContent
import com.atlas.app.presentation.common.LoadingContent
import com.atlas.app.presentation.common.PrimaryButton
import com.atlas.app.presentation.common.ScreenHeader
import com.atlas.app.presentation.common.SectionLabel
import com.atlas.app.presentation.common.UiState
import com.atlas.app.presentation.portal.MetricRow
import com.atlas.app.presentation.portal.PortalHeader
import com.atlas.app.presentation.portal.TextPill
import com.atlas.app.presentation.portal.money
import com.atlas.app.presentation.portal.titleCase
import com.atlas.app.presentation.portal.RefreshOnResume

@Composable
fun ProgramsScreen(
    portalLabel: String,
    onNewProgram: () -> Unit,
    onProgramClick: (Int) -> Unit,
    viewModel: ProgramsViewModel = hiltViewModel()
) {
    RefreshOnResume(viewModel::load)

    val state by viewModel.uiState.collectAsStateWithLifecycle()

    Column(modifier = Modifier.fillMaxSize().padding(horizontal = 24.dp)) {
        Spacer(modifier = Modifier.height(24.dp))
        PortalHeader(
            sectionLabel = portalLabel,
            title = stringResource(R.string.programs_title)
        )
        Spacer(modifier = Modifier.height(16.dp))
        PrimaryButton(
            text = stringResource(R.string.programs_new),
            onClick = onNewProgram,
            modifier = Modifier.fillMaxWidth()
        )

        when (val current = state) {
            is UiState.Loading -> LoadingContent()
            is UiState.Error -> ErrorContent(message = current.message, onRetry = viewModel::load)
            is UiState.Success -> if (current.data.programs.isEmpty()) {
                EmptyContent(
                    title = stringResource(R.string.programs_empty),
                    subtitle = stringResource(R.string.programs_empty_sub)
                )
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(top = 16.dp, bottom = 32.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(current.data.programs, key = { it.id }) { program ->
                        ProgramCard(
                            program = program,
                            busy = current.data.updatingId == program.id,
                            onClick = { onProgramClick(program.id) },
                            onStatus = { viewModel.setStatus(program.id, it) }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ProgramCard(
    program: FundingProgram,
    busy: Boolean,
    onClick: () -> Unit,
    onStatus: (String) -> Unit
) {
    AtlasCard(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(text = program.name, style = MaterialTheme.typography.titleSmall)
                    Text(
                        text = listOf(program.category, titleCase(program.fundingType))
                            .filter { it.isNotBlank() }
                            .joinToString(" · "),
                        modifier = Modifier.padding(top = 4.dp),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                TextPill(text = titleCase(program.status))
            }
            Spacer(modifier = Modifier.height(10.dp))
            MetricRow(
                label = stringResource(R.string.programs_budget),
                value = money(program.maxBudget)
            )
            MetricRow(
                label = stringResource(R.string.programs_range),
                value = "${money(program.minFunding)} – ${money(program.maxFunding)}"
            )
            Row {
                TextButton(onClick = onClick) {
                    Text(text = stringResource(R.string.common_view))
                }
                if (program.status != "published") {
                    TextButton(onClick = { onStatus("published") }, enabled = !busy) {
                        Text(text = stringResource(R.string.programs_publish))
                    }
                }
                if (program.status != "closed") {
                    TextButton(onClick = { onStatus("closed") }, enabled = !busy) {
                        Text(text = stringResource(R.string.programs_close))
                    }
                }
            }
        }
    }
}

@Composable
fun ProgramDetailScreen(
    portalLabel: String,
    onBack: () -> Unit,
    viewModel: ProgramDetailViewModel = hiltViewModel()
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 24.dp)
    ) {
        ScreenHeader(
            sectionLabel = portalLabel,
            title = stringResource(R.string.programs_detail_title),
            onBack = onBack
        )
        when (val current = state) {
            is UiState.Loading -> LoadingContent()
            is UiState.Error -> ErrorContent(message = current.message, onRetry = viewModel::load)
            is UiState.Success -> {
                val program = current.data
                Spacer(modifier = Modifier.height(16.dp))
                Text(text = program.name, style = MaterialTheme.typography.headlineSmall)
                Text(
                    text = listOf(program.organization, titleCase(program.status))
                        .filter { it.isNotBlank() }
                        .joinToString(" · "),
                    modifier = Modifier.padding(top = 4.dp),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                if (program.description.isNotBlank()) {
                    Spacer(modifier = Modifier.height(16.dp))
                    Text(
                        text = program.description,
                        style = MaterialTheme.typography.bodyMedium
                    )
                }

                Spacer(modifier = Modifier.height(24.dp))
                AtlasCard(modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        MetricRow(stringResource(R.string.programs_budget), money(program.maxBudget))
                        MetricRow(
                            stringResource(R.string.programs_range),
                            "${money(program.minFunding)} – ${money(program.maxFunding)}"
                        )
                        MetricRow(
                            stringResource(R.string.program_builder_beneficiaries),
                            program.maxBeneficiaries.toString()
                        )
                        MetricRow(
                            stringResource(R.string.program_builder_manager),
                            program.managerName.ifBlank { "—" }
                        )
                    }
                }

                Spacer(modifier = Modifier.height(24.dp))
                SectionLabel(text = stringResource(R.string.programs_eligibility))
                Spacer(modifier = Modifier.height(12.dp))
                AtlasCard(modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        MetricRow(
                            stringResource(R.string.program_builder_min_age),
                            program.minBusinessAgeYears.toString()
                        )
                        MetricRow(
                            stringResource(R.string.program_builder_max_employees),
                            program.maxEmployees.takeIf { it > 0 }?.toString() ?: "—"
                        )
                        MetricRow(
                            stringResource(R.string.program_builder_min_revenue),
                            program.minRevenue.takeIf { it > 0 }?.let { money(it) } ?: "—"
                        )
                        MetricRow(
                            stringResource(R.string.program_builder_industries),
                            program.industries.ifBlank { stringResource(R.string.common_all) }
                        )
                        MetricRow(
                            stringResource(R.string.program_builder_governorates),
                            program.governorates.ifBlank { stringResource(R.string.common_all) }
                        )
                    }
                }

                if (program.requiredDocuments.isNotBlank()) {
                    Spacer(modifier = Modifier.height(24.dp))
                    SectionLabel(text = stringResource(R.string.programs_documents))
                    Text(
                        text = program.requiredDocuments.split(",").joinToString("\n") { "• ${it.trim()}" },
                        modifier = Modifier.padding(top = 8.dp),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                if (program.openDate != null || program.closeDate != null) {
                    Spacer(modifier = Modifier.height(24.dp))
                    SectionLabel(text = stringResource(R.string.programs_window))
                    Text(
                        text = "${program.openDate?.take(10) ?: "—"} → ${program.closeDate?.take(10) ?: "—"}",
                        modifier = Modifier.padding(top = 8.dp),
                        style = MaterialTheme.typography.bodyMedium
                    )
                }
                Spacer(modifier = Modifier.height(32.dp))
            }
        }
    }
}
