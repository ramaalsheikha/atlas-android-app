package com.atlas.app.presentation.esg

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.atlas.app.R
import com.atlas.app.domain.model.EsgAssessment
import com.atlas.app.presentation.common.AtlasCard
import com.atlas.app.presentation.common.AtlasTextField
import com.atlas.app.presentation.common.ErrorContent
import com.atlas.app.presentation.common.GhostButton
import com.atlas.app.presentation.common.InkPanel
import com.atlas.app.presentation.common.LoadingContent
import com.atlas.app.presentation.common.PrimaryButton
import com.atlas.app.presentation.common.ScoreBar
import com.atlas.app.presentation.common.ScreenHeader
import com.atlas.app.presentation.common.SectionLabel
import com.atlas.app.presentation.common.StatusPill
import com.atlas.app.presentation.common.UiState
import com.atlas.app.presentation.theme.Emerald
import com.atlas.app.presentation.theme.Gold
import com.atlas.app.presentation.theme.Graphite
import com.atlas.app.presentation.theme.Ink
import com.atlas.app.presentation.theme.InkLine
import com.atlas.app.presentation.theme.InkMuted
import com.atlas.app.presentation.theme.Paper
import com.atlas.app.presentation.theme.SpaceGrotesk
import com.atlas.app.presentation.theme.blueTone
import com.atlas.app.presentation.theme.emeraldTone
import com.atlas.app.presentation.theme.redTone
import kotlin.math.roundToInt

private val stepLabels = listOf(
    R.string.esg_step_environmental,
    R.string.esg_step_social,
    R.string.esg_step_governance,
    R.string.esg_step_review
)

@Composable
fun EsgScreen(
    onBack: () -> Unit,
    viewModel: EsgViewModel = hiltViewModel()
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val wizardState by viewModel.wizardState.collectAsStateWithLifecycle()

    when (val current = state) {
        is UiState.Loading -> LoadingContent()
        is UiState.Error -> ErrorContent(message = current.message, onRetry = viewModel::load)
        is UiState.Success -> {
            val result = wizardState.result
            if (result != null) {
                EsgResultContent(
                    assessment = result,
                    onBack = onBack,
                    onRetake = viewModel::restart
                )
            } else {
                EsgWizardContent(
                    latest = current.data.latest,
                    wizardState = wizardState,
                    onBack = onBack,
                    onFieldChange = viewModel::onFieldChange,
                    onNext = viewModel::nextStep,
                    onPrevious = viewModel::previousStep,
                    onSubmit = viewModel::submit
                )
            }
        }
    }
}

