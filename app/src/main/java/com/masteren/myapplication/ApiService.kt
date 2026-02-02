
package com.masteren.myapplication

import android.util.Log
import io.ktor.client.*
import io.ktor.client.call.body
import io.ktor.client.engine.android.*
import io.ktor.client.plugins.contentnegotiation.*
import io.ktor.client.plugins.cookies.*
import io.ktor.client.request.*
import io.ktor.client.request.forms.*
import io.ktor.client.statement.*
import io.ktor.http.*
import io.ktor.serialization.kotlinx.json.*
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json

@Serializable
data class Item(
    val name: String,
    @SerialName("name_ja")
    val nameJa: String,
    val confidence: Double
)

@Serializable
data class RecognitionResponse(
    val ok: Boolean,
    val sha256: String? = null,
    val items: List<Item>? = null,
    val error: String? = null
)

object ApiService {
    private const val BASE_URL = "https://www.masteren.online"

    private val client = HttpClient(Android) {
        followRedirects = false

        install(ContentNegotiation) {
            json(Json {
                prettyPrint = true
                isLenient = true
                ignoreUnknownKeys = true
            })
        }
        install(HttpCookies)
        engine {
            connectTimeout = 15_000
            socketTimeout = 15_000
        }
    }

    suspend fun login(username: String, password: String): Boolean {
        return try {
            val response: HttpResponse = client.post("$BASE_URL/m/login") {
                setBody(FormDataContent(Parameters.build {
                    append("username", username)
                    append("password", password)
                }))
            }

            val isSuccess = response.status == HttpStatusCode.Found && response.headers[HttpHeaders.Location] == "/m/home"
            
            if (!isSuccess) {
                Log.e("LoginApi", "Login failed. Expected 302 to /m/home. Got Status: ${response.status}, Location: ${response.headers[HttpHeaders.Location]}")
            }
            isSuccess

        } catch (e: Exception) {
            Log.e("LoginApi", "Login API call failed with exception", e)
            false
        }
    }

    suspend fun recognize(imageBytes: ByteArray): RecognitionResponse? {
        return try {
            // 修正：移除了之前错误的、导致编译失败的 followRedirects=true 代码块
            val response: HttpResponse = client.submitFormWithBinaryData(
                url = "$BASE_URL/api/recognize",
                formData = formData {
                    append("image", imageBytes, Headers.build {
                        append(HttpHeaders.ContentType, "image/jpeg")
                        append(HttpHeaders.ContentDisposition, "filename=\"photo.jpg\"")
                    })
                }
            )
            
            // 因为 followRedirects=false, API接口不应重定向。如果重定向了，很可能是 session 失效，当作错误处理。
            if (response.status == HttpStatusCode.Found) {
                Log.e("LoginApi", "Recognize API redirected (session likely expired), which is not expected. Aborting.")
                return RecognitionResponse(ok = false, error = "Session expired. Please login again.")
            }

            if (response.status != HttpStatusCode.OK) {
                 Log.e("LoginApi", "Recognize API call failed with status: ${response.status}")
                 return null
            }

            response.body<RecognitionResponse>()
        } catch (e: Exception) {
            Log.e("LoginApi", "Recognition API call failed with exception", e)
            null
        }
    }
}
