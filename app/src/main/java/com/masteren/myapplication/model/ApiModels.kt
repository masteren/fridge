package com.masteren.myapplication.model

import com.google.gson.annotations.SerializedName

data class User(
    val id: Int,
    val username: String
)

data class LoginRequest(
    val username: String,
    val password: String
)

data class LoginResponse(
    val ok: Boolean,
    val user: User? = null,
    val error: String? = null
)

data class BaseResponse(
    val ok: Boolean,
    val error: String? = null
)

data class PantryItem(
    val id: Int,
    val name: String,
    val quantity: Double? = null,
    val unit: String? = null,
    @SerializedName("expiry_date")
    val expiryDate: String? = null
)

data class PantryResponse(
    val ok: Boolean,
    val items: List<PantryItem> = emptyList(),
    val error: String? = null
)

data class RecognizeItem(
    val name: String? = null,
    @SerializedName("name_ja")
    val nameJa: String? = null,
    val confidence: Double? = null,
    val quantity: Double? = null,
    val unit: String? = null
)

data class RecognizeResponse(
    val ok: Boolean,
    val items: List<RecognizeItem> = emptyList(),
    val error: String? = null
)

data class SavePantryItem(
    val name: String? = null,
    @SerializedName("name_ja")
    val nameJa: String? = null,
    val quantity: Double? = null,
    val unit: String? = null
)

data class SavePantryRequest(
    val items: List<SavePantryItem>
)

data class SavePantryResponse(
    val ok: Boolean,
    val error: String? = null,
    val saved: Int? = null,
    @SerializedName("saved_count")
    val savedCount: Int? = null
)

data class SampleImagesResult(
    val displayImages: List<String>,
    val candidateTotal: Int
)
