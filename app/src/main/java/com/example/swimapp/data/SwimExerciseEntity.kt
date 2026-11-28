package com.example.swimapp.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "swim_exercises")
data class SwimExerciseEntity(
    @PrimaryKey val id: Int,
    val name: String,
    val styleName: String,
    val distanceMeters: Int,
    val durationMinutes: Int,
    val difficultyName: String,
    val equipment: String,
    val description: String,
    val techniqueTips: String
)