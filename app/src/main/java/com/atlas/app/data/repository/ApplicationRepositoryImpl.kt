package com.atlas.app.data.repository

import com.atlas.app.data.remote.AtlasApi
import com.atlas.app.data.remote.dto.CreateApplicationDto
import com.atlas.app.data.remote.dto.toDomain
import com.atlas.app.domain.common.DataResult
import com.atlas.app.domain.common.map
import com.atlas.app.domain.model.FundingApplication
import com.atlas.app.domain.repository.ApplicationRepository
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class ApplicationRepositoryImpl @Inject constructor(
    private val api: AtlasApi
) : ApplicationRepository {

    override suspend fun applications(): DataResult<List<FundingApplication>> =
        safeApiCall { api.applications() }.map { paged -> paged.items.orEmpty().map { it.toDomain() } }

    override suspend fun apply(opportunityId: String): DataResult<FundingApplication> =
        safeApiCall { api.createApplication(CreateApplicationDto(opportunityId)) }.map { it.toDomain() }
}
