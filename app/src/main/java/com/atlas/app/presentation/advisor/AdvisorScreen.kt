package com.atlas.app.presentation.advisor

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
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.atlas.app.R
import com.atlas.app.domain.model.AdvisorInsight
import com.atlas.app.domain.model.InsightAction
import com.atlas.app.domain.model.InsightPriority
import com.atlas.app.domain.model.InsightType
import com.atlas.app.presentation.common.AtlasCard
import com.atlas.app.presentation.common.ErrorContent
import com.atlas.app.presentation.common.GhostButton
import com.atlas.app.presentation.common.LoadingContent
import com.atlas.app.presentation.common.ScreenHeader
import com.atlas.app.presentation.common.SectionLabel
import com.atlas.app.presentation.common.StatusPill
import com.atlas.app.presentation.common.UiState
import com.atlas.app.presentation.theme.BlueSoft
import com.atlas.app.presentation.theme.EmeraldSoft
import com.atlas.app.presentation.theme.Gold
import com.atlas.app.presentation.theme.GoldSoft
import com.atlas.app.presentation.theme.GraphiteSoft
import com.atlas.app.presentation.theme.RedSoft
import com.atlas.app.presentation.theme.SpaceGrotesk
import com.atlas.app.presentation.theme.blueTone
import com.atlas.app.presentation.theme.emeraldTone
import com.atlas.app.presentation.theme.graphiteTone
import com.atlas.app.presentation.theme.redTone

@Composable
fun AdvisorScreen(
    onBack: () -> Unit,
    onAction: (InsightAction) -> Unit,
    viewModel: AdvisorViewModel = hiltViewModel()
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val analyzedAt by viewModel.analyzedAt.collectAsStateWithLifecycle()

    when (val current = state) {
        is UiState.Loading -> LoadingContent()
        is UiState.Error -> ErrorContent(message = current.message, onRetry = viewModel::load)
        is UiState.Success -> AdvisorContent(
            insights = current.data,
            analyzedAt = analyzedAt,
            onBack = onBack,
            onAction = onAction
        )
    }
}

