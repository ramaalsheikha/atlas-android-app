package com.atlas.app.domain.repository

import com.atlas.app.domain.common.DataResult
import com.atlas.app.domain.model.DealRoom

interface DealRepository {
    suspend fun dealRoom(applicationId: String): DataResult<DealRoom>
    suspend fun sign(applicationId: String): DataResult<DealRoom>
}
