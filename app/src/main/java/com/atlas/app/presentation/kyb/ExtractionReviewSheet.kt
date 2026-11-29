package com.atlas.app.presentation.kyb

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.RadioButton
import androidx.compose.material3.RadioButtonDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.atlas.app.R
import com.atlas.app.domain.model.ExtractionFailureKind
import com.atlas.app.presentation.common.AtlasCard
import com.atlas.app.presentation.common.GhostButton
import com.atlas.app.presentation.common.PrimaryButton
import com.atlas.app.presentation.common.SectionLabel
import com.atlas.app.presentation.common.StatusPill
import com.atlas.app.presentation.theme.EmeraldSoft
import com.atlas.app.presentation.theme.Gold
import com.atlas.app.presentation.theme.GoldSoft
import com.atlas.app.presentation.theme.SpaceGrotesk
import com.atlas.app.presentation.theme.emeraldTone
import com.atlas.app.presentation.theme.redTone
import java.util.Locale
import kotlin.math.roundToInt

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ExtractionReviewSheet(
    state: ExtractionReviewUiState,
    onDismiss: () -> Unit,
    onRetry: () -> Unit,
    onSelectDocType: (String?) -> Unit,
    onStartExtraction: () -> Unit,
    onEditField: (String, String) -> Unit,
    onConfirm: () -> Unit
) {
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
        containerColor = MaterialTheme.colorScheme.surface
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 24.dp)
                .padding(bottom = 32.dp)
        ) {
            SectionLabel(text = stringResource(R.string.ext_section))
            Text(
                text = stringResource(R.string.ext_title),
                modifier = Modifier.padding(top = 4.dp),
                style = MaterialTheme.typography.headlineSmall
            )
            Text(
                text = stringResource(R.string.ext_subtitle),
                modifier = Modifier.padding(top = 6.dp),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(modifier = Modifier.height(20.dp))

            when (state) {
                is ExtractionReviewUiState.PickDocType -> PickDocTypeContent(
                    state = state,
                    onSelectDocType = onSelectDocType,
                    onStartExtraction = onStartExtraction,
                    onDismiss = onDismiss
                )
                is ExtractionReviewUiState.Review -> ReviewContent(
                    state = state,
                    onEditField = onEditField,
                    onConfirm = onConfirm,
                    onDismiss = onDismiss
                )
                is ExtractionReviewUiState.Failed -> FailedContent(
                    kind = state.kind,
                    onRetry = onRetry,
                    onDismiss = onDismiss
                )
                is ExtractionReviewUiState.Processing -> ProcessingContent(state.queuePosition)
                else -> ProcessingContent(queuePosition = null)
            }
        }
    }
}

@Composable
private fun ProcessingContent(queuePosition: Int?) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 32.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        CircularProgressIndicator(color = Gold, strokeWidth = 2.5.dp)
        Text(
            text = stringResource(R.string.ext_processing),
            modifier = Modifier.padding(top = 16.dp),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        if (queuePosition != null && queuePosition > 1) {
            Text(
                text = stringResource(R.string.ext_queue_position, queuePosition.toString()),
                modifier = Modifier.padding(top = 6.dp),
                fontFamily = SpaceGrotesk,
                style = MaterialTheme.typography.labelSmall,
                color = Gold
            )
        }
    }
}

@Composable
private fun PickDocTypeContent(
    state: ExtractionReviewUiState.PickDocType,
    onSelectDocType: (String?) -> Unit,
    onStartExtraction: () -> Unit,
    onDismiss: () -> Unit
) {
    Text(
        text = stringResource(R.string.ext_picker_hint),
        style = MaterialTheme.typography.bodySmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant
    )
    Spacer(modifier = Modifier.height(16.dp))
    DocTypeOption(
        label = stringResource(R.string.ext_type_auto),
        selected = state.selected == null,
        onClick = { onSelectDocType(null) }
    )
    extractionDocTypes.forEach { docType ->
        Spacer(modifier = Modifier.height(8.dp))
        DocTypeOption(
            label = docTypeLabel(docType),
            selected = state.selected == docType,
            onClick = { onSelectDocType(docType) }
        )
    }
    Spacer(modifier = Modifier.height(20.dp))
    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        PrimaryButton(
            text = stringResource(R.string.ext_picker_start),
            onClick = onStartExtraction,
            modifier = Modifier.weight(1f)
        )
        GhostButton(
            text = stringResource(R.string.ext_close),
            onClick = onDismiss,
            modifier = Modifier.weight(1f)
        )
    }
}

