package com.masteren.myapplication.model

import com.google.gson.annotations.SerializedName

data class GcliChatRequest(
    val model: String,
    val messages: List<GcliMessage>,
    val temperature: Double = 0.2
)

data class GcliMessage(
    val role: String,
    val content: List<GcliContentPart>
)

data class GcliContentPart(
    val type: String,
    val text: String? = null,
    @SerializedName("image_url")
    val imageUrl: GcliImageUrl? = null
)

data class GcliImageUrl(
    val url: String
)

data class GcliChatResponse(
    val choices: List<GcliChoice> = emptyList(),
    val error: GcliError? = null
)

data class GcliChoice(
    val message: GcliChoiceMessage? = null
)

data class GcliChoiceMessage(
    val content: String? = null
)

data class GcliError(
    val message: String? = null
)
