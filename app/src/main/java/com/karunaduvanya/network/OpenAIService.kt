package com.karunaduvanya.network

import retrofit2.http.Body
import retrofit2.http.Header
import retrofit2.http.POST

interface OpenAIService {
    @POST("v1/chat/completions")
    suspend fun getChatCompletion(
        @Header("Authorization") authHeader: String,
        @Body request: OpenAIChatRequest
    ): OpenAIChatResponse

    @POST("v1/chat/completions")
    suspend fun getVisionCompletion(
        @Header("Authorization") authHeader: String,
        @Body request: OpenAIVisionRequest
    ): OpenAIChatResponse // The response format is identical to standard chat completions
}
