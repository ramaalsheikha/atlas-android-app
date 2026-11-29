package com.atlas.app.domain.repository

import com.atlas.app.domain.common.DataResult
import com.atlas.app.domain.model.Company
import com.atlas.app.domain.model.CompanySummary
import com.atlas.app.domain.model.DocumentItem
import com.atlas.app.domain.model.NotificationItem

interface CompanyRepository {
    suspend fun myCompany(): DataResult<Company>
    suspend fun summary(companyId: Int): DataResult<CompanySummary>
    suspend fun documents(companyId: Int): DataResult<List<DocumentItem>>
    suspend fun uploadDocument(name: String, type: String, fileUri: String): DataResult<DocumentItem>
    suspend fun notifications(): DataResult<List<NotificationItem>>
    suspend fun markNotificationRead(notificationId: Int): DataResult<NotificationItem>
}
