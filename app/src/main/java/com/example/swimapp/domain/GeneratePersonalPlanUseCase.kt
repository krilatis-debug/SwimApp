package com.example.swimapp.domain

import kotlin.math.max
import kotlin.math.roundToInt

class GeneratePersonalPlanUseCase {

    operator fun invoke(
        profile: UserProfile,
        availableExercises: List<SwimExercise>
    ): List<PlannedWorkout> {
        if (availableExercises.isEmpty()) return emptyList()

        val preferredStyle = when (profile.goal) {
            SwimGoal.BREATHING -> SwimStyle.BREATHING
            SwimGoal.RESTORE_SKILLS, SwimGoal.TECHNIQUE -> SwimStyle.FREESTYLE
            SwimGoal.ENDURANCE -> SwimStyle.FREESTYLE
            SwimGoal.WEIGHT_LOSS -> SwimStyle.BREASTSTROKE
            SwimGoal.STRESS_RELIEF -> SwimStyle.BACKSTROKE
        }

        val sorted = availableExercises.sortedWith(
            compareByDescending<SwimExercise> { it.style == preferredStyle }
                .thenByDescending { it.difficulty == profile.difficulty }
                .thenBy { it.id }
        )

        val count = profile.sessionsPerWeek.coerceIn(2, 5)
        val selected = List(count) { idx -> sorted[idx % sorted.size] }
        val stepMeters = if (profile.poolLengthMeters == 50) 50 else 25

        return selected.mapIndexed { index, exercise ->
            val rawDistance = exercise.distanceMeters * profile.pauseDuration.distanceMultiplier
            val roundedDistance = max(
                stepMeters * 4,
                ((rawDistance / stepMeters).roundToInt() * stepMeters)
            )
            PlannedWorkout(
                id = index + 1,
                orderNumber = index + 1,
                exerciseId = exercise.id,
                title = exercise.name,
                targetDistanceMeters = roundedDistance,
                durationMinutes = max(10, (exercise.durationMinutes * 2.5).roundToInt()),
                isCompleted = false
            )
        }
    }
}