@Composable
private fun EsgWizardContent(
    latest: EsgAssessment?,
    wizardState: EsgWizardState,
    onBack: () -> Unit,
    onFieldChange: ((EsgWizardState) -> EsgWizardState) -> Unit,
    onNext: () -> Unit,
    onPrevious: () -> Unit,
    onSubmit: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 24.dp)
    ) {
        ScreenHeader(
            sectionLabel = stringResource(R.string.esg_section),
            title = stringResource(R.string.esg_title),
            onBack = onBack
        )
        if (latest != null) {
            Text(
                text = stringResource(R.string.esg_latest, latest.overallScore.roundToInt().toString(), latest.rating),
                modifier = Modifier.padding(top = 8.dp),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        Spacer(modifier = Modifier.height(20.dp))
        StepBar(currentStep = wizardState.step)
        Spacer(modifier = Modifier.height(24.dp))

        when (wizardState.step) {
            1 -> EnvironmentalStep(wizardState, onFieldChange)
            2 -> SocialStep(wizardState, onFieldChange)
            3 -> GovernanceStep(wizardState, onFieldChange)
            4 -> ReviewStep(wizardState)
        }

        wizardState.error?.let { error ->
            Text(
                text = error,
                modifier = Modifier.padding(top = 12.dp),
                style = MaterialTheme.typography.bodySmall,
                color = redTone()
            )
        }

        Spacer(modifier = Modifier.height(24.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            GhostButton(
                text = if (wizardState.step == 1) stringResource(R.string.common_cancel) else stringResource(R.string.common_back),
                onClick = if (wizardState.step == 1) onBack else onPrevious,
                modifier = Modifier.weight(1f),
                enabled = !wizardState.isSubmitting
            )
            if (wizardState.step < 4) {
                PrimaryButton(
                    text = stringResource(R.string.common_next),
                    onClick = onNext,
                    modifier = Modifier.weight(1f)
                )
            } else {
                PrimaryButton(
                    text = stringResource(R.string.esg_generate),
                    onClick = onSubmit,
                    modifier = Modifier.weight(1f),
                    loading = wizardState.isSubmitting,
                    containerColor = Gold,
                    contentColor = Ink
                )
            }
        }
        Spacer(modifier = Modifier.height(32.dp))
    }
}

@Composable
private fun StepBar(currentStep: Int) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        stepLabels.forEachIndexed { index, label ->
            val stepNumber = index + 1
            val done = currentStep > stepNumber
            val active = currentStep == stepNumber
            Column(
                modifier = Modifier.weight(1f),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Box(
                    modifier = Modifier
                        .size(28.dp)
                        .background(
                            color = when {
                                done -> Emerald
                                active -> Gold
                                else -> MaterialTheme.colorScheme.surfaceVariant
                            },
                            shape = CircleShape
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = if (done) "✓" else stepNumber.toString(),
                        color = if (done || active) Paper else MaterialTheme.colorScheme.onSurfaceVariant,
                        fontFamily = SpaceGrotesk,
                        fontWeight = FontWeight.Bold,
                        fontSize = 12.sp
                    )
                }
                Text(
                    text = stringResource(label),
                    modifier = Modifier.padding(top = 4.dp),
                    style = MaterialTheme.typography.labelSmall,
                    color = if (active) {
                        MaterialTheme.colorScheme.onSurface
                    } else {
                        MaterialTheme.colorScheme.onSurfaceVariant
                    }
                )
            }
        }
    }
}

@Composable
private fun EnvironmentalStep(
    state: EsgWizardState,
    onFieldChange: ((EsgWizardState) -> EsgWizardState) -> Unit
) {
    Column {
        SectionLabel(text = stringResource(R.string.esg_section_env))
        Spacer(modifier = Modifier.height(16.dp))
        PercentField(
            label = stringResource(R.string.esg_renewable),
            value = state.renewableEnergyPct,
            onValueChange = { value -> onFieldChange { it.copy(renewableEnergyPct = value) } }
        )
        Spacer(modifier = Modifier.height(16.dp))
        PercentField(
            label = stringResource(R.string.esg_recycling),
            value = state.wasteRecyclingPct,
            onValueChange = { value -> onFieldChange { it.copy(wasteRecyclingPct = value) } }
        )
        Spacer(modifier = Modifier.height(16.dp))
        PercentField(
            label = stringResource(R.string.esg_water),
            value = state.waterUsageReduction,
            onValueChange = { value -> onFieldChange { it.copy(waterUsageReduction = value) } }
        )
    }
}

@Composable
private fun SocialStep(
    state: EsgWizardState,
    onFieldChange: ((EsgWizardState) -> EsgWizardState) -> Unit
) {
    Column {
        SectionLabel(text = stringResource(R.string.esg_section_social))
        Spacer(modifier = Modifier.height(16.dp))
        PercentField(
            label = stringResource(R.string.esg_diversity),
            value = state.employeeDiversityPct,
            onValueChange = { value -> onFieldChange { it.copy(employeeDiversityPct = value) } }
        )
        Spacer(modifier = Modifier.height(16.dp))
        AtlasTextField(
            value = state.employeeTrainingHours,
            onValueChange = { value -> onFieldChange { it.copy(employeeTrainingHours = value) } },
            label = stringResource(R.string.esg_training),
            keyboardType = KeyboardType.Decimal
        )
        Spacer(modifier = Modifier.height(16.dp))
        AtlasTextField(
            value = state.communityInvestment,
            onValueChange = { value -> onFieldChange { it.copy(communityInvestment = value) } },
            label = stringResource(R.string.esg_community),
            keyboardType = KeyboardType.Decimal
        )
    }
}

