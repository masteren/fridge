package com.masteren.myapplication.repository

import com.masteren.myapplication.model.LoginRequest
import com.masteren.myapplication.model.UiState
import com.masteren.myapplication.model.User
import com.masteren.myapplication.network.ApiService
import com.masteren.myapplication.network.PersistentCookieJar
import retrofit2.Response

class AuthRepository(
    private val api: ApiService,
    private val cookieJar: PersistentCookieJar
) {
    suspend fun login(username: String, password: String): UiState<User> {
        return try {
            val response = api.login(LoginRequest(username, password))
            val code = response.code()
            val body = response.body()

            when {
                response.isSuccessful && body != null -> {
                    if (!body.ok || body.user == null) {
                        UiState.Error(body.error ?: "Login failed")
                    } else {
                        // Login API returned success. Validate session cookie immediately
                        // to avoid navigating then bouncing back on 401.
                        val verifyResponse = api.pantry()
                        when {
                            verifyResponse.code() == 401 -> {
                                UiState.Error("Login succeeded but session is invalid. Please check backend cookie/session config.", 401)
                            }
                            verifyResponse.isSuccessful -> UiState.Success(body.user)
                            else -> UiState.Success(body.user)
                        }
                    }
                }
                code == 401 -> UiState.Error("Unauthorized, please check username/password.", 401)
                code in 500..599 -> UiState.Error("Server error: $code", code)
                else -> UiState.Error("Request failed: $code", code)
            }
        } catch (e: Exception) {
            UiState.Error("Network error: ${e.message}")
        }
    }

    suspend fun logout(): UiState<Unit> {
        return try {
            api.logout()
            cookieJar.clear()
            UiState.Success(Unit)
        } catch (_: Exception) {
            cookieJar.clear()
            UiState.Success(Unit)
        }
    }

    fun hasSession(): Boolean = cookieJar.hasSessionCookie()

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