@Composable
private fun AdvisorContent(
    insights: List<AdvisorInsight>,
    analyzedAt: String?,
    onBack: () -> Unit,
    onAction: (InsightAction) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 24.dp)
    ) {
        ScreenHeader(
            sectionLabel = stringResource(R.string.advisor_section),
            title = stringResource(R.string.advisor_title),
            onBack = onBack
        )
        Text(
            text = stringResource(R.string.advisor_subtitle),
            modifier = Modifier.padding(top = 8.dp),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        analyzedAt?.let { timestamp ->
            Text(
                text = "${stringResource(R.string.advisor_last_analyzed)} · $timestamp",
                modifier = Modifier.padding(top = 6.dp),
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        Spacer(modifier = Modifier.height(20.dp))
        SummaryBar(insights)

        Spacer(modifier = Modifier.height(12.dp))
        Text(
            text = stringResource(R.string.advisor_provenance_note),
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        if (insights.isEmpty()) {
            Spacer(modifier = Modifier.height(24.dp))
            AtlasCard {
                Column(modifier = Modifier.padding(20.dp)) {
                    Text(
                        text = stringResource(R.string.advisor_empty_title),
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.SemiBold
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = stringResource(R.string.advisor_empty_detail),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    GhostButton(
                        text = stringResource(R.string.advisor_docs_action),
                        onClick = { onAction(InsightAction.DOCUMENTS) }
                    )
                }
            }
        }

        val grouped = listOf(
            InsightPriority.CRITICAL to stringResource(R.string.advisor_group_critical),
            InsightPriority.HIGH to stringResource(R.string.advisor_group_high),
            InsightPriority.MEDIUM to stringResource(R.string.advisor_group_medium),
            InsightPriority.LOW to stringResource(R.string.advisor_group_low)
        )
        grouped.forEach { (priority, heading) ->
            val items = insights.filter { it.priority == priority }
            if (items.isNotEmpty()) {
                Spacer(modifier = Modifier.height(24.dp))
                SectionLabel(text = heading)
                items.forEach { insight ->
                    Spacer(modifier = Modifier.height(12.dp))
                    InsightCard(insight = insight, onAction = onAction)
                }
            }
        }
        Spacer(modifier = Modifier.height(32.dp))
    }
}

@Composable
private fun SummaryBar(insights: List<AdvisorInsight>) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        SummaryTile(stringResource(R.string.advisor_opportunities), insights.count { it.type == InsightType.OPPORTUNITY }, emeraldTone(), Modifier.weight(1f))
        SummaryTile(stringResource(R.string.advisor_risks), insights.count { it.type == InsightType.RISK }, redTone(), Modifier.weight(1f))
        SummaryTile(stringResource(R.string.advisor_actions), insights.count { it.type == InsightType.ACTION }, blueTone(), Modifier.weight(1f))
        SummaryTile(stringResource(R.string.advisor_wins), insights.count { it.type == InsightType.ACHIEVEMENT }, Gold, Modifier.weight(1f))
    }
}

@Composable
private fun SummaryTile(label: String, count: Int, color: Color, modifier: Modifier = Modifier) {
    AtlasCard(modifier = modifier) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 12.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = count.toString(),
                fontFamily = SpaceGrotesk,
                fontWeight = FontWeight.Bold,
                fontSize = 22.sp,
                color = color
            )
            Text(
                text = label,
                modifier = Modifier.padding(top = 2.dp),
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun InsightCard(
    insight: AdvisorInsight,
    onAction: (InsightAction) -> Unit
) {
    AtlasCard(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                TypePill(insight.type)
                Spacer(modifier = Modifier.padding(start = 6.dp))
                PriorityPill(insight.priority)
                Spacer(modifier = Modifier.weight(1f))
                Text(
                    text = "${insight.confidence}%",
                    fontFamily = SpaceGrotesk,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 12.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Text(
                text = insight.title,
                modifier = Modifier.padding(top = 12.dp),
                style = MaterialTheme.typography.titleMedium
            )
            Text(
                text = insight.detail,
                modifier = Modifier.padding(top = 6.dp),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            HorizontalDivider(modifier = Modifier.padding(vertical = 12.dp))
            Text(
                text = stringResource(R.string.advisor_expected_impact),
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = insight.impact,
                modifier = Modifier.padding(top = 4.dp),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Spacer(modifier = Modifier.height(12.dp))
            Text(
                text = stringResource(R.string.advisor_evidence).uppercase(),
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.SemiBold,
                letterSpacing = 1.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            insight.evidence.forEach { evidence ->
                Row(
                    modifier = Modifier.padding(top = 6.dp),
                    verticalAlignment = Alignment.Top
                ) {
                    Box(
                        modifier = Modifier
                            .padding(top = 6.dp)
                            .size(4.dp)
                            .background(insight.type.color(), CircleShape)
                    )
                    Text(
                        text = evidence,
                        modifier = Modifier.padding(start = 8.dp),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            if (insight.sources.isNotEmpty()) {
                val estimatedLabel = stringResource(R.string.advisor_source_estimated)
                val summary = insight.sources.joinToString("; ") { source ->
                    buildString {
                        append(source.docType.replace('_', ' '))
                        source.period?.let { append(" · $it") }
                        if (source.estimated) append(" · $estimatedLabel")
                    }
                }
                Spacer(modifier = Modifier.height(10.dp))
                Text(
                    text = "${stringResource(R.string.advisor_source_label)} $summary",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Spacer(modifier = Modifier.height(14.dp))
            GhostButton(
                text = insight.actionLabel,
                onClick = { onAction(insight.action) },
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}

@Composable
private fun TypePill(type: InsightType) {
    val (content, container) = when (type) {
        InsightType.OPPORTUNITY -> emeraldTone() to EmeraldSoft
        InsightType.RISK -> redTone() to RedSoft
        InsightType.ACTION -> blueTone() to BlueSoft
        InsightType.ACHIEVEMENT -> Gold to GoldSoft
    }
    StatusPill(text = typeLabel(type), contentColor = content, containerColor = container)
}

@Composable
private fun PriorityPill(priority: InsightPriority) {
    val (content, container) = when (priority) {
        InsightPriority.CRITICAL -> redTone() to RedSoft
        InsightPriority.HIGH -> Gold to GoldSoft
        InsightPriority.MEDIUM -> blueTone() to BlueSoft
        InsightPriority.LOW -> graphiteTone() to GraphiteSoft
    }
    StatusPill(text = priorityLabel(priority), contentColor = content, containerColor = container)
}

@Composable
private fun InsightType.color(): Color = when (this) {
    InsightType.OPPORTUNITY -> emeraldTone()
    InsightType.RISK -> redTone()
    InsightType.ACTION -> blueTone()
    InsightType.ACHIEVEMENT -> Gold
}

@Composable
private fun typeLabel(type: InsightType): String = stringResource(
    when (type) {
        InsightType.OPPORTUNITY -> R.string.advisor_type_opportunity
        InsightType.RISK -> R.string.advisor_type_risk
        InsightType.ACTION -> R.string.advisor_type_action
        InsightType.ACHIEVEMENT -> R.string.advisor_type_achievement
    }
)

@Composable
private fun priorityLabel(priority: InsightPriority): String = stringResource(
    when (priority) {
        InsightPriority.CRITICAL -> R.string.advisor_priority_critical
        InsightPriority.HIGH -> R.string.advisor_priority_high
        InsightPriority.MEDIUM -> R.string.advisor_priority_medium
        InsightPriority.LOW -> R.string.advisor_priority_low
    }
)
