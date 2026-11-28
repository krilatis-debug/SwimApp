package com.example.swimapp.domain

enum class SwimStyle(val title: String) {
    FREESTYLE("Кроль"),
    BREASTSTROKE("Брас"),
    BACKSTROKE("На спині"),
    BUTTERFLY("Батерфляй"),
    MEDLEY("Комплекс")
}

enum class Difficulty(val title: String) {
    BEGINNER("Початковий"),
    INTERMEDIATE("Середній"),
    ADVANCED("Просунутий")
}

data class SwimExercise(
    val id: Int,
    val name: String,
    val style: SwimStyle,
    val distanceMeters: Int,
    val durationMinutes: Int,
    val difficulty: Difficulty,
    val equipment: String,
    val description: String,
    val techniqueTips: String
)