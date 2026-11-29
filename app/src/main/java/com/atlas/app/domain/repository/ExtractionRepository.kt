package com.atlas.app.domain.repository

import com.atlas.app.domain.common.DataResult
import com.atlas.app.domain.model.AppConfig
import com.atlas.app.domain.model.Extraction
import com.atlas.app.domain.model.ExtractionFieldValue

interface ExtractionRepository {
    suspend fun appConfig(): DataResult<AppConfig>
    suspend fun extraction(documentId: Int): DataResult<Extraction?>
    suspend fun startExtraction(documentId: Int, docType: String?, lang: String?): DataResult<Extraction>
    suspend fun confirmExtraction(
        documentId: Int,
        fields: Map<String, ExtractionFieldValue>
    ): DataResult<Extraction>
}