@Composable
private fun GovernanceStep(
    state: EsgWizardState,
    onFieldChange: ((EsgWizardState) -> EsgWizardState) -> Unit
) {
    Column {
        SectionLabel(text = stringResource(R.string.esg_section_gov))
        Spacer(modifier = Modifier.height(16.dp))
        PercentField(
            label = stringResource(R.string.esg_board),
            value = state.boardIndependencePct,
            onValueChange = { value -> onFieldChange { it.copy(boardIndependencePct = value) } }
        )
        Spacer(modifier = Modifier.height(8.dp))
        ToggleRow(
            label = stringResource(R.string.esg_anticorruption),
            description = stringResource(R.string.esg_anticorruption_desc),
            checked = state.antiCorruptionPolicy,
            onCheckedChange = { value -> onFieldChange { it.copy(antiCorruptionPolicy = value) } }
        )
        HorizontalDivider()
        ToggleRow(
            label = stringResource(R.string.esg_transparency),
            description = stringResource(R.string.esg_transparency_desc),
            checked = state.transparencyReport,
            onCheckedChange = { value -> onFieldChange { it.copy(transparencyReport = value) } }
        )
    }
}

@Composable
private fun ReviewStep(state: EsgWizardState) {
    Column {
        SectionLabel(text = stringResource(R.string.esg_section_review))
        Spacer(modifier = Modifier.height(16.dp))
        ReviewSection(
            title = stringResource(R.string.esg_step_environmental),
            rows = listOf(
                stringResource(R.string.esg_review_renewable) to state.renewableEnergyPct.orDash("%"),
                stringResource(R.string.esg_review_recycling) to state.wasteRecyclingPct.orDash("%"),
                stringResource(R.string.esg_review_water) to state.waterUsageReduction.orDash("%")
            )
        )
        Spacer(modifier = Modifier.height(12.dp))
        ReviewSection(
            title = stringResource(R.string.esg_step_social),
            rows = listOf(
                stringResource(R.string.esg_review_diversity) to state.employeeDiversityPct.orDash("%"),
                stringResource(R.string.esg_review_training) to state.employeeTrainingHours.orDash(""),
                stringResource(R.string.esg_review_community) to state.communityInvestment.orDash(" " + stringResource(R.string.common_jod))
            )
        )
        Spacer(modifier = Modifier.height(12.dp))
        ReviewSection(
            title = stringResource(R.string.esg_step_governance),
            rows = listOf(
                stringResource(R.string.esg_review_board) to state.boardIndependencePct.orDash("%"),
                stringResource(R.string.esg_review_anticorruption) to booleanLabel(state.antiCorruptionPolicy),
                stringResource(R.string.esg_review_transparency) to booleanLabel(state.transparencyReport)
            )
        )
        Spacer(modifier = Modifier.height(16.dp))
        Text(
            text = stringResource(R.string.esg_disclaimer),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
private fun ReviewSection(title: String, rows: List<Pair<String, String>>) {
    AtlasCard(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(text = title, style = MaterialTheme.typography.titleSmall)
            Spacer(modifier = Modifier.height(8.dp))
            rows.forEach { (label, value) ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 3.dp)
                ) {
                    Text(
                        text = label,
                        modifier = Modifier.weight(1f),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = value,
                        style = MaterialTheme.typography.bodySmall,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
            }
        }
    }
}

@Composable
private fun PercentField(
    label: String,
    value: String,
    onValueChange: (String) -> Unit
) {
    Column {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                text = label,
                modifier = Modifier.weight(1f),
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Text(
                text = "${value.ifBlank { "0" }}%",
                fontFamily = SpaceGrotesk,
                fontWeight = FontWeight.SemiBold,
                fontSize = 14.sp,
                color = Gold
            )
        }
        Slider(
            value = value.toFloatOrNull()?.coerceIn(0f, 100f) ?: 0f,
            onValueChange = { onValueChange(it.roundToInt().toString()) },
            valueRange = 0f..100f,
            colors = SliderDefaults.colors(
                thumbColor = Gold,
                activeTrackColor = Gold,
                inactiveTrackColor = MaterialTheme.colorScheme.surfaceVariant
            )
        )
    }
}

@Composable
private fun ToggleRow(
    label: String,
    description: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(text = label, style = MaterialTheme.typography.titleSmall)
            Text(
                text = description,
                modifier = Modifier.padding(top = 2.dp),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(
                checkedThumbColor = Paper,
                checkedTrackColor = Emerald,
                uncheckedThumbColor = Paper,
                uncheckedTrackColor = Graphite
            )
        )
    }
}

