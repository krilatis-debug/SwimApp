package com.example.swimapp.domain

import kotlinx.coroutines.flow.Flow

class GetExerciseByIdUseCase(
    private val repository: SwimRepository
) {
    operator fun invoke(id: Int): Flow<SwimExercise?> {
        return repository.observeExerciseById(id)
    }
}