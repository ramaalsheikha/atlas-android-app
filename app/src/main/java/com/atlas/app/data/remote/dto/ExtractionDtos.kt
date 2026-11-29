package com.atlas.app.data.remote.dto

import com.atlas.app.domain.model.AppConfig
import com.atlas.app.domain.model.Extraction
import com.atlas.app.domain.model.ExtractionFieldFlag
import com.atlas.app.domain.model.ExtractionFieldValue
import com.atlas.app.domain.model.ExtractionStatus
import com.google.gson.JsonArray
import com.google.gson.JsonElement
import com.google.gson.JsonNull
import com.google.gson.JsonPrimitive

data class AppConfigDto(
    val aiEnabled: Boolean?,
    val aiReady: Boolean?
)

data class ExtractionDto(
    val id: Int?,
    val documentId: Int?,
    val status: String?,
    val docType: String?,
    val schemaVersion: Int?,
    val fields: Map<String, JsonElement>?,
    val fieldFlags: Map<String, String>?,
    val warnings: List<String>?,
    val confirmedFields: Map<String, JsonElement>?,
    val ocrConfidence: Double?,
    val compositeConfidence: Double?,
    val queuePosition: Int?,
    val error: String?,
    val confirmedAt: String?,
    val createdAt: String?
)

data class StartExtractionDto(
    val docType: String? = null,
    val lang: String? = null
)

data class ConfirmExtractionDto(
    val fields: Map<String, JsonElement>
)

fun AppConfigDto.toDomain(): AppConfig = AppConfig(
    aiEnabled = aiEnabled ?: false,
    aiReady = aiReady ?: false
)

fun ExtractionDto.toDomain(): Extraction = Extraction(
    id = id ?: 0,
    documentId = documentId ?: 0,
    status = ExtractionStatus.fromApi(status),
    docType = docType,
    schemaVersion = schemaVersion,
    fields = fields.orEmpty().mapValues { it.value.toFieldValue() },
    fieldFlags = fieldFlags.orEmpty().mapValues { ExtractionFieldFlag.fromApi(it.value) },
    warnings = warnings.orEmpty(),
    confirmedFields = confirmedFields.orEmpty().mapValues { it.value.toFieldValue() },
    ocrConfidence = ocrConfidence,
    compositeConfidence = compositeConfidence,
    queuePosition = queuePosition,
    error = error,
    confirmedAt = confirmedAt,
    createdAt = createdAt
)

fun ExtractionFieldValue.toJson(): JsonElement = when (this) {
    is ExtractionFieldValue.TextValue -> JsonPrimitive(value)
    is ExtractionFieldValue.NumberValue ->
        if (value % 1.0 == 0.0) JsonPrimitive(value.toLong()) else JsonPrimitive(value)
    is ExtractionFieldValue.ListValue -> JsonArray().apply { values.forEach { add(it) } }
    ExtractionFieldValue.NullValue -> JsonNull.INSTANCE
}

private fun JsonElement.toFieldValue(): ExtractionFieldValue = when {
    isJsonNull -> ExtractionFieldValue.NullValue
    isJsonArray -> ExtractionFieldValue.ListValue(
        asJsonArray.map { element -> if (element.isJsonPrimitive) element.asString else element.toString() }
    )
    isJsonPrimitive && asJsonPrimitive.isNumber ->
        ExtractionFieldValue.NumberValue(asDouble, asString)
    isJsonPrimitive -> ExtractionFieldValue.TextValue(asString)
    else -> ExtractionFieldValue.TextValue(toString())
}
