package com.atlas.app.presentation.readiness

import androidx.compose.foundation.background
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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.Warning
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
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
import com.atlas.app.domain.model.ChecklistImpact
import com.atlas.app.domain.model.ChecklistItem
import com.atlas.app.domain.model.ReadinessAction
import com.atlas.app.domain.model.ReadinessCategory
import com.atlas.app.domain.model.ReadinessReport
import com.atlas.app.domain.model.ReadinessStatus
import com.atlas.app.presentation.common.AtlasCard
import com.atlas.app.presentation.common.ErrorContent
import com.atlas.app.presentation.common.GhostButton
import com.atlas.app.presentation.common.InkPanel
import com.atlas.app.presentation.common.LoadingContent
import com.atlas.app.presentation.common.ProgressTrack
import com.atlas.app.presentation.common.ScreenHeader
import com.atlas.app.presentation.common.StatusPill
import com.atlas.app.presentation.common.UiState
import com.atlas.app.presentation.theme.BlueSoft
import com.atlas.app.presentation.theme.EmeraldSoft
import com.atlas.app.presentation.theme.Gold
import com.atlas.app.presentation.theme.GoldSoft
import com.atlas.app.presentation.theme.InkMuted
import com.atlas.app.presentation.theme.Paper
import com.atlas.app.presentation.theme.RedSoft
import com.atlas.app.presentation.theme.SpaceGrotesk
import com.atlas.app.presentation.theme.blueTone
import com.atlas.app.presentation.theme.emeraldTone
import com.atlas.app.presentation.theme.redTone

@Composable
fun ReadinessScreen(
    onBack: () -> Unit,
    onAction: (ReadinessAction) -> Unit,
    viewModel: ReadinessViewModel = hiltViewModel()
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    when (val current = state) {
        is UiState.Loading -> LoadingContent()
        is UiState.Error -> ErrorContent(message = current.message, onRetry = viewModel::load)
        is UiState.Success -> ReadinessContent(
            report = current.data,
            onBack = onBack,
            onAction = onAction
        )
    }
}

@Composable
private fun ReadinessContent(
    report: ReadinessReport,
    onBack: () -> Unit,
    onAction: (ReadinessAction) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 24.dp)
    ) {
        ScreenHeader(
            sectionLabel = stringResource(R.string.readiness_section),
            title = stringResource(R.string.readiness_title),
            onBack = onBack
        )
        Text(
            text = stringResource(R.string.readiness_subtitle),
            modifier = Modifier.padding(top = 8.dp),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        Spacer(modifier = Modifier.height(20.dp))
        OverallScoreCard(report)

        Spacer(modifier = Modifier.height(24.dp))
        report.categories.forEach { category ->
            CategoryCard(category = category, onAction = onAction)
            Spacer(modifier = Modifier.height(16.dp))
        }
        Spacer(modifier = Modifier.height(16.dp))
    }
}

@Composable
private fun OverallScoreCard(report: ReadinessReport) {
    InkPanel {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = stringResource(R.string.readiness_overall),
                    color = InkMuted,
                    style = MaterialTheme.typography.labelMedium
                )
                Row(verticalAlignment = Alignment.Bottom) {
                    Text(
                        text = report.overallScore.toString(),
                        color = Paper,
                        fontFamily = SpaceGrotesk,
                        fontWeight = FontWeight.Bold,
                        fontSize = 48.sp,
                        lineHeight = 54.sp
                    )
                    Text(
                        text = "/100",
                        modifier = Modifier.padding(start = 4.dp, bottom = 8.dp),
                        color = InkMuted,
                        fontFamily = SpaceGrotesk,
                        fontWeight = FontWeight.Medium,
                        fontSize = 18.sp
                    )
                }
            }
            StatusPill(
                text = report.tierLabel,
                contentColor = Gold,
                containerColor = GoldSoft
            )
        }
        Text(
            text = report.headline,
            modifier = Modifier.padding(top = 8.dp),
            color = InkMuted,
            style = MaterialTheme.typography.bodySmall
        )
    }
}