@Composable
private fun DocTypeOption(
    label: String,
    selected: Boolean,
    onClick: () -> Unit
) {
    val shape = RoundedCornerShape(9.dp)
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(shape)
            .border(
                width = 1.dp,
                color = if (selected) Gold else MaterialTheme.colorScheme.outline,
                shape = shape
            )
            .then(if (selected) Modifier.background(GoldSoft) else Modifier)
            .clickable(onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        RadioButton(
            selected = selected,
            onClick = onClick,
            modifier = Modifier.size(20.dp),
            colors = RadioButtonDefaults.colors(
                selectedColor = Gold,
                unselectedColor = MaterialTheme.colorScheme.outline
            )
        )
        Text(
            text = label,
            modifier = Modifier.padding(start = 12.dp),
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal
        )
    }
}

@Composable
private fun FailedContent(
    kind: ExtractionFailureKind,
    onRetry: () -> Unit,
    onDismiss: () -> Unit
) {
    AtlasCard(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = stringResource(R.string.ext_failed_title),
                style = MaterialTheme.typography.titleSmall,
                color = redTone()
            )
            Text(
                text = stringResource(
                    when (kind) {
                        ExtractionFailureKind.LOW_OCR_QUALITY -> R.string.ext_failed_ocr
                        ExtractionFailureKind.CLASSIFY_UNCERTAIN -> R.string.ext_failed_classify
                        ExtractionFailureKind.GENERIC -> R.string.ext_failed_generic
                    }
                ),
                modifier = Modifier.padding(top = 6.dp),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
    Spacer(modifier = Modifier.height(16.dp))
    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        PrimaryButton(
            text = stringResource(R.string.common_retry),
            onClick = onRetry,
            modifier = Modifier.weight(1f)
        )
        GhostButton(
            text = stringResource(R.string.ext_close),
            onClick = onDismiss,
            modifier = Modifier.weight(1f)
        )
    }
}

@Composable
private fun ReviewContent(
    state: ExtractionReviewUiState.Review,
    onEditField: (String, String) -> Unit,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit
) {
    AtlasCard(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = stringResource(R.string.ext_doctype),
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = docTypeLabel(state.docType),
                modifier = Modifier.weight(1f),
                style = MaterialTheme.typography.titleSmall
            )
            state.ocrConfidence?.let { confidence ->
                Text(
                    text = stringResource(
                        R.string.ext_ocr_confidence,
                        (confidence * 100).roundToInt().toString()
                    ),
                    fontFamily = SpaceGrotesk,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }

    if (state.warnings.isNotEmpty()) {
        Spacer(modifier = Modifier.height(12.dp))
        AtlasCard(modifier = Modifier.fillMaxWidth()) {
            Column(
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                state.warnings.forEach { warning ->
                    Text(
                        text = warning,
                        style = MaterialTheme.typography.bodySmall,
                        color = Gold
                    )
                }
            }
        }
    }

    Spacer(modifier = Modifier.height(12.dp))
    Text(
        text = stringResource(R.string.ext_hint),
        style = MaterialTheme.typography.bodySmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant
    )
    Spacer(modifier = Modifier.height(16.dp))

    state.fields.forEach { entry ->
        ExtractionFieldRow(entry = entry, onEditField = onEditField)
        Spacer(modifier = Modifier.height(14.dp))
    }

    state.confirmError?.let { error ->
        Text(
            text = when (error) {
                is ExtractionConfirmError.InvalidNumber ->
                    stringResource(R.string.ext_error_number, fieldLabel(error.fieldKey))
                is ExtractionConfirmError.Api -> error.message
            },
            style = MaterialTheme.typography.bodySmall,
            color = redTone()
        )
        Spacer(modifier = Modifier.height(12.dp))
    }

    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        PrimaryButton(
            text = stringResource(
                if (state.alreadyConfirmed) R.string.ext_reconfirm else R.string.ext_confirm
            ),
            onClick = onConfirm,
            modifier = Modifier.weight(1f),
            loading = state.confirming
        )
        GhostButton(
            text = stringResource(R.string.ext_close),
            onClick = onDismiss,
            modifier = Modifier.weight(1f),
            enabled = !state.confirming
        )
    }
}

