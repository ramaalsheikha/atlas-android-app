package com.atlas.app.presentation.carbon

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.atlas.app.R
import com.atlas.app.domain.model.CarbonRecord
import com.atlas.app.presentation.common.AtlasCard
import com.atlas.app.presentation.common.AtlasTextField
import com.atlas.app.presentation.common.ErrorContent
import com.atlas.app.presentation.common.GhostButton
import com.atlas.app.presentation.common.InkPanel
import com.atlas.app.presentation.common.LoadingContent
import com.atlas.app.presentation.common.PrimaryButton
import com.atlas.app.presentation.common.ScreenHeader
import com.atlas.app.presentation.common.SectionLabel
import com.atlas.app.presentation.common.UiState
import com.atlas.app.presentation.theme.Gold
import com.atlas.app.presentation.theme.Ink
import com.atlas.app.presentation.theme.InkLine
import com.atlas.app.presentation.theme.InkMuted
import com.atlas.app.presentation.theme.Paper
import com.atlas.app.presentation.theme.SpaceGrotesk
import com.atlas.app.presentation.theme.emeraldTone
import com.atlas.app.presentation.theme.redTone
import java.util.Locale
import kotlin.math.roundToInt

@Composable
fun CarbonScreen(
    onBack: () -> Unit,
    viewModel: CarbonViewModel = hiltViewModel()
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val formState by viewModel.formState.collectAsStateWithLifecycle()

    when (val current = state) {
        is UiState.Loading -> LoadingContent()
        is UiState.Error -> ErrorContent(message = current.message, onRetry = viewModel::load)
        is UiState.Success -> {
            val result = formState.result
            if (result != null) {
                CarbonResultContent(
                    record = result,
                    onBack = onBack,
                    onNewEntry = viewModel::restart
                )
            } else {
                CarbonFormContent(
                    latest = current.data.latest,
                    formState = formState,
                    onBack = onBack,
                    onFieldChange = viewModel::onFieldChange,
                    onSubmit = viewModel::submit
                )
            }
        }
    }
}

