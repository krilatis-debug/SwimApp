package com.example.swimapp.data

import com.example.swimapp.domain.Difficulty
import com.example.swimapp.domain.SwimExercise
import com.example.swimapp.domain.SwimStyle

data class SwimExerciseDto(
    val id: Int,
    val userId: Int,
    val title: String,
    val body: String
)

fun SwimExerciseDto.toDomain(): SwimExercise {
    val styles = SwimStyle.entries
    val difficulties = Difficulty.entries
    val style = styles[(id - 1) % styles.size]
    val difficulty = difficulties[(id - 1) % difficulties.size]

    return SwimExercise(
        id = id,
        name = title.replaceFirstChar { it.uppercase() },
        style = style,
        distanceMeters = 100 + ((id % 4) * 50),
        durationMinutes = 4 + (id % 5),
        difficulty = difficulty,
        equipment = if (id % 2 == 0) "Дошка для плавання, окуляри" else "Окуляри, шапочка",
        description = body.replace("\n", " "),
        techniqueTips = "Контролюйте рівне дихання, положення корпусу у воді та довгий ефективний гребок на всій дистанції."
    )
}