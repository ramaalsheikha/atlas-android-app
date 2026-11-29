package com.atlas.app.data.repository

import com.atlas.app.data.remote.AtlasApi
import com.atlas.app.data.remote.dto.toDomain
import com.atlas.app.domain.common.DataResult
import com.atlas.app.domain.common.map
import com.atlas.app.domain.model.DealRoom
import com.atlas.app.domain.repository.DealRepository
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class DealRepositoryImpl @Inject constructor(
    private val api: AtlasApi
) : DealRepository {

    override suspend fun dealRoom(applicationId: String): DataResult<DealRoom> =
        safeApiCall { api.dealRoom(applicationId) }.map { it.toDomain() }

    override suspend fun sign(applicationId: String): DataResult<DealRoom> =
        safeApiCall { api.signDeal(applicationId) }.map { it.toDomain() }
}
