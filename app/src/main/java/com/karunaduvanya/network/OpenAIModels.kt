package com.karunaduvanya.network

import com.google.gson.annotations.SerializedName

// Chat Models
data class OpenAIChatRequest(
    val model: String = "gpt-4o",
    val messages: List<OpenAIMessage>,
    val temperature: Double = 0.7
)

data class OpenAIMessage(
    val role: String,
    val content: String
)

data class OpenAIChatResponse(
    val choices: List<OpenAIChoice>
)

data class OpenAIChoice(
    val message: OpenAIMessage
)

// Vision Models (Simplified for GPT-4V)
data class OpenAIVisionRequest(
    val model: String = "gpt-4o",
    val messages: List<VisionMessage>,
    val max_tokens: Int = 300
)

data class VisionMessage(
    val role: String,
    val content: List<VisionContent>
)

data class VisionContent(
    val type: String,
    val text: String? = null,
    @SerializedName("image_url") val imageUrl: ImageUrl? = null
)

data class ImageUrl(
    val url: String // This will contain the base64 string "data:image/jpeg;base64,{base64_image}"
)
