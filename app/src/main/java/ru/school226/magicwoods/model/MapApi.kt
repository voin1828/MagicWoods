package ru.school226.magicwoods.model

import io.ktor.client.HttpClient
import io.ktor.client.request.get
import io.ktor.client.statement.HttpResponse
import io.ktor.client.statement.bodyAsText
import kotlinx.coroutines.delay
import org.json.JSONArray
import org.json.JSONObject
import kotlin.coroutines.cancellation.CancellationException
import kotlin.time.Duration.Companion.seconds

class MapApi(private val client: HttpClient) {
    suspend fun getTrees(): ApiResult<List<TreeDto>> {
        delay((0..3).random().seconds)

        when ((1..6).random()) {
            1 -> return ApiResult.Network
            2 -> return ApiResult.Failure("Что-то плохое случилось!")
        }

        return call(::parseList) {
            client.get("api/map/trees")
        }
    }

    private fun parseList(text: String): List<TreeDto> =
        JSONArray(text).let { a -> List(a.length()) { TreeDto.parse(a.getJSONObject(it)) } }

    private suspend fun <T> call(parse: (String) -> T, block: suspend () -> HttpResponse):
            ApiResult<T> = try {
        val response = block()
        when (response.status.value) {
            200, 201 -> ApiResult.Success(parse(response.bodyAsText()))
            401 -> ApiResult.Unauthorized
            404 -> ApiResult.NotFound
            409 -> ApiResult.Conflict(errorBody(response)?.error)
            400 -> {
                val body = errorBody(response)
                if (body?.errors != null) ApiResult.FieldErrors(body.errors)
                else ApiResult.Failure(body?.error)
            }
            else -> ApiResult.Failure("HTTP ${response.status.value}")
        }
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        ApiResult.Network
    }

    private suspend fun errorBody(response: HttpResponse): ErrorBody? =
        try {
            ErrorBody.parse(JSONObject(response.bodyAsText()))
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            null
        }

}

internal data class ErrorBody(val error: String? = null, val errors: Map<String, String>? = null) {
    companion object {
        fun parse(json: JSONObject) = ErrorBody(
            error = json.optStringOrNull("error"),
            errors = json.optJSONObject("errors")
                ?.let { o -> o.keys().asSequence().associateWith { o.getString(it) } },
        )
    }
}

private fun JSONObject.optStringOrNull(key: String): String? =
    if (isNull(key)) null else getString(key)


