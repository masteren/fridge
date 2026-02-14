package com.masteren.myapplication.repository

import com.masteren.myapplication.config.AppConfig
import com.masteren.myapplication.model.RecognizeItem
import com.masteren.myapplication.model.SampleImagesResult
import com.masteren.myapplication.model.SavePantryItem
import com.masteren.myapplication.model.SavePantryRequest
import com.masteren.myapplication.model.UiState
import com.masteren.myapplication.network.ApiService
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.MultipartBody
import okhttp3.RequestBody.Companion.toRequestBody

class DemoRepository(
    private val api: ApiService
) {

    suspend fun loadSampleImages(): UiState<SampleImagesResult> {
        val fixedUrls = AppConfig.DEMO_SAMPLE_PATHS.map { toAbsoluteUrl(it) }

        // Optional enhancement: append additional samples parsed from /m/scan.
        // Any parsing/network failure should not block stable demo.
        return try {
            val response = api.scanPage()
            when {
                response.code() == 401 -> UiState.Error("Unauthorized, please login.", 401)
                response.isSuccessful -> {
                    val html = response.body()?.string().orEmpty()
                    val parsed = parseSampleUrls(html)
                    val display = buildDemoList(fixedUrls, parsed)
                    UiState.Success(SampleImagesResult(displayImages = display, candidateTotal = parsed.distinct().size))
                }
                else -> UiState.Success(SampleImagesResult(buildDemoList(fixedUrls, emptyList()), 0))
            }
        } catch (_: Exception) {
            UiState.Success(SampleImagesResult(buildDemoList(fixedUrls, emptyList()), 0))
        }
    }

    private fun buildDemoList(fixedUrls: List<String>, parsed: List<String>): List<String> {
        val cleanedFixed = fixedUrls.filterNot { isIconLike(it) }
        val cleanedParsed = parsed.filterNot { isIconLike(it) }
        val targetCount = AppConfig.SAMPLE_DISPLAY_LIMIT

        val fromServer = cleanedParsed
            .distinct()
            .shuffled()
            .take(targetCount)
            .toMutableList()

        if (fromServer.size < targetCount) {
            val fallback = cleanedFixed
                .filterNot { it in fromServer }
                .shuffled()
                .take(targetCount - fromServer.size)
            fromServer += fallback
        }

        return fromServer.take(targetCount)
    }

    suspend fun recognizeByImageUrl(imageUrl: String): UiState<List<RecognizeItem>> {
        return try {
            val imageResponse = api.downloadFile(imageUrl)
            val imageCode = imageResponse.code()
            if (imageCode == 401) return UiState.Error("Unauthorized, please login.", 401)
            if (!imageResponse.isSuccessful || imageResponse.body() == null) {
                return UiState.Error("Failed to download sample image: $imageCode", imageCode)
            }

            val bytes = imageResponse.body()!!.bytes()
            recognizeByBytes(bytes, "sample.jpg")
        } catch (e: Exception) {
            UiState.Error("Network error: ${e.message}")
        }
    }

    suspend fun recognizeByBytes(imageBytes: ByteArray, fileName: String = "upload.jpg"): UiState<List<RecognizeItem>> {
        return try {
            val part = MultipartBody.Part.createFormData(
                "image",
                fileName,
                imageBytes.toRequestBody("image/jpeg".toMediaType())
            )
            val recognizeResponse = api.recognize(part)
            val code = recognizeResponse.code()
            val body = recognizeResponse.body()

            when {
                recognizeResponse.isSuccessful && body != null -> {
                    if (body.ok) {
                        if (body.items.isNotEmpty()) UiState.Success(body.items)
                        else UiState.Error("识别返回为空，请重试")
                    } else {
                        UiState.Error(body.error ?: "Recognition failed")
                    }
                }
                code == 401 -> UiState.Error("Unauthorized, please login.", 401)
                code in 500..599 -> UiState.Error("Server error: $code", code)
                else -> UiState.Error("Recognition failed: $code", code)
            }
        } catch (e: Exception) {
            UiState.Error("Network error: ${e.message}")
        }
    }

    suspend fun saveRecognizedItems(items: List<RecognizeItem>): UiState<Int> {
        val payload = items.mapNotNull { item ->
            val name = item.name?.trim().takeUnless { it.isNullOrBlank() }
            val nameJa = item.nameJa?.trim().takeUnless { it.isNullOrBlank() }
            if (name == null && nameJa == null) {
                null
            } else {
                SavePantryItem(
                    name = name,
                    nameJa = nameJa,
                    quantity = item.quantity,
                    unit = item.unit
                )
            }
        }

        if (payload.isEmpty()) return UiState.Error("No valid recognized items to save")

        return try {
            val response = api.savePantry(SavePantryRequest(payload))
            val code = response.code()
            val body = response.body()
            when {
                response.isSuccessful && body != null -> {
                    if (body.ok) {
                        val savedCount = body.saved ?: body.savedCount ?: payload.size
                        UiState.Success(savedCount)
                    } else {
                        UiState.Error(body.error ?: "Save failed")
                    }
                }
                code == 401 -> UiState.Error("Unauthorized, please login.", 401)
                code in 500..599 -> UiState.Error("Server error: $code", code)
                else -> UiState.Error("Save failed: $code", code)
            }
        } catch (e: Exception) {
            UiState.Error("Network error: ${e.message}")
        }
    }

    private fun parseSampleUrls(html: String): List<String> {
        if (html.isBlank()) return emptyList()

        val srcRegex = Regex("""(?i)(?:src|href)\s*=\s*['\"]([^'\"]+)['\"]""")
        val genericStaticRegex = Regex("""(?i)(?:\\u002F|/|\\/)static(?:\\u002F|/|\\/)[^"'\\s<>()]+?\.(?:jpg|jpeg|png|webp)(?:\?[^"'\\s<>()]*)?""")
        val preferred = listOf("/static/fridege/", "/static/fridge/", "/static/cart/", "/static/table/")
        val imageExt = Regex("""(?i)\.(jpg|jpeg|png|webp)(\?.*)?$""")

        val fromAttrs = srcRegex.findAll(html)
            .map { it.groupValues[1] }
        val fromText = genericStaticRegex.findAll(html).map { it.value }

        val allStaticImages = (fromAttrs + fromText)
            .map { normalizeStaticPath(it) }
            .filter { url -> url.contains("/static/") }
            .filter { url -> imageExt.containsMatchIn(url) }
            .map { toAbsoluteUrl(it) }
            .distinct()
            .toList()

        val preferredFirst = allStaticImages.sortedBy { url ->
            val idx = preferred.indexOfFirst { key -> url.contains(key) }
            if (idx == -1) Int.MAX_VALUE else idx
        }
        return preferredFirst
    }

    private fun normalizeStaticPath(raw: String): String {
        return raw
            .replace("\\u002F", "/")
            .replace("\\/", "/")
            .replace("&amp;", "&")
    }

    private fun toAbsoluteUrl(url: String): String {
        return when {
            url.startsWith("http://") || url.startsWith("https://") -> url
            url.startsWith("/") -> AppConfig.BASE_URL.trimEnd('/') + url
            else -> AppConfig.BASE_URL + url
        }
    }

    private fun isIconLike(url: String): Boolean {
        val lower = url.lowercase()
        return lower.contains("logo") ||
            lower.contains("icon") ||
            lower.contains("launcher") ||
            lower.contains("robot")
    }
}
