package com.atlas.app.data.repository

import com.atlas.app.data.remote.AtlasApi
import com.atlas.app.data.remote.dto.toDomain
import com.atlas.app.domain.common.DataResult
import com.atlas.app.domain.common.map
import com.atlas.app.domain.model.MatchedOpportunity
import com.atlas.app.domain.model.Opportunity
import com.atlas.app.domain.model.OpportunityDetail
import com.atlas.app.domain.repository.FundingRepository
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class FundingRepositoryImpl @Inject constructor(
    private val api: AtlasApi
) : FundingRepository {

    override suspend fun opportunities(): DataResult<List<Opportunity>> =
        safeApiCall { api.opportunities() }.map { list -> list.map { it.toDomain() } }

    override suspend fun matchedOpportunities(): DataResult<List<MatchedOpportunity>> =
        safeApiCall { api.matchedOpportunities() }.map { list -> list.map { it.toDomain() } }

    override suspend fun opportunity(id: String): DataResult<OpportunityDetail> =
        safeApiCall { api.opportunity(id) }.map { it.toDomain() }
}