@Composable
private fun EsgResultContent(
    assessment: EsgAssessment,
    onBack: () -> Unit,
    onRetake: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 24.dp)
    ) {
        ScreenHeader(
            sectionLabel = stringResource(R.string.esg_section),
            title = stringResource(R.string.esg_result_title),
            onBack = onBack
        )

        Spacer(modifier = Modifier.height(20.dp))
        InkPanel {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = stringResource(R.string.esg_overall),
                        color = InkMuted,
                        style = MaterialTheme.typography.labelMedium
                    )
                    Text(
                        text = assessment.overallScore.roundToInt().toString(),
                        color = Paper,
                        fontFamily = SpaceGrotesk,
                        fontWeight = FontWeight.Bold,
                        fontSize = 48.sp,
                        lineHeight = 54.sp
                    )
                }
                StatusPill(
                    text = assessment.rating,
                    contentColor = Ink,
                    containerColor = Gold
                )
            }
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = stringResource(R.string.esg_percentile, assessment.industryPercentile.roundToInt().toString()),
                color = InkMuted,
                style = MaterialTheme.typography.bodySmall
            )
            Spacer(modifier = Modifier.height(16.dp))
            HorizontalDivider(color = InkLine)
            Spacer(modifier = Modifier.height(16.dp))
            Row(modifier = Modifier.fillMaxWidth()) {
                InkPillarStat(stringResource(R.string.esg_step_environmental), assessment.environmentalScore, Modifier.weight(1f))
                InkPillarStat(stringResource(R.string.esg_step_social), assessment.socialScore, Modifier.weight(1f))
                InkPillarStat(stringResource(R.string.esg_step_governance), assessment.governanceScore, Modifier.weight(1f))
            }
        }

        Spacer(modifier = Modifier.height(20.dp))
        ScoreBar(label = stringResource(R.string.esg_step_environmental), score = assessment.environmentalScore, color = emeraldTone())
        Spacer(modifier = Modifier.height(12.dp))
        ScoreBar(label = stringResource(R.string.esg_step_social), score = assessment.socialScore, color = blueTone())
        Spacer(modifier = Modifier.height(12.dp))
        ScoreBar(label = stringResource(R.string.esg_step_governance), score = assessment.governanceScore, color = Gold)

        if (assessment.recommendations.isNotBlank()) {
            Spacer(modifier = Modifier.height(20.dp))
            SectionLabel(text = stringResource(R.string.common_recommendations))
            Spacer(modifier = Modifier.height(8.dp))
            AtlasCard(modifier = Modifier.fillMaxWidth()) {
                Text(
                    text = assessment.recommendations,
                    modifier = Modifier.padding(16.dp),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        Spacer(modifier = Modifier.height(24.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            GhostButton(
                text = stringResource(R.string.esg_retake),
                onClick = onRetake,
                modifier = Modifier.weight(1f)
            )
            PrimaryButton(
                text = stringResource(R.string.common_done),
                onClick = onBack,
                modifier = Modifier.weight(1f)
            )
        }
        Spacer(modifier = Modifier.height(32.dp))
    }
}

@Composable
private fun InkPillarStat(label: String, score: Double, modifier: Modifier = Modifier) {
    Column(modifier = modifier) {
        Text(
            text = label,
            color = InkMuted,
            style = MaterialTheme.typography.labelSmall
        )
        Text(
            text = score.roundToInt().toString(),
            modifier = Modifier.padding(top = 2.dp),
            color = Paper,
            fontFamily = SpaceGrotesk,
            fontWeight = FontWeight.SemiBold,
            fontSize = 20.sp
        )
    }
}

@Composable
private fun booleanLabel(value: Boolean): String =
    stringResource(if (value) R.string.common_yes else R.string.common_no)

private fun String.orDash(suffix: String): String = if (isBlank()) "—" else "$this$suffix"
