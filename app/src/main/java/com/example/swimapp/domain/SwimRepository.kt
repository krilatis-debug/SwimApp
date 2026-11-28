package com.example.swimapp.domain

import kotlinx.coroutines.flow.Flow

interface SwimRepository {
    fun observeExercises(): Flow<List<SwimExercise>>
    fun observeExerciseById(id: Int): Flow<SwimExercise?>
    suspend fun refresh(): Result<Unit>
}