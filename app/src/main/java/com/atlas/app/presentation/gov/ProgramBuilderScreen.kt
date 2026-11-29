package com.atlas.app.presentation.gov

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.atlas.app.R
import com.atlas.app.presentation.common.GhostButton
import com.atlas.app.presentation.common.PrimaryButton
import com.atlas.app.presentation.common.ProgressTrack
import com.atlas.app.presentation.common.ScreenHeader
import com.atlas.app.presentation.common.SectionLabel
import com.atlas.app.presentation.portal.MetricRow
import com.atlas.app.presentation.theme.Gold

@Composable
fun ProgramBuilderScreen(
    portalLabel: String,
    onBack: () -> Unit,
    onCreated: () -> Unit,
    viewModel: ProgramBuilderViewModel = hiltViewModel()
) {
    val form by viewModel.state.collectAsStateWithLifecycle()
    val invalidName = stringResource(R.string.program_builder_error_name)
    val invalidBudget = stringResource(R.string.program_builder_error_budget)
    val invalidRange = stringResource(R.string.program_builder_error_range)

    LaunchedEffect(form.createdId) {
        if (form.createdId != null) onCreated()
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 24.dp)
    ) {
        ScreenHeader(
            sectionLabel = portalLabel,
            title = stringResource(R.string.program_builder_title),
            onBack = onBack
        )

        Spacer(modifier = Modifier.height(16.dp))
        ProgressTrack(progress = (form.step + 1) / 4f, color = Gold)
        Spacer(modifier = Modifier.height(16.dp))
        SectionLabel(
            text = when (form.step) {
                0 -> stringResource(R.string.program_builder_step_basics)
                1 -> stringResource(R.string.program_builder_step_funding)
                2 -> stringResource(R.string.program_builder_step_eligibility)
                else -> stringResource(R.string.program_builder_step_review)
            }
        )
        Spacer(modifier = Modifier.height(16.dp))

        when (form.step) {
            0 -> BasicsStep(form, viewModel)
            1 -> FundingStep(form, viewModel)
            2 -> EligibilityStep(form, viewModel)
            else -> ReviewStep(form)
        }

        form.error?.let {
            Text(
                text = it,
                modifier = Modifier.padding(top = 12.dp),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.error
            )
        }

        Spacer(modifier = Modifier.height(20.dp))
        if (form.step < 3) {
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                if (form.step > 0) {
                    GhostButton(
                        text = stringResource(R.string.common_back),
                        onClick = viewModel::back,
                        modifier = Modifier.weight(1f)
                    )
                }
                PrimaryButton(
                    text = stringResource(R.string.common_next),
                    onClick = viewModel::next,
                    modifier = Modifier.weight(1f)
                )
            }
        } else {
            PrimaryButton(
                text = stringResource(R.string.program_builder_publish),
                onClick = {
                    viewModel.submit("published", invalidName, invalidBudget, invalidRange)
                },
                modifier = Modifier.fillMaxWidth(),
                loading = form.submitting
            )
            Spacer(modifier = Modifier.height(10.dp))
            GhostButton(
                text = stringResource(R.string.program_builder_save_draft),
                onClick = {
                    viewModel.submit("draft", invalidName, invalidBudget, invalidRange)
                },
                modifier = Modifier.fillMaxWidth(),
                enabled = !form.submitting
            )
            Spacer(modifier = Modifier.height(10.dp))
            GhostButton(
                text = stringResource(R.string.common_back),
                onClick = viewModel::back,
                modifier = Modifier.fillMaxWidth(),
                enabled = !form.submitting
            )
        }
        Spacer(modifier = Modifier.height(32.dp))
    }
}

@Composable
private fun BasicsStep(form: ProgramFormState, viewModel: ProgramBuilderViewModel) {
    FormField(
        label = stringResource(R.string.program_builder_name),
        value = form.name
    ) { value -> viewModel.update { it.copy(name = value) } }
    FormField(
        label = stringResource(R.string.program_builder_category),
        value = form.category
    ) { value -> viewModel.update { it.copy(category = value) } }
    FormField(
        label = stringResource(R.string.program_builder_type),
        value = form.fundingType
    ) { value -> viewModel.update { it.copy(fundingType = value) } }
    FormField(
        label = stringResource(R.string.program_builder_description),
        value = form.description,
        minLines = 3
    ) { value -> viewModel.update { it.copy(description = value) } }
    FormField(
        label = stringResource(R.string.program_builder_objectives),
        value = form.objectives,
        minLines = 2
    ) { value -> viewModel.update { it.copy(objectives = value) } }
    FormField(
        label = stringResource(R.string.program_builder_organization),
        value = form.organization
    ) { value -> viewModel.update { it.copy(organization = value) } }
    FormField(
        label = stringResource(R.string.program_builder_department),
        value = form.department
    ) { value -> viewModel.update { it.copy(department = value) } }
    FormField(
        label = stringResource(R.string.program_builder_manager),
        value = form.managerName
    ) { value -> viewModel.update { it.copy(managerName = value) } }
    FormField(
        label = stringResource(R.string.program_builder_manager_email),
        value = form.managerEmail,
        keyboardType = KeyboardType.Email
    ) { value -> viewModel.update { it.copy(managerEmail = value) } }
}

