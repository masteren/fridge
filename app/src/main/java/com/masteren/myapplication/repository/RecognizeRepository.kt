package com.masteren.myapplication.repository

import com.masteren.myapplication.model.RecognizeItem
import com.masteren.myapplication.model.UiState
import com.masteren.myapplication.network.ApiService
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.MultipartBody
import okhttp3.RequestBody.Companion.toRequestBody
import retrofit2.Response

class RecognizeRepository(private val api: ApiService) {
    suspend fun recognize(imageBytes: ByteArray): UiState<List<RecognizeItem>> {
        val part = MultipartBody.Part.createFormData(
            "image",
            "upload.jpg",
            imageBytes.toRequestBody("image/jpeg".toMediaType())
        )

        return request(
            call = { api.recognize(part) },
            onSuccess = { body ->
                if (body.ok) UiState.Success(body.items)
                else UiState.Error(body.error ?: "Recognition failed")
            }
        )
    }

    private suspend fun <T, R> request(
        call: suspend () -> Response<T>,
        onSuccess: (T) -> UiState<R>
    ): UiState<R> {
        return try {
            val response = call()
            val code = response.code()
            val body = response.body()
            when {
                response.isSuccessful && body != null -> onSuccess(body)
                code == 401 -> UiState.Error("Unauthorized, please login.", 401)
                code in 500..599 -> UiState.Error("Server error: $code", code)
                else -> UiState.Error("Request failed: $code", code)
            }
        } catch (e: Exception) {
            UiState.Error("Network error: ${e.message}")
        }
    }
}
