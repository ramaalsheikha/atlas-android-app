package com.atlas.app.presentation.kyb

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.atlas.app.R
import com.atlas.app.domain.model.DocumentStatus
import com.atlas.app.domain.model.ExtractionStatus
import com.atlas.app.domain.model.RequiredDocument
import com.atlas.app.presentation.common.AtlasCard
import com.atlas.app.presentation.common.ErrorContent
import com.atlas.app.presentation.common.GhostButton
import com.atlas.app.presentation.common.InkPanel
import com.atlas.app.presentation.common.LoadingContent
import com.atlas.app.presentation.common.ProgressTrack
import com.atlas.app.presentation.common.ScreenHeader
import com.atlas.app.presentation.common.SectionLabel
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
fun KybScreen(
    onBack: () -> Unit,
    viewModel: KybViewModel = hiltViewModel(),
    extractionViewModel: ExtractionReviewViewModel = hiltViewModel()
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val uploadState by viewModel.uploadState.collectAsStateWithLifecycle()
    val extractionState by extractionViewModel.uiState.collectAsStateWithLifecycle()

    LaunchedEffect(extractionState) {
        if (extractionState is ExtractionReviewUiState.Confirmed) {
            viewModel.refreshDocumentsSilently()
            extractionViewModel.dismiss()
        }
    }

    when (val current = state) {
        is UiState.Loading -> LoadingContent()
        is UiState.Error -> ErrorContent(message = current.message, onRetry = viewModel::load)
        is UiState.Success -> KybContent(
            data = current.data,
            uploadState = uploadState,
            onBack = onBack,
            onUpload = viewModel::upload,
            onDismissError = viewModel::dismissUploadError,
            onExtract = extractionViewModel::open
        )
    }

    if (extractionState !is ExtractionReviewUiState.Hidden) {
        ExtractionReviewSheet(
            state = extractionState,
            onDismiss = extractionViewModel::dismiss,
            onRetry = extractionViewModel::retry,
            onSelectDocType = extractionViewModel::selectDocType,
            onStartExtraction = extractionViewModel::startExtraction,
            onEditField = extractionViewModel::editField,
            onConfirm = extractionViewModel::confirm
        )
    }
}

