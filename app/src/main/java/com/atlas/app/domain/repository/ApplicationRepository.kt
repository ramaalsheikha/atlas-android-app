package com.atlas.app.domain.repository

import com.atlas.app.domain.common.DataResult
import com.atlas.app.domain.model.FundingApplication

interface ApplicationRepository {
    suspend fun applications(): DataResult<List<FundingApplication>>
    suspend fun apply(opportunityId: String): DataResult<FundingApplication>
}
