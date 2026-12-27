package id.ac.binus.bloommts.data.client

import android.content.Context
import com.android.volley.Request
import com.android.volley.RequestQueue
import com.android.volley.VolleyError
import com.android.volley.toolbox.JsonObjectRequest
import com.android.volley.toolbox.Volley
import id.ac.binus.bloommts.BuildConfig
import java.io.IOException
import kotlin.coroutines.resume
import kotlin.coroutines.resumeWithException
import kotlinx.coroutines.suspendCancellableCoroutine
import org.json.JSONObject

class ApiError(val status: Int) : IOException()

class VolleyClient private constructor(context: Context) {

    val baseUrl = BuildConfig.BLOOM_API_BASE_URL

    val requestQueue: RequestQueue by lazy {
        Volley.newRequestQueue(context.applicationContext)
    }

    fun <T> addToRequestQueue(req: Request<T>) {
        requestQueue.add(req)
    }

    suspend fun request(
        path: String,
        method: String = "GET",
        data: JSONObject? = null,
        token: suspend (Boolean) -> String
    ): JSONObject {
        val normalizedBaseUrl = baseUrl.removeSuffix("/")
        val url = if (normalizedBaseUrl.endsWith("/api")) {
            "$normalizedBaseUrl/$path"
        } else {
            "$normalizedBaseUrl/api/$path"
        }

        for (refresh in listOf(false, true)) {
            try {
                val accessToken = if (path != "lessons") token(refresh) else null
                return executeRequest(url, method, data, accessToken)
            } catch (e: ApiError) {
                if (refresh || e.status != 401 || path == "lessons") throw e
            }
        }
        throw ApiError(401)
    }

    private suspend fun executeRequest(
        url: String,
        method: String,
        data: JSONObject?,
        accessToken: String?
    ): JSONObject = suspendCancellableCoroutine { continuation ->
        val volleyMethod = when (method.uppercase()) {
            "POST" -> Request.Method.POST
            "PUT" -> Request.Method.PUT
            "PATCH" -> Request.Method.PATCH
            "DELETE" -> Request.Method.DELETE
            "HEAD" -> Request.Method.HEAD
            else -> Request.Method.GET
        }
        val requestBody = if (volleyMethod == Request.Method.GET || volleyMethod == Request.Method.HEAD) {
            null
        } else {
            data ?: JSONObject()
        }
        val request = object : JsonObjectRequest(
            volleyMethod,
            url,
            requestBody,
            { response ->
                if (continuation.isActive) {
                    if (response.optBoolean("success", false)) {
                        continuation.resume(response)
                    } else {
                        continuation.resumeWithException(ApiError(200))
                    }
                }
            },
            { error ->
                if (continuation.isActive) {
                    continuation.resumeWithException(error.toApiError())
                }
            }
        ) {
            override fun getHeaders(): MutableMap<String, String> =
                mutableMapOf<String, String>().apply {
                    put("Content-Type", "application/json")
                    accessToken?.let { put("Authorization", "Bearer $it") }
                }
        }
        continuation.invokeOnCancellation { request.cancel() }
        addToRequestQueue(request)
    }

    private fun VolleyError.toApiError(): ApiError =
        ApiError(networkResponse?.statusCode ?: 0)

    companion object {
        @Volatile
        private var INSTANCE: VolleyClient? = null

        fun getInstance(context: Context): VolleyClient =
            INSTANCE ?: synchronized(this) {
                INSTANCE ?: VolleyClient(context).also { INSTANCE = it }
            }
    }
}
