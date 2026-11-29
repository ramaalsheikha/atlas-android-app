package com.atlas.app.data.repository

import com.atlas.app.data.remote.dto.ApiErrorDto
import com.atlas.app.domain.common.DataResult
import com.google.gson.Gson
import com.google.gson.JsonParseException
import com.google.gson.JsonSyntaxException
import java.io.IOException
import retrofit2.Response

internal suspend fun <T> safeApiCall(call: suspend () -> Response<T>): DataResult<T> = try {
    val response = call()
    val body = response.body()
    when {
        response.isSuccessful && body != null -> DataResult.Success(body)
        response.isSuccessful -> DataResult.Error("The server returned an empty response.")
        else -> DataResult.Error(parseErrorMessage(response))
    }
} catch (e: IOException) {
    DataResult.Error(NETWORK_ERROR)
} catch (e: Exception) {
    DataResult.Error(readableMessage(e))
}

internal suspend fun <T> safeApiCallOptional(call: suspend () -> Response<T>): DataResult<T?> = try {
    val response = call()
    when {
        response.isSuccessful -> DataResult.Success(response.body())
        response.code() == 404 -> DataResult.Success(null)
        else -> DataResult.Error(parseErrorMessage(response))
    }
} catch (e: IOException) {
    DataResult.Error(NETWORK_ERROR)
} catch (e: Exception) {
    DataResult.Error(readableMessage(e))
}

private const val NETWORK_ERROR = "Could not reach the server. Check your connection and try again."
private const val UNEXPECTED_RESPONSE = "The server returned data this version of the app cannot read."

private fun readableMessage(e: Exception): String = when (e) {
    is JsonSyntaxException, is JsonParseException, is NumberFormatException, is IllegalStateException ->
        UNEXPECTED_RESPONSE
    else -> e.message?.takeIf { it.isNotBlank() && !it.startsWith("java.") }
        ?: "Something went wrong. Please try again."
}

private fun <T> parseErrorMessage(response: Response<T>): String {
    val raw = try {
        response.errorBody()?.string()
    } catch (e: IOException) {
        null
    }
    if (!raw.isNullOrBlank()) {
        val parsed = try {
            Gson().fromJson(raw, ApiErrorDto::class.java)?.message
        } catch (e: Exception) {
            null
        }
        if (!parsed.isNullOrBlank()) return parsed
    }
    return when (response.code()) {
        401 -> "Your session has expired. Please sign in again."
        403 -> "You do not have access to this resource."
        404 -> "The requested resource was not found."
        else -> "Request failed (${response.code()}). Please try again."
    }
}
