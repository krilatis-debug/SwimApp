package com.example.swimapp.domain

import kotlinx.coroutines.flow.Flow

class GetExercisesUseCase(
    private val repository: SwimRepository
) {
    operator fun invoke(): Flow<List<SwimExercise>> {
        return repository.observeExercises()
    }
}