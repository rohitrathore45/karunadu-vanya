package com.karunaduvanya.viewmodels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.karunaduvanya.BuildConfig
import com.karunaduvanya.network.ImageUrl
import com.karunaduvanya.network.OpenAIVisionRequest
import com.karunaduvanya.network.RetrofitClient
import com.karunaduvanya.network.VisionContent
import com.karunaduvanya.network.VisionMessage
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import com.google.firebase.firestore.FirebaseFirestore
import com.karunaduvanya.data.AlertModel

class ReportViewModel : ViewModel() {

    private val db = FirebaseFirestore.getInstance()

    private val _identificationResult = MutableStateFlow<String?>(null)
    val identificationResult: StateFlow<String?> = _identificationResult

    private val _isIdentifying = MutableStateFlow(false)
    val isIdentifying: StateFlow<Boolean> = _isIdentifying

    fun identifyImage(base64Image: String) {
        _isIdentifying.value = true
        viewModelScope.launch {
            try {
                val request = OpenAIVisionRequest(
                    messages = listOf(
                        VisionMessage(
                            role = "user",
                            content = listOf(
                                VisionContent(type = "text", text = "Identify the animal in this image. Reply with the name only, no extra text. If no wild animal is detected, say 'No wild animal detected.'"),
                                VisionContent(type = "image_url", imageUrl = ImageUrl(url = "data:image/jpeg;base64,$base64Image"))
                            )
                        )
                    )
                )

                val response = RetrofitClient.instance.getVisionCompletion(
                    authHeader = "Bearer ${BuildConfig.OPENAI_API_KEY}",
                    request = request
                )

                val detectedAnimal = response.choices.firstOrNull()?.message?.content ?: "Unknown"
                _identificationResult.value = detectedAnimal

            } catch (e: Exception) {
                e.printStackTrace()
                _identificationResult.value = "Error: Could not identify."
            } finally {
                _isIdentifying.value = false
            }
        }
    }

    fun clearIdentificationResult() {
        _identificationResult.value = null
    }

    fun submitAlert(animalName: String, onSuccess: () -> Unit, onFailure: () -> Unit) {
        val severity = if (animalName.equals("Elephant", true) || animalName.equals("Tiger", true) || animalName.equals("Leopard", true)) 2 else 1
        val alert = AlertModel(
            animal = animalName.ifBlank { "Unknown Animal" },
            severity = severity,
            distance = "Reported near you", // In a real app, this is calculated from GPS
            timestamp = System.currentTimeMillis()
        )

        // Firestore handles offline queuing automatically. 
        // We don't need to wait for the server to acknowledge the write to update the UI.
        try {
            db.collection("alerts").add(alert)
            onSuccess()
        } catch (e: Exception) {
            e.printStackTrace()
            onFailure()
        }
    }
}
