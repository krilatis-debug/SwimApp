package com.example.swimapp.data

import com.example.swimapp.domain.Difficulty
import com.example.swimapp.domain.SwimExercise
import com.example.swimapp.domain.SwimStyle

data class SwimExerciseDto(
    val id: Int = 0,
    val name: String = "",
    val style: String = "FREESTYLE",
    val styleTitle: String = "",
    val difficulty: String = "BEGINNER",
    val difficultyTitle: String = "",
    val distanceMeters: Int = 0,
    val durationMinutes: Int = 0,
    val equipment: String = "",
    val description: String = "",
    val steps: List<String> = emptyList(),
    val commonMistakes: String = ""
)

fun SwimExerciseDto.toEntity(): SwimExerciseEntity {
    val formattedSteps = steps.mapIndexed { index, step -> "${index + 1}. $step" }
        .joinToString("\n")
    val tips = buildString {
        if (formattedSteps.isNotEmpty()) append(formattedSteps)
        if (commonMistakes.isNotBlank()) {
            if (isNotEmpty()) append("\n\n")
            append("Типові помилки: $commonMistakes")
        }
    }.ifBlank {
        "Контролюйте рівне дихання, положення корпусу у воді та довгий ефективний гребок."
    }

    return SwimExerciseEntity(
        id = id,
        name = name,
        styleName = style,
        distanceMeters = distanceMeters,
        durationMinutes = durationMinutes,
        difficultyName = difficulty,
        equipment = equipment,
        description = description,
        techniqueTips = tips
    )
}

fun SwimExerciseEntity.toDomain(): SwimExercise {
    val style = SwimStyle.entries.find { it.name == styleName } ?: SwimStyle.FREESTYLE
    val difficulty = Difficulty.entries.find { it.name == difficultyName } ?: Difficulty.BEGINNER

    return SwimExercise(
        id = id,
        name = name,
        style = style,
        distanceMeters = distanceMeters,
        durationMinutes = durationMinutes,
        difficulty = difficulty,
        equipment = equipment,
        description = description,
        techniqueTips = techniqueTips
    )
}