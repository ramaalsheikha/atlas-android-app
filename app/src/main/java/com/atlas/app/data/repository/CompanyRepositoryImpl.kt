package com.atlas.app.data.repository

import android.content.Context
import android.net.Uri
import android.provider.OpenableColumns
import com.atlas.app.data.remote.AtlasApi
import com.atlas.app.data.remote.dto.MarkNotificationReadDto
import com.atlas.app.data.remote.dto.toDomain
import com.atlas.app.domain.common.DataResult
import com.atlas.app.domain.common.map
import com.atlas.app.domain.model.Company
import com.atlas.app.domain.model.CompanySummary
import com.atlas.app.domain.model.DocumentItem
import com.atlas.app.domain.model.NotificationItem
import com.atlas.app.domain.repository.CompanyRepository
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.MultipartBody
import okhttp3.RequestBody.Companion.toRequestBody

@Singleton
class CompanyRepositoryImpl @Inject constructor(
    private val api: AtlasApi,
    @param:ApplicationContext private val context: Context
) : CompanyRepository {

    override suspend fun myCompany(): DataResult<Company> =
        safeApiCall { api.myCompany() }.map { it.toDomain() }

    override suspend fun summary(companyId: Int): DataResult<CompanySummary> =
        safeApiCall { api.companySummary(companyId) }.map { it.toDomain() }

    override suspend fun documents(companyId: Int): DataResult<List<DocumentItem>> =
        safeApiCall { api.documents(companyId) }
            .map { paged -> paged.items.orEmpty().map { it.toDomain() } }

    override suspend fun uploadDocument(
        name: String,
        type: String,
        fileUri: String
    ): DataResult<DocumentItem> {
        val filePart = filePart(fileUri)
            ?: return DataResult.Error("Could not read the selected document.")
        return safeApiCall {
            api.uploadDocument(
                name = name.toRequestBody("text/plain".toMediaType()),
                type = type.toRequestBody("text/plain".toMediaType()),
                file = filePart
            )
        }.map { it.toDomain() }
    }

    override suspend fun notifications(): DataResult<List<NotificationItem>> =
        safeApiCall { api.notifications() }.map { list -> list.map { it.toDomain() } }

    override suspend fun markNotificationRead(notificationId: Int): DataResult<NotificationItem> =
        safeApiCall { api.markNotificationRead(notificationId, MarkNotificationReadDto()) }
            .map { it.toDomain() }

    private suspend fun filePart(uriString: String): MultipartBody.Part? =
        withContext(Dispatchers.IO) {
            try {
                val uri = Uri.parse(uriString)
                val bytes = context.contentResolver.openInputStream(uri)?.use { it.readBytes() }
                    ?: return@withContext null
                val name = displayName(uri)
                val body = bytes.toRequestBody(mediaTypeFor(uri, name).toMediaType())
                MultipartBody.Part.createFormData("File", name, body)
            } catch (e: Exception) {
                null
            }
        }

    private fun mediaTypeFor(uri: Uri, name: String): String {
        context.contentResolver.getType(uri)?.let { return it }
        return when (name.substringAfterLast('.', "").lowercase()) {
            "jpg", "jpeg" -> "image/jpeg"
            "png" -> "image/png"
            else -> "application/pdf"
        }
    }

    private fun displayName(uri: Uri): String {
        var name = uri.lastPathSegment?.substringAfterLast('/') ?: "document.pdf"
        context.contentResolver
            .query(uri, arrayOf(OpenableColumns.DISPLAY_NAME), null, null, null)
            ?.use { cursor ->
                if (cursor.moveToFirst()) {
                    val index = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
                    if (index >= 0) name = cursor.getString(index)
                }
            }
        return name
    }
}