@Composable
private fun ExtractionFieldRow(
    entry: ExtractionFieldEntry,
    onEditField: (String, String) -> Unit
) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                text = fieldLabel(entry.key),
                modifier = Modifier.weight(1f),
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.SemiBold
            )
            if (entry.verified) {
                StatusPill(
                    text = stringResource(R.string.ext_flag_verified),
                    contentColor = emeraldTone(),
                    containerColor = EmeraldSoft
                )
            } else if (entry.needsReview) {
                StatusPill(
                    text = stringResource(R.string.ext_flag_check),
                    contentColor = Gold,
                    containerColor = GoldSoft
                )
            }
        }
        OutlinedTextField(
            value = entry.value,
            onValueChange = { onEditField(entry.key, it) },
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 6.dp),
            singleLine = true,
            shape = RoundedCornerShape(9.dp),
            textStyle = if (entry.numeric) {
                MaterialTheme.typography.bodyLarge.copy(fontFamily = SpaceGrotesk)
            } else {
                MaterialTheme.typography.bodyLarge
            },
            keyboardOptions = KeyboardOptions(
                keyboardType = if (entry.numeric) KeyboardType.Decimal else KeyboardType.Text
            ),
            placeholder = {
                if (entry.needsReview) {
                    Text(text = stringResource(R.string.ext_placeholder_missing))
                }
            },
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = if (entry.needsReview) Gold else MaterialTheme.colorScheme.onBackground,
                unfocusedBorderColor = if (entry.needsReview) Gold else MaterialTheme.colorScheme.outline,
                cursorColor = Gold
            )
        )
    }
}

@Composable
private fun docTypeLabel(docType: String?): String = when (docType) {
    "electricity_bill" -> stringResource(R.string.ext_type_electricity_bill)
    "water_bill" -> stringResource(R.string.ext_type_water_bill)
    "commercial_registration" -> stringResource(R.string.ext_type_commercial_registration)
    "bank_statement" -> stringResource(R.string.ext_type_bank_statement)
    "income_statement" -> stringResource(R.string.ext_type_income_statement)
    "balance_sheet" -> stringResource(R.string.ext_type_balance_sheet)
    "cash_flow_statement" -> stringResource(R.string.ext_type_cash_flow_statement)
    "tax_clearance" -> stringResource(R.string.ext_type_tax_clearance)
    "social_security_report" -> stringResource(R.string.ext_type_social_security_report)
    "payroll_summary" -> stringResource(R.string.ext_type_payroll_summary)
    "fuel_invoice" -> stringResource(R.string.ext_type_fuel_invoice)
    "waste_report" -> stringResource(R.string.ext_type_waste_report)
    "municipality_license" -> stringResource(R.string.ext_type_municipality_license)
    "employee_id" -> stringResource(R.string.ext_type_employee_id)
    "owner_id" -> stringResource(R.string.ext_type_owner_id)
    else -> docType.orEmpty()
}

private fun fieldLabel(key: String): String = key
    .split('_')
    .joinToString(" ") { part ->
        part.replaceFirstChar { if (it.isLowerCase()) it.titlecase(Locale.getDefault()) else it.toString() }
    }