@Composable
private fun FundingStep(form: ProgramFormState, viewModel: ProgramBuilderViewModel) {
    FormField(
        label = stringResource(R.string.program_builder_max_budget),
        value = form.maxBudget,
        keyboardType = KeyboardType.Number
    ) { value -> viewModel.update { it.copy(maxBudget = value.filter(Char::isDigit)) } }
    FormField(
        label = stringResource(R.string.program_builder_min_funding),
        value = form.minFunding,
        keyboardType = KeyboardType.Number
    ) { value -> viewModel.update { it.copy(minFunding = value.filter(Char::isDigit)) } }
    FormField(
        label = stringResource(R.string.program_builder_max_funding),
        value = form.maxFunding,
        keyboardType = KeyboardType.Number
    ) { value -> viewModel.update { it.copy(maxFunding = value.filter(Char::isDigit)) } }
    FormField(
        label = stringResource(R.string.program_builder_beneficiaries),
        value = form.maxBeneficiaries,
        keyboardType = KeyboardType.Number
    ) { value -> viewModel.update { it.copy(maxBeneficiaries = value.filter(Char::isDigit)) } }
    FormField(
        label = stringResource(R.string.program_builder_open_date),
        value = form.openDate
    ) { value -> viewModel.update { it.copy(openDate = value) } }
    FormField(
        label = stringResource(R.string.program_builder_close_date),
        value = form.closeDate
    ) { value -> viewModel.update { it.copy(closeDate = value) } }
}

@Composable
private fun EligibilityStep(form: ProgramFormState, viewModel: ProgramBuilderViewModel) {
    FormField(
        label = stringResource(R.string.program_builder_min_age),
        value = form.minBusinessAgeYears,
        keyboardType = KeyboardType.Number
    ) { value -> viewModel.update { it.copy(minBusinessAgeYears = value.filter(Char::isDigit)) } }
    FormField(
        label = stringResource(R.string.program_builder_max_employees),
        value = form.maxEmployees,
        keyboardType = KeyboardType.Number
    ) { value -> viewModel.update { it.copy(maxEmployees = value.filter(Char::isDigit)) } }
    FormField(
        label = stringResource(R.string.program_builder_min_revenue),
        value = form.minRevenue,
        keyboardType = KeyboardType.Number
    ) { value -> viewModel.update { it.copy(minRevenue = value.filter(Char::isDigit)) } }
    FormField(
        label = stringResource(R.string.program_builder_industries),
        value = form.industries
    ) { value -> viewModel.update { it.copy(industries = value) } }
    FormField(
        label = stringResource(R.string.program_builder_governorates),
        value = form.governorates
    ) { value -> viewModel.update { it.copy(governorates = value) } }
    FormField(
        label = stringResource(R.string.program_builder_documents),
        value = form.requiredDocuments,
        minLines = 2
    ) { value -> viewModel.update { it.copy(requiredDocuments = value) } }
}

@Composable
private fun ReviewStep(form: ProgramFormState) {
    MetricRow(stringResource(R.string.program_builder_name), form.name.ifBlank { "—" })
    MetricRow(stringResource(R.string.program_builder_category), form.category.ifBlank { "—" })
    MetricRow(stringResource(R.string.program_builder_type), form.fundingType.ifBlank { "—" })
    MetricRow(stringResource(R.string.program_builder_organization), form.organization.ifBlank { "—" })
    MetricRow(stringResource(R.string.program_builder_max_budget), form.maxBudget.ifBlank { "—" })
    MetricRow(
        stringResource(R.string.programs_range),
        "${form.minFunding.ifBlank { "—" }} – ${form.maxFunding.ifBlank { "—" }}"
    )
    MetricRow(stringResource(R.string.program_builder_beneficiaries), form.maxBeneficiaries.ifBlank { "—" })
    MetricRow(stringResource(R.string.program_builder_industries), form.industries.ifBlank { "—" })
    MetricRow(stringResource(R.string.program_builder_governorates), form.governorates.ifBlank { "—" })
    MetricRow(
        stringResource(R.string.programs_window),
        "${form.openDate.ifBlank { "—" }} → ${form.closeDate.ifBlank { "—" }}"
    )
}

@Composable
private fun FormField(
    label: String,
    value: String,
    minLines: Int = 1,
    keyboardType: KeyboardType = KeyboardType.Text,
    onValueChange: (String) -> Unit
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        modifier = Modifier.fillMaxWidth().padding(bottom = 12.dp),
        label = { Text(text = label) },
        singleLine = minLines == 1,
        minLines = minLines,
        keyboardOptions = KeyboardOptions(keyboardType = keyboardType)
    )
}
