package com.atlas.app.data.repository

import com.atlas.app.data.remote.AtlasApi
import com.atlas.app.data.remote.dto.ConfirmExtractionDto
import com.atlas.app.data.remote.dto.StartExtractionDto
import com.atlas.app.data.remote.dto.toDomain
import com.atlas.app.data.remote.dto.toJson
import com.atlas.app.domain.common.DataResult
import com.atlas.app.domain.common.map
import com.atlas.app.domain.model.AppConfig
import com.atlas.app.domain.model.Extraction
import com.atlas.app.domain.model.ExtractionFieldValue
import com.atlas.app.domain.repository.ExtractionRepository
import com.google.gson.GsonBuilder
import javax.inject.Inject
import javax.inject.Singleton
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.RequestBody.Companion.toRequestBody

@Singleton
class ExtractionRepositoryImpl @Inject constructor(
    private val api: AtlasApi
) : ExtractionRepository {

    private val confirmGson = GsonBuilder().serializeNulls().create()

    override suspend fun appConfig(): DataResult<AppConfig> =
        safeApiCall { api.appConfig() }.map { it.toDomain() }

    override suspend fun extraction(documentId: Int): DataResult<Extraction?> =
        safeApiCallOptional { api.extraction(documentId) }.map { it?.toDomain() }

    override suspend fun startExtraction(
        documentId: Int,
        docType: String?,
        lang: String?
    ): DataResult<Extraction> =
        safeApiCall { api.startExtraction(documentId, StartExtractionDto(docType = docType, lang = lang)) }
            .map { it.toDomain() }

    override suspend fun confirmExtraction(
        documentId: Int,
        fields: Map<String, ExtractionFieldValue>
    ): DataResult<Extraction> {
        val payload = ConfirmExtractionDto(fields.mapValues { it.value.toJson() })
        val body = confirmGson.toJson(payload).toRequestBody("application/json".toMediaType())
        return safeApiCall { api.confirmExtraction(documentId, body) }.map { it.toDomain() }
    }
}