@Composable
private fun CarbonFormContent(
    latest: CarbonRecord?,
    formState: CarbonFormState,
    onBack: () -> Unit,
    onFieldChange: ((CarbonFormState) -> CarbonFormState) -> Unit,
    onSubmit: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 24.dp)
    ) {
        ScreenHeader(
            sectionLabel = stringResource(R.string.carbon_section),
            title = stringResource(R.string.carbon_title),
            onBack = onBack
        )
        if (latest != null) {
            Text(
                text = stringResource(R.string.carbon_latest, formatTons(latest.totalEmissions), latest.year.toString()),
                modifier = Modifier.padding(top = 8.dp),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        Spacer(modifier = Modifier.height(20.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            AtlasTextField(
                value = formState.year,
                onValueChange = { value -> onFieldChange { it.copy(year = value) } },
                label = stringResource(R.string.carbon_year),
                modifier = Modifier.weight(1f),
                keyboardType = KeyboardType.Number
            )
            AtlasTextField(
                value = formState.netZeroTarget,
                onValueChange = { value -> onFieldChange { it.copy(netZeroTarget = value) } },
                label = stringResource(R.string.carbon_net_zero_year),
                modifier = Modifier.weight(1f),
                keyboardType = KeyboardType.Number
            )
        }

        Spacer(modifier = Modifier.height(24.dp))
        ScopeSection(
            title = stringResource(R.string.carbon_scope1),
            total = formState.scope1Total,
            fields = listOf(
                EmissionFieldSpec(stringResource(R.string.carbon_fuel), stringResource(R.string.carbon_fuel_desc), formState.fuelCombustion) { value, s -> s.copy(fuelCombustion = value) },
                EmissionFieldSpec(stringResource(R.string.carbon_fleet), stringResource(R.string.carbon_fleet_desc), formState.companyFleet) { value, s -> s.copy(companyFleet = value) },
                EmissionFieldSpec(stringResource(R.string.carbon_heating), stringResource(R.string.carbon_heating_desc), formState.onSiteHeating) { value, s -> s.copy(onSiteHeating = value) }
            ),
            onFieldChange = onFieldChange
        )

        Spacer(modifier = Modifier.height(16.dp))
        ScopeSection(
            title = stringResource(R.string.carbon_scope2),
            total = formState.scope2Total,
            fields = listOf(
                EmissionFieldSpec(stringResource(R.string.carbon_electricity), stringResource(R.string.carbon_electricity_desc), formState.purchasedElectricity) { value, s -> s.copy(purchasedElectricity = value) },
                EmissionFieldSpec(stringResource(R.string.carbon_steam), stringResource(R.string.carbon_steam_desc), formState.steamHeatCooling) { value, s -> s.copy(steamHeatCooling = value) }
            ),
            onFieldChange = onFieldChange
        )

        Spacer(modifier = Modifier.height(16.dp))
        ScopeSection(
            title = stringResource(R.string.carbon_scope3),
            total = formState.scope3Total,
            fields = listOf(
                EmissionFieldSpec(stringResource(R.string.carbon_supply), stringResource(R.string.carbon_supply_desc), formState.supplyChain) { value, s -> s.copy(supplyChain = value) },
                EmissionFieldSpec(stringResource(R.string.carbon_travel), stringResource(R.string.carbon_travel_desc), formState.businessTravel) { value, s -> s.copy(businessTravel = value) },
                EmissionFieldSpec(stringResource(R.string.carbon_logistics), stringResource(R.string.carbon_logistics_desc), formState.logistics) { value, s -> s.copy(logistics = value) },
                EmissionFieldSpec(stringResource(R.string.carbon_waste), stringResource(R.string.carbon_waste_desc), formState.wasteGenerated) { value, s -> s.copy(wasteGenerated = value) },
                EmissionFieldSpec(stringResource(R.string.carbon_other), stringResource(R.string.carbon_other_desc), formState.otherValueChain) { value, s -> s.copy(otherValueChain = value) }
            ),
            onFieldChange = onFieldChange
        )

        Spacer(modifier = Modifier.height(20.dp))
        TotalCard(formState)

        (formState.errorRes?.let { stringResource(it) } ?: formState.error)?.let { error ->
            Text(
                text = error,
                modifier = Modifier.padding(top = 12.dp),
                style = MaterialTheme.typography.bodySmall,
                color = redTone()
            )
        }

        Spacer(modifier = Modifier.height(20.dp))
        PrimaryButton(
            text = stringResource(R.string.carbon_save),
            onClick = onSubmit,
            modifier = Modifier.fillMaxWidth(),
            enabled = formState.isValid,
            loading = formState.isSubmitting,
            containerColor = Gold,
            contentColor = Ink
        )
        Spacer(modifier = Modifier.height(32.dp))
    }
}

private data class EmissionFieldSpec(
    val label: String,
    val description: String,
    val value: String,
    val apply: (String, CarbonFormState) -> CarbonFormState
)

@Composable
private fun ScopeSection(
    title: String,
    total: Double,
    fields: List<EmissionFieldSpec>,
    onFieldChange: ((CarbonFormState) -> CarbonFormState) -> Unit
) {
    AtlasCard(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = title,
                    modifier = Modifier.weight(1f),
                    style = MaterialTheme.typography.titleSmall
                )
                Text(
                    text = stringResource(R.string.carbon_tco2e_amount, formatTons(total)),
                    fontFamily = SpaceGrotesk,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 14.sp,
                    color = Gold
                )
            }
            fields.forEachIndexed { index, field ->
                if (index > 0) {
                    HorizontalDivider(modifier = Modifier.padding(vertical = 12.dp))
                } else {
                    Spacer(modifier = Modifier.height(12.dp))
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(text = field.label, style = MaterialTheme.typography.bodyMedium)
                        Text(
                            text = field.description,
                            modifier = Modifier.padding(top = 2.dp),
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    AtlasTextField(
                        value = field.value,
                        onValueChange = { value -> onFieldChange { field.apply(value, it) } },
                        label = stringResource(R.string.carbon_tco2e),
                        modifier = Modifier.width(110.dp),
                        keyboardType = KeyboardType.Decimal
                    )
                }
            }
        }
    }
}

@Composable
private fun TotalCard(formState: CarbonFormState) {
    InkPanel {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = stringResource(R.string.carbon_total),
                    color = InkMuted,
                    style = MaterialTheme.typography.labelMedium
                )
                Text(
                    text = stringResource(R.string.carbon_total_year, formState.year),
                    color = InkMuted,
                    style = MaterialTheme.typography.bodySmall
                )
            }
            Column(horizontalAlignment = Alignment.End) {
                Text(
                    text = formatTons(formState.grandTotal),
                    color = Gold,
                    fontFamily = SpaceGrotesk,
                    fontWeight = FontWeight.Bold,
                    fontSize = 28.sp
                )
                Text(
                    text = stringResource(R.string.carbon_tco2e),
                    color = InkMuted,
                    style = MaterialTheme.typography.labelSmall
                )
            }
        }
        Spacer(modifier = Modifier.height(12.dp))
        HorizontalDivider(color = InkLine)
        Spacer(modifier = Modifier.height(12.dp))
        Row(modifier = Modifier.fillMaxWidth()) {
            ScopeTotalStat(stringResource(R.string.carbon_scope1_short), formState.scope1Total, Modifier.weight(1f))
            ScopeTotalStat(stringResource(R.string.carbon_scope2_short), formState.scope2Total, Modifier.weight(1f))
            ScopeTotalStat(stringResource(R.string.carbon_scope3_short), formState.scope3Total, Modifier.weight(1f))
        }
    }
}

