package id.ac.binus.bloommts.data.repository

import android.content.Context
import android.util.Log
import com.android.volley.toolbox.JsonObjectRequest
import id.ac.binus.bloommts.data.client.VolleyClient
import org.json.JSONObject
import com.android.volley.Request

class RemoteAuthRepository(
    context: Context
) {
    private val appContext = context.applicationContext
    private val client = VolleyClient.getInstance(appContext)
    private val baseUrl = client.baseUrl

    fun syncFirebaseToBackend(
        token: String,
        onSuccess: (JSONObject) -> Unit,
        onError: (String) -> Unit
    ) {
        val req = object : JsonObjectRequest(
            Request.Method.GET,
            "$baseUrl/api/users/me",
            JSONObject(),
            { response -> onSuccess(response) },
            { error ->
                val msg = error.networkResponse?.let {
                    String(it.data, Charsets.UTF_8)
                } ?: error.message ?: "Login sync failed"
                Log.e("RemoteAuthRepo", "POST /auth/firebase gagal: $msg")
                onError(msg)
            }
        ) {
            override fun getHeaders(): MutableMap<String, String> = mutableMapOf(
                "Authorization" to "Bearer $token",
                "Content-Type" to "application/json"
            )
        }
        client.addToRequestQueue(req)
    }
}