@Composable
private fun KybContent(
    data: KybData,
    uploadState: UploadState,
    onBack: () -> Unit,
    onUpload: (RequiredDocument, String) -> Unit,
    onDismissError: () -> Unit,
    onExtract: (Int) -> Unit
) {
    var pendingRequirement by remember { mutableStateOf<RequiredDocument?>(null) }
    var cameraRequirement by remember { mutableStateOf<RequiredDocument?>(null) }
    val filePicker = rememberLauncherForActivityResult(
        ActivityResultContracts.OpenDocument()
    ) { uri ->
        val requirement = pendingRequirement
        pendingRequirement = null
        if (uri != null && requirement != null) {
            onUpload(requirement, uri.toString())
        }
    }

    cameraRequirement?.let { requirement ->
        DocumentCameraSheet(
            onCaptured = { uri ->
                cameraRequirement = null
                onUpload(requirement, uri)
            },
            onDismiss = { cameraRequirement = null }
        )
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 24.dp)
    ) {
        ScreenHeader(
            sectionLabel = stringResource(R.string.kyb_section),
            title = stringResource(R.string.kyb_title),
            onBack = onBack
        )
        Text(
            text = stringResource(R.string.kyb_subtitle),
            modifier = Modifier.padding(top = 8.dp),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        Spacer(modifier = Modifier.height(20.dp))
        ProgressCard(data)

        uploadState.error?.let { error ->
            Spacer(modifier = Modifier.height(16.dp))
            AtlasCard(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = error,
                        style = MaterialTheme.typography.bodySmall,
                        color = redTone()
                    )
                    GhostButton(
                        text = stringResource(R.string.common_dismiss),
                        onClick = onDismissError,
                        modifier = Modifier.padding(top = 12.dp)
                    )
                }
            }
        }

        data.categories.forEach { category ->
            val rows = data.requirements.filter { it.requirement.category == category }
            val verified = rows.count { it.status == DocumentStatus.VERIFIED }
            Spacer(modifier = Modifier.height(24.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                SectionLabel(text = stringResource(R.string.kyb_category_documents, categoryLabel(category)))
                Text(
                    text = "  " + stringResource(R.string.kyb_verified_count, verified.toString(), rows.size.toString()),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Spacer(modifier = Modifier.height(12.dp))
            rows.forEach { row ->
                DocumentRow(
                    row = row,
                    isUploading = uploadState.uploadingKey == row.requirement.key,
                    aiEnabled = data.aiEnabled,
                    onUploadClick = {
                        pendingRequirement = row.requirement
                        filePicker.launch(arrayOf("application/pdf", "image/*"))
                    },
                    onCaptureClick = { cameraRequirement = row.requirement },
                    onExtract = onExtract
                )
                Spacer(modifier = Modifier.height(10.dp))
            }
        }

        Spacer(modifier = Modifier.height(8.dp))
        AtlasCard(modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(
                    text = stringResource(R.string.kyb_tips_title),
                    style = MaterialTheme.typography.titleSmall
                )
                Text(
                    text = stringResource(R.string.kyb_tips_body),
                    modifier = Modifier.padding(top = 6.dp),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
        Spacer(modifier = Modifier.height(32.dp))
    }
}

@Composable
private fun ProgressCard(data: KybData) {
    InkPanel {
        Text(
            text = stringResource(R.string.kyb_progress),
            color = InkMuted,
            style = MaterialTheme.typography.labelMedium
        )
        Row(verticalAlignment = Alignment.Bottom) {
            Text(
                text = "${data.progressPct}%",
                color = Paper,
                fontFamily = SpaceGrotesk,
                fontWeight = FontWeight.Bold,
                fontSize = 40.sp,
                lineHeight = 46.sp
            )
            Text(
                text = stringResource(R.string.kyb_complete),
                modifier = Modifier.padding(start = 8.dp, bottom = 6.dp),
                color = InkMuted,
                style = MaterialTheme.typography.labelMedium
            )
        }
        Text(
            text = stringResource(R.string.kyb_verified_of, data.verifiedCount.toString(), data.requiredCount.toString()),
            modifier = Modifier.padding(top = 2.dp),
            color = InkMuted,
            style = MaterialTheme.typography.bodySmall
        )
        Spacer(modifier = Modifier.height(14.dp))
        ProgressTrack(
            progress = data.progressPct / 100f,
            color = if (data.progressPct == 100) emeraldTone() else Gold,
            trackHeight = 8.dp
        )
        if (data.progressPct < 100) {
            Text(
                text = stringResource(R.string.kyb_unlock_note),
                modifier = Modifier.padding(top = 12.dp),
                color = InkMuted,
                style = MaterialTheme.typography.bodySmall
            )
        }
    }
}

@Composable
private fun DocumentRow(
    row: KybRequirementState,
    isUploading: Boolean,
    aiEnabled: Boolean,
    onUploadClick: () -> Unit,
    onCaptureClick: () -> Unit,
    onExtract: (Int) -> Unit
) {
    var expanded by remember { mutableStateOf(false) }
    val status = row.status
    val document = row.document

    AtlasCard(modifier = Modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier
                .clickable { expanded = !expanded }
                .padding(16.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = requirementLabel(row.requirement.key, row.requirement.label),
                        style = MaterialTheme.typography.titleSmall
                    )
                    Row(
                        modifier = Modifier.padding(top = 2.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = categoryLabel(row.requirement.category),
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        if (!row.requirement.required) {
                            Text(
                                text = "  ·  " + stringResource(R.string.common_optional),
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
                if (isUploading) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(18.dp),
                        strokeWidth = 2.dp,
                        color = Gold
                    )
                } else {
                    DocumentStatusPill(status)
                }
            }

            if (document != null && document.extractionStatus != ExtractionStatus.UNKNOWN) {
                ExtractionStatusChip(
                    status = document.extractionStatus,
                    modifier = Modifier.padding(top = 8.dp),
                    onClick = when (document.extractionStatus) {
                        ExtractionStatus.PENDING_REVIEW,
                        ExtractionStatus.FAILED -> ({ onExtract(document.id) })
                        else -> null
                    }
                )
            }

            if (expanded) {
                Text(
                    text = requirementDescription(row.requirement.key, row.requirement.description),
                    modifier = Modifier.padding(top = 10.dp),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                if (status == DocumentStatus.REJECTED) {
                    Text(
                        text = stringResource(R.string.kyb_rejected_note),
                        modifier = Modifier.padding(top = 8.dp),
                        style = MaterialTheme.typography.bodySmall,
                        color = redTone()
                    )
                }
                if (status != DocumentStatus.VERIFIED) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 12.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        GhostButton(
                            text = when (status) {
                                DocumentStatus.REJECTED -> stringResource(R.string.kyb_reupload)
                                DocumentStatus.PENDING -> stringResource(R.string.kyb_replace)
                                else -> stringResource(R.string.kyb_upload)
                            },
                            onClick = onUploadClick,
                            modifier = Modifier.weight(1f),
                            enabled = !isUploading
                        )
                        GhostButton(
                            text = stringResource(R.string.kyb_capture),
                            onClick = onCaptureClick,
                            modifier = Modifier.weight(1f),
                            enabled = !isUploading
                        )
                    }
                }
                if (aiEnabled && document != null) {
                    GhostButton(
                        text = stringResource(R.string.ext_open_review),
                        onClick = { onExtract(document.id) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 12.dp),
                        enabled = !isUploading
                    )
                }
            }
        }
    }
}

@Composable
fun ExtractionStatusChip(
    status: ExtractionStatus,
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null
) {
    val (content, container) = when (status) {
        ExtractionStatus.PENDING_REVIEW -> Gold to GoldSoft
        ExtractionStatus.CONFIRMED -> emeraldTone() to EmeraldSoft
        ExtractionStatus.FAILED -> redTone() to RedSoft
        else -> blueTone() to BlueSoft
    }
    StatusPill(
        text = stringResource(
            when (status) {
                ExtractionStatus.PENDING_REVIEW -> R.string.ext_chip_review
                ExtractionStatus.CONFIRMED -> R.string.ext_chip_confirmed
                ExtractionStatus.FAILED -> R.string.ext_chip_failed
                else -> R.string.ext_chip_processing
            }
        ),
        contentColor = content,
        containerColor = container,
        modifier = if (onClick != null) modifier.clickable(onClick = onClick) else modifier
    )
}

@Composable
fun DocumentStatusPill(status: DocumentStatus) {
    val (content, container) = when (status) {
        DocumentStatus.VERIFIED -> emeraldTone() to EmeraldSoft
        DocumentStatus.PENDING -> Gold to GoldSoft
        DocumentStatus.REJECTED -> redTone() to RedSoft
        DocumentStatus.UNKNOWN -> blueTone() to BlueSoft
    }
    StatusPill(text = documentStatusLabel(status), contentColor = content, containerColor = container)
}

@Composable
fun documentStatusLabel(status: DocumentStatus): String = stringResource(
    when (status) {
        DocumentStatus.VERIFIED -> R.string.kyb_status_verified
        DocumentStatus.PENDING -> R.string.kyb_status_processing
        DocumentStatus.REJECTED -> R.string.kyb_status_rejected
        DocumentStatus.UNKNOWN -> R.string.kyb_status_pending_upload
    }
)

@Composable
private fun categoryLabel(category: String): String = when (category) {
    "Company" -> stringResource(R.string.kyb_cat_company)
    "Tax & Finance" -> stringResource(R.string.kyb_cat_tax_finance)
    "Legal" -> stringResource(R.string.kyb_cat_legal)
    "Financial" -> stringResource(R.string.kyb_cat_financial)
    else -> category
}

@Composable
private fun requirementLabel(key: String, fallback: String): String = when (key) {
    "cr" -> stringResource(R.string.kyb_doc_cr)
    "license" -> stringResource(R.string.kyb_doc_license)
    "tax" -> stringResource(R.string.kyb_doc_tax)
    "vat" -> stringResource(R.string.kyb_doc_vat)
    "social" -> stringResource(R.string.kyb_doc_social)
    "aoa" -> stringResource(R.string.kyb_doc_aoa)
    "ownership" -> stringResource(R.string.kyb_doc_ownership)
    "signatory" -> stringResource(R.string.kyb_doc_signatory)
    "id" -> stringResource(R.string.kyb_doc_id)
    "bank" -> stringResource(R.string.kyb_doc_bank)
    "income_statement" -> stringResource(R.string.kyb_doc_income_statement)
    "balance_sheet" -> stringResource(R.string.kyb_doc_balance_sheet)
    "cash_flow_statement" -> stringResource(R.string.kyb_doc_cash_flow_statement)
    "bank_statement" -> stringResource(R.string.kyb_doc_bank_statement)
    else -> fallback
}

@Composable
private fun requirementDescription(key: String, fallback: String): String = when (key) {
    "cr" -> stringResource(R.string.kyb_doc_cr_desc)
    "license" -> stringResource(R.string.kyb_doc_license_desc)
    "tax" -> stringResource(R.string.kyb_doc_tax_desc)
    "vat" -> stringResource(R.string.kyb_doc_vat_desc)
    "social" -> stringResource(R.string.kyb_doc_social_desc)
    "aoa" -> stringResource(R.string.kyb_doc_aoa_desc)
    "ownership" -> stringResource(R.string.kyb_doc_ownership_desc)
    "signatory" -> stringResource(R.string.kyb_doc_signatory_desc)
    "id" -> stringResource(R.string.kyb_doc_id_desc)
    "bank" -> stringResource(R.string.kyb_doc_bank_desc)
    "income_statement" -> stringResource(R.string.kyb_doc_income_statement_desc)
    "balance_sheet" -> stringResource(R.string.kyb_doc_balance_sheet_desc)
    "cash_flow_statement" -> stringResource(R.string.kyb_doc_cash_flow_statement_desc)
    "bank_statement" -> stringResource(R.string.kyb_doc_bank_statement_desc)
    else -> fallback
}
