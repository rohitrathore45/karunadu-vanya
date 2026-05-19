package com.karunaduvanya.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "animals")
data class AnimalEntity(
    @PrimaryKey
    val id: String,
    val name: String,
    val icon: String,
    val description: String,
    val safetyTips: String
)
