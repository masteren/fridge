package com.masteren.myapplication.repository

import com.masteren.myapplication.model.PantryItem
import com.masteren.myapplication.model.UiState
import com.masteren.myapplication.network.ApiService
import kotlinx.coroutines.delay
import retrofit2.Response

class PantryRepository(private val api: ApiService) {
    suspend fun fetchPantry(): UiState<List<PantryItem>> {
        return request(
            call = { api.pantry() },
            onSuccess = { body ->
                if (body.ok) UiState.Success(body.items)
                else UiState.Error(body.error ?: "Failed to load pantry")
            }
        )
    }

    private suspend fun <T, R> request(
        call: suspend () -> Response<T>,
        onSuccess: (T) -> UiState<R>
    ): UiState<R> {
        return try {
            var response = call()
            // Some backends may establish session at login response boundary.
            // Retry once on first 401 to avoid immediate bounce after login.
            if (response.code() == 401) {
                delay(250)
                response = call()
            }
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
