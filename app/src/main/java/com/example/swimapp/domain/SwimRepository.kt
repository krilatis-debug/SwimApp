package com.example.swimapp.domain

import kotlinx.coroutines.flow.Flow

interface SwimRepository {
    fun observeExercises(): Flow<List<SwimExercise>>
    fun observeExerciseById(id: Int): Flow<SwimExercise?>
    suspend fun refresh(): Result<Unit>

    fun observeGuides(): Flow<List<SwimGuide>>
    fun observeUserProfile(): Flow<UserProfile?>
    suspend fun saveProfileAndGeneratePlan(profile: UserProfile): Result<Unit>

    fun observeWeeklyPlan(): Flow<List<PlannedWorkout>>
    suspend fun setWorkoutCompleted(workoutId: Int, completed: Boolean)
    suspend fun addExerciseToPlan(exercise: SwimExercise)

    fun observeWorkoutLogs(): Flow<List<WorkoutLog>>
    suspend fun addWorkoutLog(
        title: String,
        distanceMeters: Int,
        durationMinutes: Int,
        style: SwimStyle,
        feeling: Feeling
    )
}