@Composable
private fun ScopeTotalStat(label: String, total: Double, modifier: Modifier = Modifier) {
    Column(modifier = modifier) {
        Text(
            text = label,
            color = InkMuted,
            style = MaterialTheme.typography.labelSmall
        )
        Text(
            text = formatTons(total),
            modifier = Modifier.padding(top = 2.dp),
            color = Paper,
            fontFamily = SpaceGrotesk,
            fontWeight = FontWeight.SemiBold,
            fontSize = 16.sp
        )
    }
}

@Composable
private fun CarbonResultContent(
    record: CarbonRecord,
    onBack: () -> Unit,
    onNewEntry: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 24.dp)
    ) {
        ScreenHeader(
            sectionLabel = stringResource(R.string.carbon_section),
            title = stringResource(R.string.carbon_saved_title),
            onBack = onBack
        )

        Spacer(modifier = Modifier.height(20.dp))
        InkPanel {
            Text(
                text = stringResource(R.string.carbon_total_emissions, record.year.toString()),
                color = InkMuted,
                style = MaterialTheme.typography.labelMedium
            )
            Text(
                text = formatTons(record.totalEmissions),
                color = Paper,
                fontFamily = SpaceGrotesk,
                fontWeight = FontWeight.Bold,
                fontSize = 48.sp,
                lineHeight = 54.sp
            )
            Text(
                text = stringResource(R.string.carbon_tco2e),
                color = InkMuted,
                style = MaterialTheme.typography.labelMedium
            )
            Spacer(modifier = Modifier.height(16.dp))
            HorizontalDivider(color = InkLine)
            Spacer(modifier = Modifier.height(16.dp))
            Row(modifier = Modifier.fillMaxWidth()) {
                ScopeTotalStat(stringResource(R.string.carbon_scope1_short), record.scope1Emissions, Modifier.weight(1f))
                ScopeTotalStat(stringResource(R.string.carbon_scope2_short), record.scope2Emissions, Modifier.weight(1f))
                ScopeTotalStat(stringResource(R.string.carbon_scope3_short), record.scope3Emissions, Modifier.weight(1f))
            }
            Spacer(modifier = Modifier.height(16.dp))
            HorizontalDivider(color = InkLine)
            Spacer(modifier = Modifier.height(16.dp))
            Row(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(text = stringResource(R.string.carbon_net_zero), color = InkMuted, style = MaterialTheme.typography.labelSmall)
                    Text(
                        text = record.netZeroTarget.toString(),
                        color = Paper,
                        fontFamily = SpaceGrotesk,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 16.sp
                    )
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(text = stringResource(R.string.carbon_progress), color = InkMuted, style = MaterialTheme.typography.labelSmall)
                    Text(
                        text = "${record.netZeroProgress.roundToInt()}%",
                        color = emeraldTone(),
                        fontFamily = SpaceGrotesk,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 16.sp
                    )
                }
                record.reductionFromPriorYear?.let { reduction ->
                    Column(modifier = Modifier.weight(1f)) {
                        Text(text = stringResource(R.string.carbon_vs_prior), color = InkMuted, style = MaterialTheme.typography.labelSmall)
                        Text(
                            text = "${if (reduction >= 0) "-" else "+"}${formatTons(kotlin.math.abs(reduction))}",
                            color = if (reduction >= 0) emeraldTone() else redTone(),
                            fontFamily = SpaceGrotesk,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 16.sp
                        )
                    }
                }
            }
        }

        if (record.recommendations.isNotBlank()) {
            Spacer(modifier = Modifier.height(20.dp))
            SectionLabel(text = stringResource(R.string.common_recommendations))
            Spacer(modifier = Modifier.height(8.dp))
            AtlasCard(modifier = Modifier.fillMaxWidth()) {
                Text(
                    text = record.recommendations,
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
                text = stringResource(R.string.carbon_new_entry),
                onClick = onNewEntry,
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

private fun formatTons(value: Double): String = "%.2f".format(Locale.US, value)
