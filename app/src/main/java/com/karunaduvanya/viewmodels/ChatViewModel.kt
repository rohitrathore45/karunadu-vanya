package com.karunaduvanya.viewmodels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.karunaduvanya.BuildConfig
import com.karunaduvanya.network.OpenAIChatRequest
import com.karunaduvanya.network.OpenAIMessage
import com.karunaduvanya.network.RetrofitClient
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

data class ChatMessage(val text: String, val isUser: Boolean)

class ChatViewModel : ViewModel() {
    private val _messages = MutableStateFlow<List<ChatMessage>>(
        listOf(ChatMessage("Hello! I am the Karunada-Vanya AI Assistant. How can I help you stay safe today?", false))
    )
    val messages: StateFlow<List<ChatMessage>> = _messages

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading

    private val systemPrompt = OpenAIMessage(
        role = "system",
        content = "You are a knowledgeable wildlife expert and co-existence adviser for rural Karnataka farmers. Provide helpful, concise safety advice. Use simple language and prioritize human safety and local context. Do NOT suggest violence or risky actions. If unsure, provide a cautionary or general answer."
    )

    fun sendMessage(userText: String) {
        if (userText.isBlank()) return
        
        // Add user message to UI
        _messages.value = _messages.value + ChatMessage(userText, true)
        _isLoading.value = true

        viewModelScope.launch {
            try {
                // Prepare conversation history for the API
                val apiMessages = mutableListOf(systemPrompt)
                _messages.value.forEach { msg ->
                    apiMessages.add(OpenAIMessage(if (msg.isUser) "user" else "assistant", msg.text))
                }

                val request = OpenAIChatRequest(messages = apiMessages)
                val response = RetrofitClient.instance.getChatCompletion(
                    authHeader = "Bearer ${BuildConfig.OPENAI_API_KEY}",
                    request = request
                )

                val aiResponse = response.choices.firstOrNull()?.message?.content ?: "Sorry, I could not process that."
                _messages.value = _messages.value + ChatMessage(aiResponse, false)
            } catch (e: Exception) {
                e.printStackTrace()
                _messages.value = _messages.value + ChatMessage("Error: Could not connect to AI service. Check your API Key and internet connection.", false)
            } finally {
                _isLoading.value = false
            }
        }
    }
}
