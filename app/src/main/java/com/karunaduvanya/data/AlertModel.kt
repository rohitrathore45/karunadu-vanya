package com.karunaduvanya.data

data class AlertModel(
    val id: String = "",
    val animal: String = "",
    val severity: Int = 1,
    val distance: String = "Nearby",
    val timestamp: Long = System.currentTimeMillis()
)
