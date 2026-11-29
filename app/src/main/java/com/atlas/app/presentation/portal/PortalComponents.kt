package com.atlas.app.presentation.portal

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.atlas.app.domain.model.ApplicationStatus
import com.atlas.app.presentation.common.AtlasCard
import com.atlas.app.presentation.common.AtlasWordmark
import com.atlas.app.presentation.common.ProgressTrack
import com.atlas.app.presentation.common.SectionLabel
import com.atlas.app.presentation.common.StatusPill
import com.atlas.app.presentation.theme.Gold
import com.atlas.app.presentation.theme.SpaceGrotesk
import java.util.Locale
import kotlin.math.abs
import kotlin.math.roundToInt

@Composable
fun PortalHeader(
    sectionLabel: String,
    title: String,
    modifier: Modifier = Modifier,
    trailing: @Composable (() -> Unit)? = null
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            SectionLabel(text = sectionLabel)
            Text(
                text = title,
                modifier = Modifier.padding(top = 4.dp),
                style = MaterialTheme.typography.headlineSmall
            )
        }
        trailing?.invoke()
        AtlasWordmark(fontSize = 20.sp)
    }
}

@Composable
fun PortalKpi(
    label: String,
    value: String,
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null
) {
    AtlasCard(
        modifier = modifier.then(
            if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier
        )
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Text(
                text = value,
                fontFamily = SpaceGrotesk,
                fontWeight = FontWeight.SemiBold,
                fontSize = 22.sp,
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = label,
                modifier = Modifier.padding(top = 4.dp),
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
fun MetricRow(
    label: String,
    value: String,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = label,
            modifier = Modifier.weight(1f),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Text(
            text = value,
            fontFamily = SpaceGrotesk,
            fontWeight = FontWeight.Medium,
            fontSize = 14.sp,
            color = MaterialTheme.colorScheme.onSurface
        )
    }
}

@Composable
fun DistributionBar(
    label: String,
    count: Int,
    max: Int,
    modifier: Modifier = Modifier,
    color: Color = Gold,
    valueLabel: String = count.toString()
) {
    Column(modifier = modifier.fillMaxWidth().padding(vertical = 6.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                text = label,
                modifier = Modifier.weight(1f),
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Text(
                text = valueLabel,
                fontFamily = SpaceGrotesk,
                fontWeight = FontWeight.SemiBold,
                fontSize = 13.sp,
                color = MaterialTheme.colorScheme.onSurface
            )
        }
        ProgressTrack(
            progress = if (max <= 0) 0f else count.toFloat() / max.toFloat(),
            color = color,
            modifier = Modifier.padding(top = 6.dp),
            trackHeight = 6.dp
        )
    }
}

@Composable
fun TrendChart(
    points: List<Pair<String, Double>>,
    modifier: Modifier = Modifier,
    color: Color = Gold
) {
    if (points.isEmpty()) return
    val max = points.maxOf { it.second }.takeIf { it > 0.0 } ?: 1.0
    Row(
        modifier = modifier
            .fillMaxWidth()
            .height(140.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.Bottom
    ) {
        points.takeLast(8).forEach { (label, value) ->
            Column(
                modifier = Modifier.weight(1f),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Bottom
            ) {
                Text(
                    text = compactNumber(value),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(modifier = Modifier.height(4.dp))
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height((6 + (value / max * 84.0)).dp)
                        .clip(RoundedCornerShape(topStart = 4.dp, topEnd = 4.dp))
                        .background(color)
                )
                Text(
                    text = label.takeLast(7),
                    modifier = Modifier.padding(top = 6.dp),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
fun ListRowCard(
    title: String,
    subtitle: String,
    modifier: Modifier = Modifier,
    trailingLabel: String? = null,
    status: (@Composable () -> Unit)? = null,
    onClick: (() -> Unit)? = null
) {
    AtlasCard(
        modifier = modifier
            .fillMaxWidth()
            .then(if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier)
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = subtitle,
                    modifier = Modifier.padding(top = 4.dp),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column(horizontalAlignment = Alignment.End) {
                if (trailingLabel != null) {
                    Text(
                        text = trailingLabel,
                        fontFamily = SpaceGrotesk,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 14.sp,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
                if (status != null) {
                    Spacer(modifier = Modifier.height(6.dp))
                    status()
                }
            }
        }
    }
}

@Composable
fun ApplicationStatusPill(status: ApplicationStatus) {
    val scheme = MaterialTheme.colorScheme
    val (content, container) = when (status) {
        ApplicationStatus.APPROVED, ApplicationStatus.DISBURSED -> scheme.onSurface to Gold.copy(alpha = 0.22f)
        ApplicationStatus.REJECTED -> scheme.error to scheme.errorContainer
        ApplicationStatus.UNDER_REVIEW, ApplicationStatus.SUBMITTED -> scheme.onSurface to scheme.surfaceVariant
        else -> scheme.onSurfaceVariant to scheme.surfaceVariant
    }
    StatusPill(text = status.label, contentColor = content, containerColor = container)
}

@Composable
fun TextPill(text: String) {
    StatusPill(
        text = text,
        contentColor = MaterialTheme.colorScheme.onSurface,
        containerColor = MaterialTheme.colorScheme.surfaceVariant
    )
}

fun compactNumber(value: Double): String {
    val abs = abs(value)
    return when {
        abs >= 1_000_000 -> String.format(Locale.US, "%.1fM", value / 1_000_000)
        abs >= 1_000 -> String.format(Locale.US, "%.1fK", value / 1_000)
        else -> value.roundToInt().toString()
    }
}

fun money(value: Double, currency: String = "JOD"): String =
    "$currency ${String.format(Locale.US, "%,.0f", value)}"

fun percent(value: Double): String = "${value.roundToInt()}%"

fun rateAsPercent(fraction: Double): String = "${(fraction * 100).roundToInt()}%"

fun titleCase(value: String): String = value
    .replace('_', ' ')
    .split(' ')
    .filter { it.isNotBlank() }
    .joinToString(" ") { part -> part.replaceFirstChar { it.uppercase() } }

@Composable
fun RefreshOnResume(load: () -> Unit) {
    val owner = LocalLifecycleOwner.current
    DisposableEffect(owner) {
        var skippedInitial = false
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                if (skippedInitial) load() else skippedInitial = true
            }
        }
        owner.lifecycle.addObserver(observer)
        onDispose { owner.lifecycle.removeObserver(observer) }
    }
}