@Composable
private fun CategoryCard(
    category: ReadinessCategory,
    onAction: (ReadinessAction) -> Unit
) {
    val statusColor = category.status.color()
    AtlasCard(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = category.label,
                        style = MaterialTheme.typography.titleMedium
                    )
                    StatusPill(
                        text = statusLabel(category.status),
                        contentColor = statusColor,
                        containerColor = category.status.containerColor(),
                        modifier = Modifier.padding(top = 6.dp)
                    )
                }
                Column(horizontalAlignment = Alignment.End) {
                    Row(verticalAlignment = Alignment.Bottom) {
                        Text(
                            text = category.score.toString(),
                            fontFamily = SpaceGrotesk,
                            fontWeight = FontWeight.Bold,
                            fontSize = 24.sp,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = "/${category.maxScore}",
                            modifier = Modifier.padding(start = 2.dp, bottom = 2.dp),
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            ProgressTrack(
                progress = category.score.toFloat() / category.maxScore.toFloat(),
                color = statusColor,
                modifier = Modifier.padding(top = 12.dp)
            )

            Spacer(modifier = Modifier.height(14.dp))
            category.items.forEach { item ->
                ChecklistRow(item)
                Spacer(modifier = Modifier.height(8.dp))
            }

            HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp))
            Text(
                text = category.insight,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Spacer(modifier = Modifier.height(14.dp))
            GhostButton(
                text = category.actionLabel,
                onClick = { onAction(category.action) },
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}

@Composable
private fun ChecklistRow(item: ChecklistItem) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        val (icon, tint) = when {
            item.met -> Icons.Outlined.CheckCircle to emeraldTone()
            item.impact == ChecklistImpact.HIGH -> Icons.Outlined.Warning to redTone()
            else -> Icons.Outlined.Info to Gold
        }
        Icon(
            imageVector = icon,
            contentDescription = null,
            modifier = Modifier.size(16.dp),
            tint = tint
        )
        Text(
            text = item.label,
            modifier = Modifier
                .weight(1f)
                .padding(start = 8.dp),
            style = MaterialTheme.typography.bodySmall,
            color = if (item.met) {
                MaterialTheme.colorScheme.onSurfaceVariant
            } else {
                MaterialTheme.colorScheme.onSurface
            }
        )
        if (!item.met) {
            ImpactDot(item.impact)
        }
    }
}

@Composable
private fun ImpactDot(impact: ChecklistImpact) {
    val color = when (impact) {
        ChecklistImpact.HIGH -> redTone()
        ChecklistImpact.MEDIUM -> Gold
        ChecklistImpact.LOW -> blueTone()
    }
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(
            modifier = Modifier
                .size(6.dp)
                .background(color, CircleShape)
        )
        Text(
            text = impactLabel(impact),
            modifier = Modifier.padding(start = 4.dp),
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
private fun ReadinessStatus.color(): Color = when (this) {
    ReadinessStatus.STRONG -> emeraldTone()
    ReadinessStatus.GOOD -> blueTone()
    ReadinessStatus.NEEDS_WORK -> Gold
    ReadinessStatus.CRITICAL -> redTone()
}

@Composable
private fun ReadinessStatus.containerColor(): Color = when (this) {
    ReadinessStatus.STRONG -> EmeraldSoft
    ReadinessStatus.GOOD -> BlueSoft
    ReadinessStatus.NEEDS_WORK -> GoldSoft
    ReadinessStatus.CRITICAL -> RedSoft
}

@Composable
private fun statusLabel(status: ReadinessStatus): String = stringResource(
    when (status) {
        ReadinessStatus.STRONG -> R.string.readiness_status_strong
        ReadinessStatus.GOOD -> R.string.readiness_status_good
        ReadinessStatus.NEEDS_WORK -> R.string.readiness_status_needs_work
        ReadinessStatus.CRITICAL -> R.string.readiness_status_critical
    }
)

@Composable
private fun impactLabel(impact: ChecklistImpact): String = stringResource(
    when (impact) {
        ChecklistImpact.HIGH -> R.string.readiness_impact_high
        ChecklistImpact.MEDIUM -> R.string.readiness_impact_medium
        ChecklistImpact.LOW -> R.string.readiness_impact_low
    }
)
