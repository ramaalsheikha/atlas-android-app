package com.atlas.app.domain.repository

import com.atlas.app.domain.common.DataResult
import com.atlas.app.domain.model.MatchedOpportunity
import com.atlas.app.domain.model.Opportunity
import com.atlas.app.domain.model.OpportunityDetail

interface FundingRepository {
    suspend fun opportunities(): DataResult<List<Opportunity>>
    suspend fun matchedOpportunities(): DataResult<List<MatchedOpportunity>>
    suspend fun opportunity(id: String): DataResult<OpportunityDetail>
}
